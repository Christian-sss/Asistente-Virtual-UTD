package asistente.infraestructura.entrada.web;

import asistente.aplicacion.servicio.ServicioDerivacion;
import asistente.aplicacion.servicio.ServicioEstadistica;
import asistente.aplicacion.servicio.ServicioOrientacion;
import asistente.aplicacion.servicio.ServicioSeguimiento;
import asistente.aplicacion.servicio.ServicioUbicacion;
import asistente.dominio.excepcion.ReglaNegocioException;
import asistente.dominio.modelo.Dependencia;
import asistente.dominio.modelo.Expediente;
import asistente.dominio.modelo.MovimientoExpediente;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Cargo, seguimiento del expediente y derivación a la dependencia competente (RF-10, RN-13), y
 * registro de retroalimentación anónima sobre información inexacta (RF-11). El seguimiento muestra
 * los movimientos que registra el personal de la UTD; el sistema no asigna números de expediente (RN-16).
 */
@WebServlet(name = "DerivacionServlet", urlPatterns = {"/derivacion", "/retroalimentacion"})
public class DerivacionServlet extends ServletBase {

    /** Máximo de reportes por sesión, para evitar envíos masivos. */
    private static final int MAX_REPORTES_SESION = 5;
    /** Máximo de consultas de seguimiento por sesión, para evitar que se prueben números al azar. */
    private static final int MAX_CONSULTAS_SESION = 30;
    /** Color (Bootstrap) de cada estado, el mismo de la tabla «Estados de seguimiento». */
    private static final Map<String, String> COLOR_ESTADO = Map.of("RECIBIDO", "secondary", "DERIVADO", "info",
            "EN_TRAMITE", "primary", "OBSERVADO", "warning", "ATENDIDO", "success", "ARCHIVADO", "dark");

    @Autowired
    private ServicioDerivacion servicio;
    @Autowired
    private ServicioEstadistica estadistica;
    @Autowired
    private ServicioOrientacion orientacion;
    @Autowired
    private ServicioSeguimiento seguimiento;
    @Autowired
    private ServicioUbicacion ubicacion;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if ("/retroalimentacion".equals(req.getServletPath())) {
            redirigir(req, resp, "/derivacion#retroalimentacion");
            return;
        }
        String consulta = texto(req, "consulta");
        if (consulta != null && consulta.length() > 300) {
            consulta = consulta.substring(0, 300);
        }
        if (consulta != null) {
            List<ServicioDerivacion.Derivacion> resultados = servicio.derivar(consulta);
            req.setAttribute("resultados", resultados);
            estadistica.registrar("DERIVACION", null, resultados.isEmpty() ? null : resultados.get(0).dependencia().getId());
        }
        cargarDondeConsultar(req);
        req.setAttribute("consulta", consulta);
        req.setAttribute("tramites", orientacion.buscarTramites(null, null));
        vista(req, resp, "derivacion");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!csrfValido(req)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Solicitud no válida (token de seguridad).");
            return;
        }
        if ("/derivacion".equals(req.getServletPath())) {
            consultarSeguimiento(req);
            doGet(req, resp);
            return;
        }
        Integer idTramite = entero(req, "tramite");
        String volver = idTramite != null && "hoja".equals(req.getParameter("origen"))
                ? "/hoja-ruta?id=" + idTramite + "#retroalimentacion" : "/derivacion#retroalimentacion";
        HttpSession s = req.getSession();
        Integer enviados = (Integer) s.getAttribute("reportesEnviados");
        if (enviados != null && enviados >= MAX_REPORTES_SESION) {
            mensaje(req, "warning", "Ya registramos varios reportes suyos en esta sesión. Gracias por su ayuda.");
            redirigir(req, resp, volver);
            return;
        }
        try {
            if (idTramite != null && orientacion.obtenerTramitePublicado(idTramite) == null) {
                idTramite = null;
            }
            estadistica.enviarRetroalimentacion(idTramite, texto(req, "tipo"), req.getParameter("comentario"));
            s.setAttribute("reportesEnviados", enviados == null ? 1 : enviados + 1);
            mensaje(req, "success", "Gracias. Su reporte fue enviado al personal de la UTD para su revisión.");
        } catch (ReglaNegocioException e) {
            mensaje(req, "danger", e.getMessage());
        }
        redirigir(req, resp, volver);
    }

    /** Seguimiento del expediente. Llega por POST para que el DNI no quede en la URL ni en el historial. */
    private void consultarSeguimiento(HttpServletRequest req) {
        req.setAttribute("expediente", texto(req, "expediente"));
        HttpSession s = req.getSession();
        Integer consultas = (Integer) s.getAttribute("consultasSeguimiento");
        if (consultas != null && consultas >= MAX_CONSULTAS_SESION) {
            req.setAttribute("errorSeguimiento", "Realizó muchas consultas en esta sesión. Intente más tarde o acérquese a la ventanilla de la UTD.");
            return;
        }
        s.setAttribute("consultasSeguimiento", consultas == null ? 1 : consultas + 1);
        try {
            Expediente e = seguimiento.consultar(texto(req, "expediente"), texto(req, "dni"));
            if (e == null) {
                req.setAttribute("errorSeguimiento", "No encontramos un expediente con ese número y DNI. Revise los datos de su cargo "
                        + "o consulte en la ventanilla de la UTD.");
            } else {
                req.setAttribute("seguimiento", e);
                req.setAttribute("colorEstado", COLOR_ESTADO);
            }
        } catch (ReglaNegocioException ex) {
            req.setAttribute("errorSeguimiento", ex.getMessage());
        }
    }

    /** Datos de «¿Dónde consultar con más detalle?»: la UTD y, si hay seguimiento, la oficina que lo atiende. */
    private void cargarDondeConsultar(HttpServletRequest req) {
        List<Dependencia> dependencias = ubicacion.dependencias();
        req.setAttribute("dependenciaUtd", dependencias.stream().filter(Dependencia::isUtd).findFirst().orElse(null));
        Expediente e = (Expediente) req.getAttribute("seguimiento");
        MovimientoExpediente ultimo = e == null ? null : e.getUltimoMovimiento();
        if (ultimo != null && ultimo.getIdDependencia() != null) {
            dependencias.stream().filter(d -> d.getId() == ultimo.getIdDependencia()).findFirst().ifPresent(d -> {
                if (d.isUtd()) {
                    req.setAttribute("expedienteEnUtd", Boolean.TRUE);
                } else {
                    req.setAttribute("oficinaSeguimiento", d);
                }
            });
        }
    }
}

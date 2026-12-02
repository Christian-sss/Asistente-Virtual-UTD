package asistente.infraestructura.entrada.web;

import asistente.aplicacion.servicio.ServicioAutenticacion;
import asistente.aplicacion.servicio.ServicioContenidos;
import asistente.aplicacion.servicio.ServicioEstadistica;
import asistente.aplicacion.servicio.ServicioLimpieza;
import asistente.dominio.excepcion.ReglaNegocioException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;

/**
 * Panel de administración: resumen, bitácora, cambio de contraseña y limpieza manual.
 */
@WebServlet(name = "AdminServlet", urlPatterns = {"/admin", "/admin/bitacora", "/admin/contrasena", "/admin/limpieza"})
public class AdminServlet extends ServletBase {

    @Autowired
    private ServicioContenidos contenidos;
    @Autowired
    private ServicioLimpieza limpieza;
    @Autowired
    private ServicioAutenticacion autenticacion;
    @Autowired
    private ServicioEstadistica estadistica;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        switch (req.getServletPath()) {
            case "/admin/bitacora" -> {
                req.setAttribute("bitacora", contenidos.bitacora(200));
                vista(req, resp, "admin/bitacora");
            }
            case "/admin/contrasena" -> vista(req, resp, "admin/contrasena");
            case "/admin/limpieza" -> redirigir(req, resp, "/admin");
            // Resumen del panel: totales, documentos temporales, última limpieza y últimos cambios.
            default -> {
                req.setAttribute("estadisticas", contenidos.estadisticas());
                req.setAttribute("temporales", limpieza.documentosTemporales());
                req.setAttribute("ultimaLimpieza", limpieza.ultimaEjecucion());
                req.setAttribute("bitacora", contenidos.bitacora(8));
                req.setAttribute("retroPendiente", estadistica.retroalimentacionPendiente());
                vista(req, resp, "admin/panel");
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            // Cambio de contraseña del propio usuario.
            if ("/admin/contrasena".equals(req.getServletPath())) {
                autenticacion.cambiarContrasena(usuario(req), req.getParameter("actual"), req.getParameter("nueva"),
                        req.getParameter("confirmacion"));
                mensaje(req, "success", "Su contraseña se actualizó correctamente.");
                redirigir(req, resp, "/admin");
                return;
            }
            // Limpieza manual: borra ya los documentos vencidos (RN-05).
            if ("/admin/limpieza".equals(req.getServletPath())) {
                int n = limpieza.eliminarVencidos("MANUAL");
                mensaje(req, "success", "Limpieza ejecutada: " + n + " documento(s) vencido(s) eliminado(s).");
            }
            redirigir(req, resp, "/admin");
        } catch (ReglaNegocioException e) {
            mensaje(req, "danger", e.getMessage());
            redirigir(req, resp, req.getServletPath());
        }
    }
}

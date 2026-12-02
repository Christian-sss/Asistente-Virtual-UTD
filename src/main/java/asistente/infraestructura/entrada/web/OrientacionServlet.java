package asistente.infraestructura.entrada.web;

import asistente.aplicacion.servicio.ServicioEstadistica;
import asistente.aplicacion.servicio.ServicioOrientacion;
import asistente.dominio.excepcion.ReglaNegocioException;
import asistente.dominio.modelo.PreguntaGuia;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Identificación del trámite mediante preguntas guiadas sobre el árbol de decisión (RF-04).
 */
@WebServlet(name = "OrientacionServlet", urlPatterns = "/orientacion")
public class OrientacionServlet extends ServletBase {

    private static final String RUTA = "rutaOrientacion";
    @Autowired
    private ServicioOrientacion servicio;
    @Autowired
    private ServicioEstadistica estadistica;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Integer id = entero(req, "pregunta");
        // Sin número de pregunta empieza por la pregunta inicial del árbol.
        PreguntaGuia p = id == null ? servicio.preguntaInicial() : servicio.pregunta(id);
        if (p == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "La pregunta no existe.");
            return;
        }
        // Al empezar de nuevo se limpia el camino de respuestas guardado en la sesión.
        if (p.isInicial()) {
            req.getSession().setAttribute(RUTA, new ArrayList<String>());
        }
        req.setAttribute("pregunta", p);
        vista(req, resp, "orientacion");
    }

    @Override
    @SuppressWarnings("unchecked")
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Integer idOpcion = entero(req, "opcion");
        // Obliga a elegir una opción antes de avanzar.
        if (idOpcion == null) {
            mensaje(req, "warning", "Seleccione una opción para continuar.");
            Integer p = entero(req, "pregunta");
            redirigir(req, resp, "/orientacion" + (p == null ? "" : "?pregunta=" + p));
            return;
        }
        HttpSession s = req.getSession();
        List<String> ruta = (List<String>) s.getAttribute(RUTA);
        if (ruta == null) {
            ruta = new ArrayList<>();
            s.setAttribute(RUTA, ruta);
        }
        try {
            // La opción elegida lleva a otra pregunta o al trámite que corresponde.
            ServicioOrientacion.Siguiente sig = servicio.resolverSiguiente(idOpcion);
            ruta.add(sig.opcionElegida());
            // Si ya se identificó el trámite: se cuenta la consulta y se abre su hoja de ruta.
            if (sig.tramite() != null) {
                s.setAttribute("tramiteIdentificado", sig.tramite().getId());
                estadistica.registrar("ORIENTACION", sig.tramite().getId(), null);
                redirigir(req, resp, "/hoja-ruta?id=" + sig.tramite().getId() + "&identificado=1");
            } else {
                // Si no, se muestra la siguiente pregunta.
                redirigir(req, resp, "/orientacion?pregunta=" + sig.pregunta().getId());
            }
        } catch (ReglaNegocioException e) {
            mensaje(req, "warning", e.getMessage());
            redirigir(req, resp, "/orientacion");
        }
    }
}

package asistente.infraestructura.entrada.web;

import asistente.aplicacion.servicio.ServicioEstadistica;
import asistente.aplicacion.servicio.ServicioNormativa;
import asistente.aplicacion.servicio.ServicioOrientacion;
import asistente.dominio.modelo.Normativa;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;

/**
 * Consulta de normativa: búsqueda por trámite, tipo de documento o palabra clave y detalle con artículos (RF-08).
 */
@WebServlet(name = "NormativaServlet", urlPatterns = {"/normativa", "/normativa/detalle"})
public class NormativaServlet extends ServletBase {

    @Autowired
    private ServicioNormativa servicio;
    @Autowired
    private ServicioOrientacion orientacion;
    @Autowired
    private ServicioEstadistica estadistica;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Detalle de una norma con sus artículos y los requisitos que sustenta.
        if ("/normativa/detalle".equals(req.getServletPath())) {
            Integer id = entero(req, "id");
            Normativa n = id == null ? null : servicio.detalle(id);
            if (n == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "La normativa no existe.");
                return;
            }
            req.setAttribute("normativa", n);
            vista(req, resp, "normativa-detalle");
            return;
        }
        // Filtros de búsqueda: palabra clave, trámite y tipo de documento.
        String q = texto(req, "q");
        Integer tramite = entero(req, "tramite");
        String tipo = texto(req, "tipo");
        req.setAttribute("q", q);
        req.setAttribute("tramiteSel", tramite);
        req.setAttribute("tipoSel", tipo);
        req.setAttribute("tipos", servicio.tipos());
        req.setAttribute("tramites", orientacion.buscarTramites(null, null));
        // Busca las normas que cumplen los filtros.
        req.setAttribute("normativas", servicio.buscar(q, tramite, tipo));
        // Solo se cuenta la consulta si el usuario buscó algo.
        if (q != null || tramite != null || tipo != null) {
            estadistica.registrar("NORMATIVA", tramite, null);
        }
        vista(req, resp, "normativa");
    }
}

package asistente.infraestructura.entrada.web;

import asistente.aplicacion.servicio.ServicioOrientacion;
import asistente.dominio.modelo.Tramite;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;

/**
 * Página de inicio y catálogo de trámites publicados con búsqueda por categoría o palabra clave (RF-03).
 */
@WebServlet(name = "TramiteServlet", urlPatterns = {"", "/inicio", "/tramites", "/tramite"})
public class TramiteServlet extends ServletBase {

    @Autowired
    private ServicioOrientacion servicio;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String ruta = req.getServletPath();
        // Las categorías se cargan siempre para los filtros del buscador.
        req.setAttribute("categorias", servicio.listarCategorias());
        switch (ruta) {
            // Búsqueda por palabra clave (q) y/o categoría; solo trámites publicados.
            case "/tramites" -> {
                String q = texto(req, "q");
                Integer cat = entero(req, "categoria");
                req.setAttribute("q", q);
                req.setAttribute("categoriaSel", cat);
                req.setAttribute("tramites", servicio.buscarTramites(q, cat));
                vista(req, resp, "tramites");
            }
            // Al elegir un trámite se muestra su hoja de ruta (RF-05).
            case "/tramite" -> {
                Integer id = entero(req, "id");
                Tramite t = id == null ? null : servicio.obtenerTramitePublicado(id);
                if (t == null) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND, "El trámite no existe o no está publicado.");
                    return;
                }
                redirigir(req, resp, "/hoja-ruta?id=" + t.getId());
            }
            // Página de inicio con todos los trámites publicados.
            default -> {
                req.setAttribute("tramites", servicio.buscarTramites(null, null));
                vista(req, resp, "inicio");
            }
        }
    }
}

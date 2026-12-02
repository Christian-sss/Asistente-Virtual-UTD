package asistente.infraestructura.entrada.web;

import asistente.aplicacion.servicio.ServicioContenidos;
import asistente.dominio.excepcion.ReglaNegocioException;
import asistente.dominio.modelo.Normativa;
import asistente.dominio.modelo.UsuarioAdministrativo;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Gestión de normativas y sus artículos, con vigencia y fuente oficial (RF-13).
 */
@WebServlet(name = "AdminNormativaServlet", urlPatterns = "/admin/normativas")
public class AdminNormativaServlet extends ServletBase {

    @Autowired
    private ServicioContenidos servicio;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Integer id = entero(req, "id");
        req.setAttribute("normativas", servicio.normativas());
        if (id != null) {
            req.setAttribute("editar", servicio.normativa(id));
        } else if (req.getParameter("nueva") != null) {
            req.setAttribute("editar", new Normativa());
        }
        vista(req, resp, "admin/normativas");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        UsuarioAdministrativo u = usuario(req);
        Integer id = entero(req, "id");
        String accion = req.getParameter("accion");
        try {
            switch (accion == null ? "" : accion) {
                // RF-13: datos de la norma, vigencia y fuente oficial.
                case "guardar" -> {
                    Normativa n = new Normativa();
                    n.setId(id == null ? 0 : id);
                    n.setTipo(texto(req, "tipo"));
                    n.setNumero(texto(req, "numero"));
                    n.setTitulo(texto(req, "titulo"));
                    n.setOrganoEmisor(texto(req, "organoEmisor"));
                    String f = texto(req, "fechaAprobacion");
                    n.setFechaAprobacion(f == null ? null : LocalDate.parse(f));
                    n.setVigente(req.getParameter("vigente") != null);
                    n.setFuenteOficial(texto(req, "fuenteOficial"));
                    id = servicio.guardarNormativa(u, n);
                    mensaje(req, "success", "Normativa guardada; se actualizó su fecha de verificación.");
                }
                // Agrega un artículo a la norma; luego se puede vincular a requisitos.
                case "articulo" -> {
                    servicio.agregarArticulo(u, id, texto(req, "numeroArticulo"), texto(req, "contenido"));
                    mensaje(req, "success", "Artículo agregado.");
                }
                case "eliminarArticulo" -> {
                    servicio.eliminarArticulo(u, enteroObligatorio(req, "idArticulo"));
                    mensaje(req, "success", "Artículo eliminado.");
                }
                default -> mensaje(req, "warning", "Acción no reconocida.");
            }
        } catch (ReglaNegocioException e) {
            mensaje(req, "danger", e.getMessage());
        } catch (DateTimeParseException e) {
            // La fecha llega como aaaa-mm-dd desde el formulario.
            mensaje(req, "danger", "La fecha de aprobación no es válida.");
        }
        redirigir(req, resp, "/admin/normativas" + (id == null ? "" : "?id=" + id));
    }
}

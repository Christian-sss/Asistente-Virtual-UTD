package asistente.infraestructura.entrada.web;

import asistente.aplicacion.servicio.ServicioContenidos;
import asistente.dominio.excepcion.ReglaNegocioException;
import asistente.dominio.modelo.Paso;
import asistente.dominio.modelo.ReglaRevision;
import asistente.dominio.modelo.Requisito;
import asistente.dominio.modelo.Tramite;
import asistente.dominio.modelo.UsuarioAdministrativo;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;

/**
 * Gestión de trámites y pasos (RF-12), requisitos con sustento normativo y reglas de revisión (RF-13).
 * Los cambios quedan pendientes hasta que el personal de la UTD los valida (RF-15).
 */
@WebServlet(name = "AdminTramiteServlet", urlPatterns = {"/admin/tramites", "/admin/tramite"})
public class AdminTramiteServlet extends ServletBase {

    @Autowired
    private ServicioContenidos servicio;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Listado de todos los trámites con su estado de publicación.
        if ("/admin/tramites".equals(req.getServletPath())) {
            req.setAttribute("tramites", servicio.listarTramites());
            vista(req, resp, "admin/tramites");
            return;
        }
        Integer id = entero(req, "id");
        // Sin id se abre el formulario vacío para un trámite nuevo.
        Tramite t = id == null ? new Tramite() : servicio.tramite(id);
        if (t == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "El trámite no existe.");
            return;
        }
        req.setAttribute("tramite", t);
        req.setAttribute("categorias", servicio.categorias());
        req.setAttribute("puntos", servicio.puntos());
        // Reglas y artículos solo existen cuando el trámite ya fue guardado.
        if (id != null) {
            req.setAttribute("reglas", servicio.reglas(id));
            req.setAttribute("articulos", servicio.articulos());
        }
        vista(req, resp, "admin/tramite");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        UsuarioAdministrativo u = usuario(req);
        Integer id = entero(req, "id");
        String accion = req.getParameter("accion");
        String ancla = "";
        try {
            switch (accion == null ? "" : accion) {
                // RF-12: datos generales del trámite; queda pendiente de validación (RF-15).
                case "guardar" -> {
                    Tramite t = new Tramite();
                    t.setId(id == null ? 0 : id);
                    t.setIdCategoria(enteroObligatorio(req, "idCategoria"));
                    t.setIdPunto(entero(req, "idPunto"));
                    t.setCodigo(texto(req, "codigo"));
                    t.setCodigoTupa(texto(req, "codigoTupa"));
                    t.setNombre(texto(req, "nombre"));
                    t.setDescripcion(texto(req, "descripcion"));
                    t.setDirigidoA(texto(req, "dirigidoA"));
                    t.setDerechoPago(decimal(req, "derechoPago"));
                    t.setDetallePago(texto(req, "detallePago"));
                    t.setPlazoReferencial(texto(req, "plazoReferencial"));
                    t.setCalificacion(texto(req, "calificacion"));
                    id = servicio.guardarTramite(u, t);
                    mensaje(req, "success", "Datos del trámite guardados. Los cambios quedan pendientes de validación por el personal de la UTD.");
                }
                // Quita el trámite de la vista pública.
                case "retirar" -> {
                    servicio.retirar(u, id);
                    mensaje(req, "success", "Trámite retirado de la publicación. Para volver a publicarlo, el personal de la UTD debe validarlo.");
                }
                case "puntoPaso" -> {
                    servicio.asignarPuntoPaso(u, id, enteroObligatorio(req, "idPaso"), entero(req, "idPunto"));
                    mensaje(req, "success", "Ubicación del paso actualizada; el cambio queda pendiente de validación.");
                    ancla = "#pasos";
                }
                // RF-12: agrega un paso (puede ser de pago previo y tener oficina).
                case "paso" -> {
                    Paso p = new Paso();
                    p.setIdTramite(id);
                    p.setDescripcion(texto(req, "descripcion"));
                    p.setPagoPrevio(req.getParameter("pagoPrevio") != null);
                    p.setIdPunto(entero(req, "idPunto"));
                    servicio.agregarPaso(u, p);
                    mensaje(req, "success", "Paso agregado.");
                    ancla = "#pasos";
                }
                case "eliminarPaso" -> {
                    servicio.eliminarPaso(u, id, enteroObligatorio(req, "idPaso"));
                    mensaje(req, "success", "Paso eliminado.");
                    ancla = "#pasos";
                }
                // RF-13: agrega un requisito con el artículo que lo sustenta.
                case "requisito" -> {
                    Requisito r = new Requisito();
                    r.setIdTramite(id);
                    r.setDescripcion(texto(req, "descripcion"));
                    r.setObligatorio(req.getParameter("obligatorio") != null);
                    servicio.agregarRequisito(u, r, entero(req, "idArticulo"));
                    mensaje(req, "success", "Requisito agregado con su sustento normativo.");
                    ancla = "#requisitos";
                }
                case "eliminarRequisito" -> {
                    servicio.eliminarRequisito(u, id, enteroObligatorio(req, "idRequisito"));
                    mensaje(req, "success", "Requisito eliminado.");
                    ancla = "#requisitos";
                }
                // RF-13: une o separa un requisito de un artículo normativo.
                case "vincular" -> {
                    servicio.vincularArticulo(u, enteroObligatorio(req, "idRequisito"), enteroObligatorio(req, "idArticulo"));
                    mensaje(req, "success", "Artículo normativo vinculado.");
                    ancla = "#requisitos";
                }
                case "desvincular" -> {
                    servicio.desvincularArticulo(u, enteroObligatorio(req, "idRequisito"), enteroObligatorio(req, "idArticulo"));
                    mensaje(req, "success", "Vínculo normativo retirado.");
                    ancla = "#requisitos";
                }
                // RF-13: regla que se aplicará al revisar documentos, sin recompilar.
                case "regla" -> {
                    ReglaRevision r = new ReglaRevision();
                    r.setIdTramite(id);
                    r.setCriterio(texto(req, "criterio"));
                    r.setTipo(texto(req, "tipo"));
                    r.setExpresion(texto(req, "expresion"));
                    r.setMensajeCorreccion(texto(req, "mensajeCorreccion"));
                    servicio.agregarRegla(u, r);
                    mensaje(req, "success", "Regla de revisión agregada. Se aplicará en la siguiente revisión, sin recompilar.");
                    ancla = "#reglas";
                }
                case "activarRegla", "desactivarRegla" -> {
                    servicio.cambiarRegla(u, enteroObligatorio(req, "idRegla"), "activarRegla".equals(accion));
                    mensaje(req, "success", "Estado de la regla actualizado.");
                    ancla = "#reglas";
                }
                case "eliminarRegla" -> {
                    servicio.eliminarRegla(u, enteroObligatorio(req, "idRegla"));
                    mensaje(req, "success", "Regla eliminada.");
                    ancla = "#reglas";
                }
                default -> mensaje(req, "warning", "Acción no reconocida.");
            }
        } catch (ReglaNegocioException e) {
            mensaje(req, "danger", e.getMessage());
        }
        // Vuelve al trámite, a la sección donde se hizo el cambio.
        redirigir(req, resp, id == null ? "/admin/tramite" : "/admin/tramite?id=" + id + ancla);
    }
}

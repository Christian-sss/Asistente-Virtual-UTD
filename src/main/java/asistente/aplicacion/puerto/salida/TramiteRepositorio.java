package asistente.aplicacion.puerto.salida;

import asistente.dominio.modelo.Categoria;
import asistente.dominio.modelo.Paso;
import asistente.dominio.modelo.PuntoAtencion;
import asistente.dominio.modelo.Requisito;
import asistente.dominio.modelo.Tramite;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Puerto de salida hacia la base de datos. Acceso a trámites, categorías, pasos, requisitos y puntos de
 * atención.
 * <p>
 * Lo implementa el adaptador {@code TramiteDAO}.
 */
public interface TramiteRepositorio {

    List<Categoria> listarCategorias(Connection cn) throws SQLException;

    /** Trámites visibles al público (con una versión publicada), filtrados por texto y categoría. */
    List<Tramite> buscarPublicados(Connection cn, String texto, Integer idCategoria) throws SQLException;

    List<Tramite> listarTodos(Connection cn) throws SQLException;

    /** Trámite con su punto de atención, pasos y requisitos (con sustento normativo). */
    Tramite buscarPorId(Connection cn, int id) throws SQLException;

    List<Paso> listarPasos(Connection cn, int idTramite) throws SQLException;

    List<Requisito> listarRequisitos(Connection cn, int idTramite) throws SQLException;

    PuntoAtencion buscarPunto(Connection cn, int idPunto) throws SQLException;

    List<PuntoAtencion> listarPuntos(Connection cn) throws SQLException;

    int insertar(Connection cn, Tramite t) throws SQLException;

    void actualizar(Connection cn, Tramite t) throws SQLException;

    /** Versión publicada serializada, o null si el trámite nunca se validó con este mecanismo. */
    byte[] leerVersionPublicada(Connection cn, int idTramite) throws SQLException;

    /** Guarda la versión que ve el público (antes de un cambio o al aprobarse). */
    void guardarVersionPublicada(Connection cn, int idTramite, byte[] version) throws SQLException;

    /** RN-11: el cambio queda pendiente de validación; la versión publicada sigue visible. */
    void marcarPendiente(Connection cn, int idTramite) throws SQLException;

    void aprobar(Connection cn, int idTramite, byte[] version) throws SQLException;

    void devolver(Connection cn, int idTramite, String observacion) throws SQLException;

    /** Retira el trámite de la vista pública (queda pendiente de una nueva validación). */
    void retirar(Connection cn, int idTramite) throws SQLException;

    List<Tramite> listarPorEstado(Connection cn, String estado) throws SQLException;

    int guardarCategoria(Connection cn, Categoria c) throws SQLException;

    int contarTramitesDeCategoria(Connection cn, int idCategoria) throws SQLException;

    void eliminarCategoria(Connection cn, int idCategoria) throws SQLException;

    void insertarPaso(Connection cn, Paso p) throws SQLException;

    void eliminarPaso(Connection cn, int idTramite, int idPaso) throws SQLException;

    /** Asigna (o quita) el punto de atención de un paso para la secuencia de visita (RF-09). */
    void asignarPuntoPaso(Connection cn, int idTramite, int idPaso, Integer idPunto) throws SQLException;

    /** Trámite al que pertenece un requisito (para marcarlo pendiente al cambiar su sustento). */
    Integer tramiteDeRequisito(Connection cn, int idRequisito) throws SQLException;

    int insertarRequisito(Connection cn, Requisito r) throws SQLException;

    void eliminarRequisito(Connection cn, int idTramite, int idRequisito) throws SQLException;

    void vincularArticulo(Connection cn, int idRequisito, int idArticulo) throws SQLException;

    void desvincularArticulo(Connection cn, int idRequisito, int idArticulo) throws SQLException;

    /** Requisitos obligatorios sin artículo de una norma vigente (impiden publicar). */
    int contarRequisitosSinSustento(Connection cn, int idTramite) throws SQLException;

    int contar(Connection cn, String condicion) throws SQLException;
}

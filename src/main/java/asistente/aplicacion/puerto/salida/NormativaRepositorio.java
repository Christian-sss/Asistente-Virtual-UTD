package asistente.aplicacion.puerto.salida;

import asistente.dominio.modelo.ArticuloNormativo;
import asistente.dominio.modelo.Normativa;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Puerto de salida hacia la base de datos. Acceso a normativas, artículos y requisitos que sustentan.
 * <p>
 * Lo implementa el adaptador {@code NormativaDAO}.
 */
public interface NormativaRepositorio {

    /** Normativas que coinciden con el texto (en la norma, sus artículos o los trámites que sustenta). */
    List<Normativa> buscar(Connection cn, String texto, Integer idTramite) throws SQLException;

    /** Búsqueda por palabra clave, trámite y tipo de documento normativo (RF-08). */
    List<Normativa> buscar(Connection cn, String texto, Integer idTramite, String tipo) throws SQLException;

    Normativa buscarPorId(Connection cn, int id) throws SQLException;

    /** Artículos de una norma con los requisitos que sustentan (opcionalmente de un trámite). */
    List<ArticuloNormativo> listarArticulos(Connection cn, int idNormativa, Integer idTramite) throws SQLException;

    /** Todos los artículos, para vincularlos a requisitos desde el panel. */
    List<ArticuloNormativo> listarTodosArticulos(Connection cn) throws SQLException;

    int insertar(Connection cn, Normativa n) throws SQLException;

    void actualizar(Connection cn, Normativa n) throws SQLException;

    void insertarArticulo(Connection cn, int idNormativa, String numero, String contenido) throws SQLException;

    void eliminarArticulo(Connection cn, int idArticulo) throws SQLException;

    /** Tipos de documento normativo registrados (Ley, Resolución Rectoral, ...). */
    List<String> listarTipos(Connection cn) throws SQLException;
}

package asistente.aplicacion.puerto.salida;

import asistente.dominio.modelo.ResultadoCriterio;
import asistente.dominio.modelo.RevisionDocumento;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Puerto de salida hacia la base de datos. Acceso a las revisiones preliminares temporales y sus resultados
 * por criterio.
 * <p>
 * Lo implementa el adaptador {@code RevisionDocumentoDAO}.
 */
public interface RevisionDocumentoRepositorio {

    int registrar(Connection cn, RevisionDocumento r) throws SQLException;

    void guardarResultados(Connection cn, int idRevision, List<ResultadoCriterio> resultados) throws SQLException;

    /** La revisión solo se entrega a la sesión que cargó el documento. */
    RevisionDocumento buscar(Connection cn, int idRevision, String token) throws SQLException;

    List<ResultadoCriterio> listarResultados(Connection cn, int idRevision) throws SQLException;

    void actualizarResultado(Connection cn, int idResultado, int idRevision, String resultado, String detalle) throws SQLException;

    void actualizarEstado(Connection cn, int idRevision, String estado) throws SQLException;

    List<RevisionDocumento> buscarVencidas(Connection cn, LocalDateTime ahora) throws SQLException;

    void eliminar(Connection cn, int idRevision) throws SQLException;

    int contarActivas(Connection cn) throws SQLException;

    void registrarLimpieza(Connection cn, int eliminados, String origen) throws SQLException;

    /** Fecha y cantidad de la última ejecución de la limpieza, o null. */
    String ultimaLimpieza(Connection cn) throws SQLException;
}

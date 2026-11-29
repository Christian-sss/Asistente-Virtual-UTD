package asistente.aplicacion.puerto.salida;

import asistente.dominio.modelo.ReglaRevision;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Puerto de salida hacia la base de datos. Acceso a las reglas de revisión formal parametrizadas por trámite.
 * <p>
 * Lo implementa el adaptador {@code ReglaRevisionDAO}.
 */
public interface ReglaRevisionRepositorio {

    List<ReglaRevision> listarPorTramite(Connection cn, int idTramite, boolean soloActivas) throws SQLException;

    void insertar(Connection cn, ReglaRevision r) throws SQLException;

    void cambiarActiva(Connection cn, int idRegla, boolean activa) throws SQLException;

    String mensajeCorreccion(Connection cn, int idRegla) throws SQLException;

    void eliminar(Connection cn, int idRegla) throws SQLException;
}

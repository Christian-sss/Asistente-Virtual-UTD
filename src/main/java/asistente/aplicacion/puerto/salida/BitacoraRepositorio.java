package asistente.aplicacion.puerto.salida;

import asistente.dominio.modelo.BitacoraCambio;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Puerto de salida hacia la base de datos. Acceso a la bitácora de cambios administrativos.
 * <p>
 * Lo implementa el adaptador {@code BitacoraDAO}.
 */
public interface BitacoraRepositorio {

    /** Se invoca con la misma conexión (transacción) que realiza el cambio. */
    void insertar(Connection cn, Integer idUsuario, String entidad, String accion,
                         String valorAnterior, String valorNuevo) throws SQLException;

    List<BitacoraCambio> listarRecientes(Connection cn, int limite) throws SQLException;
}

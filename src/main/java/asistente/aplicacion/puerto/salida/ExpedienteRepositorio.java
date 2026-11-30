package asistente.aplicacion.puerto.salida;

import asistente.dominio.modelo.Expediente;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Puerto de salida hacia la base de datos. Expedientes y sus movimientos para el seguimiento (RF-10).
 * <p>
 * Lo implementa el adaptador {@code ExpedienteDAO}.
 */
public interface ExpedienteRepositorio {

    /** Expediente con sus movimientos si el número y la huella del DNI coinciden; si no, null. */
    Expediente buscar(Connection cn, String numero, String dniHash) throws SQLException;
}

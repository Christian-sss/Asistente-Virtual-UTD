package asistente.infraestructura.salida.persistencia;

import asistente.aplicacion.puerto.salida.ExpedienteRepositorio;
import asistente.dominio.modelo.Expediente;
import asistente.dominio.modelo.MovimientoExpediente;
import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Acceso a los expedientes y sus movimientos (seguimiento, RF-10).
 */
@Repository
public class ExpedienteDAO implements ExpedienteRepositorio {

    @Override
    public Expediente buscar(Connection cn, String numero, String dniHash) throws SQLException {
        String sql = "SELECT e.numero, e.id_tramite, e.fecha_recepcion, t.nombre AS tramite, t.plazo_referencial "
                + "FROM expediente e LEFT JOIN tramite t USING (id_tramite) WHERE e.numero = ? AND e.dni_hash = ?";
        Expediente e;
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, numero);
            ps.setString(2, dniHash);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                e = new Expediente();
                e.setNumero(rs.getString("numero"));
                e.setIdTramite((Integer) rs.getObject("id_tramite"));
                e.setTramite(rs.getString("tramite"));
                e.setPlazoReferencial(rs.getString("plazo_referencial"));
                e.setFechaRecepcion(rs.getTimestamp("fecha_recepcion").toLocalDateTime());
            }
        }
        String movimientos = "SELECT m.estado, m.id_dependencia, d.nombre AS dependencia, m.detalle, m.fecha "
                + "FROM movimiento_expediente m LEFT JOIN dependencia d USING (id_dependencia) "
                + "WHERE m.numero = ? ORDER BY m.fecha, m.id_movimiento";
        try (PreparedStatement ps = cn.prepareStatement(movimientos)) {
            ps.setString(1, numero);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    MovimientoExpediente m = new MovimientoExpediente();
                    m.setEstado(rs.getString("estado"));
                    m.setIdDependencia((Integer) rs.getObject("id_dependencia"));
                    m.setDependencia(rs.getString("dependencia"));
                    m.setDetalle(rs.getString("detalle"));
                    m.setFecha(rs.getTimestamp("fecha").toLocalDateTime());
                    e.getMovimientos().add(m);
                }
            }
        }
        return e;
    }
}

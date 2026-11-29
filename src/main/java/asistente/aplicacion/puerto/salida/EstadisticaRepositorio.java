package asistente.aplicacion.puerto.salida;

import asistente.dominio.modelo.ResultadoCriterio;
import asistente.dominio.modelo.Retroalimentacion;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Puerto de salida hacia la base de datos. Registro anónimo de consultas y observaciones, retroalimentación y
 * reportes por periodo (RF-11, RF-16, RN-14). No se guarda ningún dato personal ni el texto de los
 * documentos.
 * <p>
 * Lo implementa el adaptador {@code EstadisticaDAO}.
 */
public interface EstadisticaRepositorio {

    /** Resultado tabular de un reporte: se muestra en pantalla y se exporta a CSV. */
    record Reporte(String titulo, List<String> columnas, List<List<String>> filas) {
    }

    void registrarConsulta(Connection cn, String tipo, Integer idTramite, Integer idDependencia) throws SQLException;

    void registrarObservaciones(Connection cn, int idRevision, int idTramite, List<ResultadoCriterio> resultados)
            throws SQLException;

    /** Actualiza el resultado registrado de un criterio tras la confirmación asistida. */
    void actualizarObservacion(Connection cn, int idRevision, String criterio, String resultado) throws SQLException;

    void registrarRetroalimentacion(Connection cn, Retroalimentacion r) throws SQLException;

    List<Retroalimentacion> listarRetroalimentacion(Connection cn, LocalDate desde, LocalDate hasta) throws SQLException;

    void marcarAtendida(Connection cn, int id, boolean atendida) throws SQLException;

    int contarRetroalimentacionPendiente(Connection cn) throws SQLException;

    Reporte tramitesMasConsultados(Connection cn, LocalDate desde, LocalDate hasta) throws SQLException;

    Reporte consultasPorServicio(Connection cn, LocalDate desde, LocalDate hasta) throws SQLException;

    Reporte observacionesFrecuentes(Connection cn, LocalDate desde, LocalDate hasta) throws SQLException;

    Reporte retroalimentacion(Connection cn, LocalDate desde, LocalDate hasta) throws SQLException;

    Reporte bitacora(Connection cn, LocalDate desde, LocalDate hasta) throws SQLException;
}

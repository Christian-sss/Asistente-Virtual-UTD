package asistente.aplicacion.puerto.salida;

import asistente.dominio.modelo.CanalDigital;
import asistente.dominio.modelo.Dependencia;
import asistente.dominio.modelo.PuntoAtencion;
import asistente.dominio.modelo.ReglaDerivacion;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Puerto de salida hacia la base de datos. Acceso a dependencias, puntos de atención, canales digitales y
 * reglas de derivación (RF-09, RF-10, RF-14).
 * <p>
 * Lo implementa el adaptador {@code UbicacionDAO}.
 */
public interface UbicacionRepositorio {

    /** Dependencias con sus puntos de atención y canales digitales. */
    List<Dependencia> listarDependencias(Connection cn) throws SQLException;

    Dependencia buscarDependencia(Connection cn, int id) throws SQLException;

    int guardarDependencia(Connection cn, Dependencia d) throws SQLException;

    int contarPuntosDeDependencia(Connection cn, int idDependencia) throws SQLException;

    void eliminarDependencia(Connection cn, int id) throws SQLException;

    int guardarPunto(Connection cn, PuntoAtencion p) throws SQLException;

    void eliminarPunto(Connection cn, int id) throws SQLException;

    List<CanalDigital> listarCanales(Connection cn, Integer idDependencia) throws SQLException;

    void guardarCanal(Connection cn, CanalDigital c) throws SQLException;

    void eliminarCanal(Connection cn, int id) throws SQLException;

    List<ReglaDerivacion> listarReglas(Connection cn, boolean soloActivas) throws SQLException;

    void guardarRegla(Connection cn, ReglaDerivacion r) throws SQLException;

    void eliminarRegla(Connection cn, int id) throws SQLException;
}

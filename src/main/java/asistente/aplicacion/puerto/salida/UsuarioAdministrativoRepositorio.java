package asistente.aplicacion.puerto.salida;

import asistente.dominio.modelo.UsuarioAdministrativo;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Puerto de salida hacia la base de datos. Acceso a los usuarios del panel de administración.
 * <p>
 * Lo implementa el adaptador {@code UsuarioAdministrativoDAO}.
 */
public interface UsuarioAdministrativoRepositorio {

    UsuarioAdministrativo buscarPorUsuario(Connection cn, String usuario) throws SQLException;

    void actualizarHash(Connection cn, int idUsuario, String hash) throws SQLException;

    List<UsuarioAdministrativo> listar(Connection cn) throws SQLException;

    UsuarioAdministrativo buscarPorId(Connection cn, int id) throws SQLException;

    int insertar(Connection cn, UsuarioAdministrativo u, String hash) throws SQLException;

    void actualizar(Connection cn, UsuarioAdministrativo u) throws SQLException;

    /** RN-15: los usuarios no se eliminan; se desactivan para conservar la trazabilidad. */
    void cambiarActivo(Connection cn, int id, boolean activo) throws SQLException;

    int contarAdministradoresActivos(Connection cn) throws SQLException;
}

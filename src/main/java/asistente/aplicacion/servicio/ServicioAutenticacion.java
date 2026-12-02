package asistente.aplicacion.servicio;

import asistente.aplicacion.puerto.salida.BitacoraRepositorio;
import asistente.aplicacion.puerto.salida.UsuarioAdministrativoRepositorio;
import asistente.dominio.excepcion.ReglaNegocioException;
import asistente.dominio.modelo.UsuarioAdministrativo;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Service;

/**
 * Autenticación del usuario administrativo con BCrypt y registro del acceso (RF-01).
 */
@Service
public class ServicioAutenticacion extends ServicioBase {

    private final UsuarioAdministrativoRepositorio usuarioDAO;
    private final BitacoraRepositorio bitacoraDAO;

    /** Spring crea este servicio y le entrega sus dependencias (inyección por constructor). */
    public ServicioAutenticacion(UsuarioAdministrativoRepositorio usuarioDAO, BitacoraRepositorio bitacoraDAO) {
        this.usuarioDAO = usuarioDAO;
        this.bitacoraDAO = bitacoraDAO;
    }

    /** Devuelve el usuario si las credenciales son válidas y está activo; si no, null. */
    public UsuarioAdministrativo autenticar(String usuario, String contrasena) {
        if (usuario == null || contrasena == null || usuario.isBlank()) {
            return null;
        }
        return enTransaccion(cn -> {
            // Busca al usuario y compara la contraseña con su hash BCrypt.
            UsuarioAdministrativo u = usuarioDAO.buscarPorUsuario(cn, usuario.trim());
            if (u == null || !u.isActivo() || !BCrypt.checkpw(contrasena, u.getHashContrasena())) {
                // Los intentos fallidos también quedan en la bitácora.
                bitacoraDAO.insertar(cn, u == null ? null : u.getId(), "sesion", "ACCESO_FALLIDO", null, usuario.trim());
                return null;
            }
            bitacoraDAO.insertar(cn, u.getId(), "sesion", "ACCESO", null, u.getUsuario() + " (" + u.getRol() + ")");
            // El hash no se guarda en la sesión.
            u.setHashContrasena(null);
            return u;
        });
    }

    public void cerrarSesion(UsuarioAdministrativo u) {
        enTransaccion(cn -> {
            bitacoraDAO.insertar(cn, u.getId(), "sesion", "CIERRE", null, u.getUsuario());
            return null;
        });
    }

    public void cambiarContrasena(UsuarioAdministrativo u, String actual, String nueva, String confirmacion) {
        // Mínimo 8 caracteres, con al menos una letra y un número.
        if (nueva == null || nueva.length() < 8 || !nueva.matches(".*\\d.*") || !nueva.matches(".*[A-Za-z].*")) {
            throw new ReglaNegocioException("La nueva contraseña debe tener al menos 8 caracteres, con letras y números.");
        }
        if (!nueva.equals(confirmacion)) {
            throw new ReglaNegocioException("La confirmación no coincide con la nueva contraseña.");
        }
        enTransaccion(cn -> {
            UsuarioAdministrativo actualBD = usuarioDAO.buscarPorUsuario(cn, u.getUsuario());
            if (actualBD == null || !BCrypt.checkpw(actual == null ? "" : actual, actualBD.getHashContrasena())) {
                throw new ReglaNegocioException("La contraseña actual no es correcta.");
            }
            // Se guarda solo el hash de la nueva contraseña, nunca el texto.
            usuarioDAO.actualizarHash(cn, u.getId(), BCrypt.hashpw(nueva, BCrypt.gensalt(10)));
            bitacoraDAO.insertar(cn, u.getId(), "usuario_administrativo", "CAMBIO_CONTRASENA", null, u.getUsuario());
            return null;
        });
    }
}

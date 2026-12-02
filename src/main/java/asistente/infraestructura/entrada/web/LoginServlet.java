package asistente.infraestructura.entrada.web;

import asistente.aplicacion.servicio.ServicioAutenticacion;
import asistente.dominio.modelo.UsuarioAdministrativo;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;

/**
 * Inicio y cierre de sesión del usuario administrativo (RF-01).
 */
@WebServlet(name = "LoginServlet", urlPatterns = {"/login", "/logout"})
public class LoginServlet extends ServletBase {

    @Autowired
    private ServicioAutenticacion servicio;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Si ya inició sesión, no muestra el login y lo envía al panel.
        if (usuario(req) != null) {
            redirigir(req, resp, "/admin");
            return;
        }
        // Aviso cuando AuthFilter cerró la sesión porque la cuenta fue desactivada.
        if (req.getParameter("desactivado") != null) {
            req.setAttribute("error", "Su cuenta fue desactivada. Consulte con el administrador de contenidos.");
        }
        vista(req, resp, "login");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Rechaza el envío si no trae el token de seguridad del formulario.
        if (!csrfValido(req)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Solicitud no válida (token de seguridad).");
            return;
        }
        // Cerrar sesión: registra la salida en la bitácora y borra la sesión.
        if ("/logout".equals(req.getServletPath())) {
            UsuarioAdministrativo u = usuario(req);
            if (u != null) {
                servicio.cerrarSesion(u);
            }
            req.getSession().invalidate();
            redirigir(req, resp, "/login?salida=1");
            return;
        }
        // Verifica usuario y contraseña (BCrypt); devuelve null si no coinciden o está inactivo.
        UsuarioAdministrativo u = servicio.autenticar(texto(req, "usuario"), req.getParameter("contrasena"));
        if (u == null) {
            req.setAttribute("error", "Usuario o contraseña incorrectos, o usuario desactivado.");
            req.setAttribute("usuarioIngresado", texto(req, "usuario"));
            vista(req, resp, "login");
            return;
        }
        // Nueva sesión para evitar la fijación de sesión.
        req.getSession().invalidate();
        HttpSession s = req.getSession(true);
        s.setAttribute(USUARIO, u);
        // La sesión se cierra sola tras 30 minutos sin actividad.
        s.setMaxInactiveInterval(30 * 60);
        tokenCsrf(s);
        redirigir(req, resp, "/admin");
    }
}

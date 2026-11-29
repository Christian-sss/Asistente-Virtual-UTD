package asistente.infraestructura.entrada.web;

import asistente.infraestructura.configuracion.Configuracion;
import asistente.infraestructura.salida.persistencia.ConexionBD;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;

/**
 * Carga la configuración e inicia el pool de conexiones al desplegar la aplicación.
 */
public class AplicacionListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        Configuracion.cargar(sce.getServletContext());
        ConexionBD.iniciar();
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        ConexionBD.cerrar();
    }
}

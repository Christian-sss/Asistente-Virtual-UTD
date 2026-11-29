package asistente;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.server.servlet.context.ServletComponentScan;

/**
 * Punto de entrada del Asistente Virtual UTD (Spring Boot).
 * <p>
 * {@code @ServletComponentScan} registra los servlets existentes anotados con {@code @WebServlet};
 * los filtros y listeners se registran en {@link asistente.infraestructura.configuracion.ConfiguracionWeb}.
 */
@SpringBootApplication
@ServletComponentScan
public class AsistenteVirtualApplication {

    public static void main(String[] args) {
        SpringApplication.run(AsistenteVirtualApplication.class, args);
    }
}

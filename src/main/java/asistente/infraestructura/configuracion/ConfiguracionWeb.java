package asistente.infraestructura.configuracion;

import asistente.aplicacion.servicio.ServicioLimpieza;
import asistente.aplicacion.servicio.ServicioUsuarios;
import asistente.infraestructura.entrada.web.AplicacionListener;
import asistente.infraestructura.entrada.web.AuthFilter;
import asistente.infraestructura.entrada.web.CodificacionFilter;
import asistente.infraestructura.entrada.web.LimpiezaArchivosListener;
import org.springframework.boot.web.error.ErrorPage;
import org.springframework.boot.web.error.ErrorPageRegistrar;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.web.servlet.ServletListenerRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;

/**
 * Reemplaza al antiguo WEB-INF/web.xml: registra los listeners, filtros y páginas de error
 * en el mismo orden que tenía el descriptor. Spring entrega los servicios que necesitan.
 */
@Configuration
public class ConfiguracionWeb {

    private static final String PAGINA_ERROR = "/WEB-INF/vistas/error.jsp";

    // Orden de inicio: configuración y pool de conexiones, luego la tarea de limpieza (RF-17)
    @Bean
    public ServletListenerRegistrationBean<AplicacionListener> aplicacionListener() {
        ServletListenerRegistrationBean<AplicacionListener> registro =
                new ServletListenerRegistrationBean<>(new AplicacionListener());
        registro.setOrder(1);
        return registro;
    }

    @Bean
    public ServletListenerRegistrationBean<LimpiezaArchivosListener> limpiezaArchivosListener(ServicioLimpieza servicio) {
        ServletListenerRegistrationBean<LimpiezaArchivosListener> registro =
                new ServletListenerRegistrationBean<>(new LimpiezaArchivosListener(servicio));
        registro.setOrder(2);
        return registro;
    }

    // Orden de filtros: codificación y token CSRF, luego control de acceso al panel
    @Bean
    public FilterRegistrationBean<CodificacionFilter> codificacionFilter() {
        FilterRegistrationBean<CodificacionFilter> registro = new FilterRegistrationBean<>(new CodificacionFilter());
        registro.addUrlPatterns("/*");
        registro.setOrder(1);
        return registro;
    }

    @Bean
    public FilterRegistrationBean<AuthFilter> authFilter(ServicioUsuarios usuarios) {
        FilterRegistrationBean<AuthFilter> registro = new FilterRegistrationBean<>(new AuthFilter(usuarios));
        registro.addUrlPatterns("/admin/*");
        registro.setOrder(2);
        return registro;
    }

    // Páginas de error propias (403, 404 y cualquier excepción)
    @Bean
    public ErrorPageRegistrar paginasDeError() {
        return registry -> registry.addErrorPages(
                new ErrorPage(HttpStatus.FORBIDDEN, PAGINA_ERROR),
                new ErrorPage(HttpStatus.NOT_FOUND, PAGINA_ERROR),
                new ErrorPage(Throwable.class, PAGINA_ERROR));
    }
}

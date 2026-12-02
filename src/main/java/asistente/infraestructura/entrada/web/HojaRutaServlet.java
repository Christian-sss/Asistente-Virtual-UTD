package asistente.infraestructura.entrada.web;

import asistente.aplicacion.servicio.ServicioEstadistica;
import asistente.aplicacion.servicio.ServicioOrientacion;
import asistente.dominio.modelo.Tramite;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;

/**
 * Hoja de ruta del trámite en pantalla y en PDF, con el aviso de carácter referencial (RF-05).
 */
@WebServlet(name = "HojaRutaServlet", urlPatterns = {"/hoja-ruta", "/hoja-ruta/pdf"})
public class HojaRutaServlet extends ServletBase {

    @Autowired
    private ServicioOrientacion servicio;
    @Autowired
    private ServicioEstadistica estadistica;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Integer id = entero(req, "id");
        // Solo se muestra la hoja de ruta de un trámite publicado.
        Tramite t = id == null ? null : servicio.obtenerTramitePublicado(id);
        if (t == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "El trámite no existe o no está publicado.");
            return;
        }
        // La misma ruta sirve para verla en pantalla o descargarla en PDF.
        boolean pdf = "/hoja-ruta/pdf".equals(req.getServletPath());
        estadistica.registrar(pdf ? "PDF" : "HOJA_RUTA", t.getId(), null);
        // Arma el PDF con PDFBox y lo envía como archivo descargable.
        if (pdf) {
            byte[] archivo = new GeneradorHojaRutaPdf().generar(t);
            resp.setContentType("application/pdf");
            resp.setHeader("Content-Disposition", "attachment; filename=\"hoja-de-ruta-" + t.getCodigo() + ".pdf\"");
            resp.setContentLength(archivo.length);
            resp.getOutputStream().write(archivo);
            return;
        }
        // Vista en pantalla: pasos, requisitos, aviso referencial y secuencia de oficinas.
        req.setAttribute("tramite", t);
        req.setAttribute("aviso", GeneradorHojaRutaPdf.AVISO_REFERENCIAL);
        req.setAttribute("identificado", req.getParameter("identificado") != null);
        req.setAttribute("secuencia", t.getSecuenciaVisita());
        vista(req, resp, "hoja-ruta");
    }
}

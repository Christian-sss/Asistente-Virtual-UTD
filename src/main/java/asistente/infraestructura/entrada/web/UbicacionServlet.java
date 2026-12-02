package asistente.infraestructura.entrada.web;

import asistente.aplicacion.servicio.ServicioEstadistica;
import asistente.aplicacion.servicio.ServicioOrientacion;
import asistente.aplicacion.servicio.ServicioUbicacion;
import asistente.dominio.modelo.CanalDigital;
import asistente.dominio.modelo.Dependencia;
import asistente.dominio.modelo.Paso;
import asistente.dominio.modelo.PuntoAtencion;
import asistente.dominio.modelo.Tramite;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Ubicación de puntos de trámite y canales digitales (RF-09). La página dibuja con Leaflet.js el
 * mapa real del campus (OpenStreetMap); /ubicacion/puntos entrega en JSON los puntos y la secuencia de visita del
 * trámite, y /ubicacion/canales los portales, correos y plataformas de una dependencia.
 */
@WebServlet(name = "UbicacionServlet", urlPatterns = {"/ubicacion", "/ubicacion/puntos", "/ubicacion/canales"})
public class UbicacionServlet extends ServletBase {

    @Autowired
    private ServicioUbicacion servicio;
    @Autowired
    private ServicioOrientacion orientacion;
    @Autowired
    private ServicioEstadistica estadistica;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Integer idTramite = entero(req, "tramite");
        Tramite t = idTramite == null ? null : orientacion.obtenerTramitePublicado(idTramite);
        switch (req.getServletPath()) {
            // JSON que Leaflet usa para dibujar las oficinas en el mapa.
            case "/ubicacion/puntos" -> json(resp, Json.de(puntos(req, t)));
            // JSON con los canales digitales de una dependencia.
            case "/ubicacion/canales" -> {
                Integer dep = entero(req, "dependencia");
                List<Map<String, Object>> l = new ArrayList<>();
                for (CanalDigital c : servicio.canales(dep)) {
                    l.add(canal(c));
                }
                json(resp, Json.de(l));
            }
            // Página del mapa: se registra la consulta y se cargan los filtros.
            default -> {
                Integer dep = entero(req, "dependencia");
                estadistica.registrar("UBICACION", t == null ? null : t.getId(), dep);
                req.setAttribute("dependencias", servicio.dependencias());
                req.setAttribute("tramite", t);
                req.setAttribute("dependenciaSel", dep);
                req.setAttribute("tramites", orientacion.buscarTramites(null, null));
                vista(req, resp, "ubicacion");
            }
        }
    }

    private Map<String, Object> puntos(HttpServletRequest req, Tramite t) {
        Map<String, Object> r = new LinkedHashMap<>();
        Map<String, Object> mapa = new LinkedHashMap<>();
        // Centro y zoom inicial del mapa del campus.
        mapa.put("lat", ServicioUbicacion.Mapa.CENTRO_LAT);
        mapa.put("lon", ServicioUbicacion.Mapa.CENTRO_LON);
        mapa.put("zoom", ServicioUbicacion.Mapa.ZOOM);
        mapa.put("campus", req.getContextPath() + "/recursos/datos/campus-unjbg.geojson");
        r.put("mapa", mapa);
        List<Map<String, Object>> puntos = new ArrayList<>();
        // Cada punto de atención se convierte en un marcador con sus datos.
        for (Dependencia d : servicio.dependencias()) {
            for (PuntoAtencion p : d.getPuntos()) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("id", p.getId());
                m.put("nombre", p.getNombre());
                m.put("idDependencia", d.getId());
                m.put("dependencia", d.getNombre());
                m.put("sede", p.getSede());
                m.put("referencia", p.getReferencia());
                m.put("direccion", p.getDireccion());
                m.put("horario", p.getHorario());
                m.put("telefono", p.getTelefono());
                m.put("correo", p.getCorreo());
                m.put("lat", p.getLatitud());
                m.put("lon", p.getLongitud());
                m.put("verificado", p.getFechaUltimaVerificacion() == null ? null : p.getFechaUltimaVerificacion().toString());
                m.put("revisar", p.isRevisionPendiente());
                puntos.add(m);
            }
        }
        r.put("puntos", puntos);
        List<Map<String, Object>> secuencia = new ArrayList<>();
        // Secuencia de visita: oficinas en el orden de los pasos, sin repetir la misma seguida.
        if (t != null) {
            r.put("tramite", t.getNombre());
            int orden = 0;
            Integer anterior = null;
            for (Paso p : t.getPasos()) {
                if (p.getPunto() == null || p.getPunto().getId() == (anterior == null ? -1 : anterior)) {
                    continue;
                }
                anterior = p.getPunto().getId();
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("orden", ++orden);
                m.put("idPunto", p.getPunto().getId());
                m.put("paso", p.getOrden());
                m.put("descripcion", p.getDescripcion());
                secuencia.add(m);
            }
            // Si los pasos no tienen oficina, se usa la oficina principal del trámite.
            if (secuencia.isEmpty() && t.getPunto() != null) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("orden", 1);
                m.put("idPunto", t.getPunto().getId());
                m.put("paso", null);
                m.put("descripcion", "Presente su expediente en " + t.getPunto().getNombre());
                secuencia.add(m);
            }
        }
        r.put("secuencia", secuencia);
        return r;
    }

    private static Map<String, Object> canal(CanalDigital c) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", c.getId());
        m.put("dependencia", c.getDependencia());
        m.put("tipo", c.getTipoTexto());
        m.put("nombre", c.getNombre());
        m.put("valor", c.getValor());
        m.put("enlace", c.isEnlace());
        m.put("descripcion", c.getDescripcion());
        m.put("verificado", c.getFechaUltimaVerificacion() == null ? null : c.getFechaUltimaVerificacion().toString());
        return m;
    }
}

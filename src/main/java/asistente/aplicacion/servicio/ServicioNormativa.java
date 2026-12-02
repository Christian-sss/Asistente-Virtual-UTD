package asistente.aplicacion.servicio;

import asistente.aplicacion.puerto.salida.NormativaRepositorio;
import asistente.dominio.modelo.Normativa;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Consulta de normativa y sustento normativo de los requisitos (RF-08): por palabra clave,
 * trámite y tipo de documento normativo.
 */
@Service
public class ServicioNormativa extends ServicioBase {

    private final NormativaRepositorio dao;

    /** Spring crea este servicio y le entrega sus dependencias (inyección por constructor). */
    public ServicioNormativa(NormativaRepositorio dao) {
        this.dao = dao;
    }

    public List<Normativa> buscar(String texto, Integer idTramite) {
        return buscar(texto, idTramite, null);
    }

    public List<Normativa> buscar(String texto, Integer idTramite, String tipo) {
        // Cualquiera de los tres filtros puede ir vacío.
        return consultar(cn -> dao.buscar(cn, texto, idTramite, tipo));
    }

    public List<String> tipos() {
        // Tipos de documento normativo para el filtro (ley, reglamento, resolución...).
        return consultar(dao::listarTipos);
    }

    public Normativa detalle(int id) {
        // Norma con sus artículos y los requisitos que sustenta.
        return consultar(cn -> dao.buscarPorId(cn, id));
    }
}

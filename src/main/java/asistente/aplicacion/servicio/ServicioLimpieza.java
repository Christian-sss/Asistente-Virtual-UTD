package asistente.aplicacion.servicio;

import asistente.aplicacion.puerto.salida.AlmacenamientoTemporalPuerto;
import asistente.aplicacion.puerto.salida.RevisionDocumentoRepositorio;
import asistente.dominio.modelo.RevisionDocumento;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Eliminación automática de los documentos y revisiones vencidos (RF-17).
 */
@Service
public class ServicioLimpieza extends ServicioBase {

    private final RevisionDocumentoRepositorio revisionDAO;
    private final AlmacenamientoTemporalPuerto almacenamiento;

    /** Spring crea este servicio y le entrega sus dependencias (inyección por constructor). */
    public ServicioLimpieza(RevisionDocumentoRepositorio revisionDAO,
                            AlmacenamientoTemporalPuerto almacenamiento) {
        this.revisionDAO = revisionDAO;
        this.almacenamiento = almacenamiento;
    }

    /** Elimina archivos y revisiones con fecha de expiración vencida; devuelve la cantidad eliminada. */
    public int eliminarVencidos(String origen) {
        return enTransaccion(cn -> {
            List<RevisionDocumento> vencidas = revisionDAO.buscarVencidas(cn, LocalDateTime.now());
            for (RevisionDocumento r : vencidas) {
                almacenamiento.eliminar(r.getNombreArchivoUuid());
                revisionDAO.eliminar(cn, r.getId());
            }
            revisionDAO.registrarLimpieza(cn, vencidas.size(), origen);
            return vencidas.size();
        });
    }

    public int documentosTemporales() {
        return consultar(revisionDAO::contarActivas);
    }

    public String ultimaEjecucion() {
        return consultar(revisionDAO::ultimaLimpieza);
    }
}

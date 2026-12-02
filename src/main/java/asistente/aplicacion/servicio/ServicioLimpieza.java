package asistente.aplicacion.servicio;

import asistente.aplicacion.puerto.salida.AlmacenamientoTemporalPuerto;
import asistente.aplicacion.puerto.salida.RevisionDocumentoRepositorio;
import asistente.dominio.modelo.RevisionDocumento;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Eliminación automática de los documentos y revisiones vencidos (RF-06, RN-05).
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
            // Busca las revisiones con más de 24 horas desde su carga.
            List<RevisionDocumento> vencidas = revisionDAO.buscarVencidas(cn, LocalDateTime.now());
            for (RevisionDocumento r : vencidas) {
                // Borra el archivo del disco y luego su registro en la base de datos.
                almacenamiento.eliminar(r.getNombreArchivoUuid());
                revisionDAO.eliminar(cn, r.getId());
            }
            // Anota cuándo se limpió y si fue automático o manual.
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

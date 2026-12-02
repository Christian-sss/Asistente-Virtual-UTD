package asistente.infraestructura.salida.documentos;

import asistente.aplicacion.puerto.salida.AlmacenamientoTemporalPuerto;
import asistente.infraestructura.configuracion.Configuracion;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

/**
 * Guarda los documentos fuera del directorio público, con nombre UUID, hasta su eliminación.
 */
@Component
public class AlmacenamientoTemporal implements AlmacenamientoTemporalPuerto {

    public String guardar(byte[] contenido) {
        try {
            Path dir = Configuracion.directorioTemporal();
            Files.createDirectories(dir);
            // Nombre aleatorio: no se usa el nombre original del archivo.
            String uuid = UUID.randomUUID().toString();
            Files.write(dir.resolve(uuid), contenido);
            return uuid;
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo guardar el archivo temporal.", e);
        }
    }

    /** Elimina el archivo; devuelve true si existía. */
    public boolean eliminar(String uuid) {
        try {
            return Files.deleteIfExists(Configuracion.directorioTemporal().resolve(uuid));
        } catch (IOException e) {
            return false;
        }
    }
}

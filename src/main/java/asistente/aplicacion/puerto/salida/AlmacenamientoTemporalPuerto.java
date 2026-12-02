package asistente.aplicacion.puerto.salida;

/**
 * Puerto de salida hacia el almacenamiento de archivos: guarda los documentos cargados fuera
 * de la carpeta pública hasta su eliminación (RF-06, RN-05).
 * <p>
 * Lo implementa el adaptador {@code AlmacenamientoTemporal}.
 */
public interface AlmacenamientoTemporalPuerto {

    /** Guarda el contenido y devuelve el nombre UUID con el que quedó almacenado. */
    String guardar(byte[] contenido);

    /** Elimina el archivo; devuelve true si existía. */
    boolean eliminar(String uuid);
}

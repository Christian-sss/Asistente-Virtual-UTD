package asistente.aplicacion.puerto.salida;

/**
 * Puerto de salida hacia la extracción de texto de los documentos (PDF, imágenes y OCR opcional).
 * <p>
 * Lo implementa el adaptador {@code ExtractorTexto}.
 */
public interface ExtractorTextoPuerto {

    /** Texto extraído y si se obtuvo mediante OCR. */
    record Extraccion(String texto, boolean ocr) {
    }

    String extraer(byte[] contenido, String tipoMime);

    Extraccion extraerConDetalle(byte[] contenido, String tipoMime);
}

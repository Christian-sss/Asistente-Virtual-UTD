package asistente.aplicacion.puerto.salida;

import asistente.dominio.modelo.ResultadoCriterio;

import java.util.List;

/**
 * Puerto de salida hacia la validación técnica del archivo cargado: formato, tamaño, páginas y antivirus.
 * <p>
 * Lo implementa el adaptador {@code ValidadorArchivo}.
 */
public interface ValidadorArchivoPuerto {

    /** Resultado de la validación: tipo MIME, páginas y criterios básicos aprobados. */
    record Validacion(String tipoMime, Integer paginas, List<ResultadoCriterio> criterios) {
    }

    Validacion validar(String nombre, byte[] contenido);

    /** Criterio de tipo BASICO del reporte de conformidad (lo usan el validador y el servicio de revisión). */
    static ResultadoCriterio basico(String criterio, String resultado, String detalle) {
        ResultadoCriterio r = new ResultadoCriterio();
        r.setCriterio(criterio);
        r.setTipo("BASICO");
        r.setResultado(resultado);
        r.setDetalle(detalle);
        return r;
    }
}

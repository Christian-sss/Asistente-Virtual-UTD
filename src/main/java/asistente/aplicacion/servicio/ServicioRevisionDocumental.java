package asistente.aplicacion.servicio;

import asistente.aplicacion.puerto.salida.AlmacenamientoTemporalPuerto;
import asistente.aplicacion.puerto.salida.EstadisticaRepositorio;
import asistente.aplicacion.puerto.salida.ExtractorTextoPuerto;
import asistente.aplicacion.puerto.salida.ReglaRevisionRepositorio;
import asistente.aplicacion.puerto.salida.RevisionDocumentoRepositorio;
import asistente.aplicacion.puerto.salida.TramiteRepositorio;
import asistente.aplicacion.puerto.salida.ValidadorArchivoPuerto;
import asistente.dominio.excepcion.ReglaNegocioException;
import asistente.dominio.modelo.ResultadoCriterio;
import asistente.dominio.modelo.RevisionDocumento;
import asistente.dominio.modelo.Tramite;
import asistente.infraestructura.configuracion.Configuracion;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Revisión preliminar de documentos: carga (RF-06), revisión formal y reporte de conformidad (RF-07).
 */
@Service
public class ServicioRevisionDocumental extends ServicioBase {

    private final ValidadorArchivoPuerto validador;
    private final AlmacenamientoTemporalPuerto almacenamiento;
    private final ExtractorTextoPuerto extractor;
    private final EvaluadorReglas evaluador = new EvaluadorReglas();
    private final ReglaRevisionRepositorio reglaDAO;
    private final RevisionDocumentoRepositorio revisionDAO;
    private final TramiteRepositorio tramiteDAO;
    private final EstadisticaRepositorio estadisticaDAO;

    /** Spring crea este servicio y le entrega sus dependencias (inyección por constructor). */
    public ServicioRevisionDocumental(ValidadorArchivoPuerto validador,
                                      AlmacenamientoTemporalPuerto almacenamiento,
                                      ExtractorTextoPuerto extractor,
                                      ReglaRevisionRepositorio reglaDAO,
                                      RevisionDocumentoRepositorio revisionDAO,
                                      TramiteRepositorio tramiteDAO,
                                      EstadisticaRepositorio estadisticaDAO) {
        this.validador = validador;
        this.almacenamiento = almacenamiento;
        this.extractor = extractor;
        this.reglaDAO = reglaDAO;
        this.revisionDAO = revisionDAO;
        this.tramiteDAO = tramiteDAO;
        this.estadisticaDAO = estadisticaDAO;
    }

    /** Valida, guarda, revisa y registra el documento; devuelve el id de la revisión. */
    public int revisar(int idTramite, Integer idRequisito, String nombreOriginal, byte[] contenido, String tokenSesion) {
        Tramite t = consultar(cn -> tramiteDAO.buscarPorId(cn, idTramite));
        // RF-06: solo se revisan documentos de trámites publicados.
        if (t == null || !t.isPublicado()) {
            throw new ReglaNegocioException("Seleccione un trámite publicado.");
        }
        if (idRequisito != null && t.getRequisitos().stream().noneMatch(r -> r.getId() == idRequisito)) {
            throw new ReglaNegocioException("El requisito seleccionado no pertenece a este trámite.");
        }
        // Revisa tipo real, tamaño, páginas y antivirus; si falla, lanza el error.
        ValidadorArchivoPuerto.Validacion v = validador.validar(nombreOriginal, contenido);
        // Guarda el archivo fuera de la carpeta pública con un nombre aleatorio (UUID).
        String uuid = almacenamiento.guardar(contenido);
        try {
            // RF-07: saca el texto del PDF o de la imagen (con OCR si está activo).
            ExtractorTextoPuerto.Extraccion ex = extractor.extraerConDetalle(contenido, v.tipoMime());
            String texto = ex.texto();
            List<ResultadoCriterio> resultados = new ArrayList<>(v.criterios());
            // Criterio "Texto legible": si no hay texto, las reglas quedan como no verificables.
            boolean legible = texto.strip().length() >= EvaluadorReglas.TEXTO_MINIMO;
            resultados.add(ValidadorArchivoPuerto.basico("Texto legible", legible ? "CUMPLE" : "NO_VERIFICABLE",
                    legible ? (ex.ocr() ? "Se reconoció el texto con OCR; verifique los datos marcados." : "Se extrajo el texto del documento.")
                            : Configuracion.ocrHabilitado()
                                ? "No se pudo reconocer texto legible (imagen borrosa o escaneo de baja calidad)."
                                : "No hay texto extraíble (imagen o escaneado) y el OCR no está habilitado en el servidor."));
            // Aplica las reglas de revisión activas del trámite (DNI, correo, pago, etc.).
            resultados.addAll(evaluador.evaluar(consultar(cn -> reglaDAO.listarPorTramite(cn, idTramite, true)), texto));

            RevisionDocumento r = new RevisionDocumento();
            r.setIdTramite(idTramite);
            r.setIdRequisito(idRequisito);
            r.setTokenSesion(tokenSesion);
            r.setNombreOriginal(nombreOriginal.length() > 200 ? nombreOriginal.substring(0, 200) : nombreOriginal);
            r.setNombreArchivoUuid(uuid);
            r.setTipoMime(v.tipoMime());
            r.setTamanoBytes(contenido.length);
            r.setNumeroPaginas(v.paginas());
            r.setFechaCarga(LocalDateTime.now());
            // El documento vence a las 24 horas (RN-05) y luego se elimina.
            r.setFechaExpiracion(r.getFechaCarga().plusHours(Configuracion.horasRetencion()));
            // Estado general del reporte según el peor resultado.
            r.setEstado(EvaluadorReglas.estadoGeneral(resultados));
            return enTransaccion(cn -> {
                int id = revisionDAO.registrar(cn, r);
                revisionDAO.guardarResultados(cn, id, resultados);
                // Copia anónima para las estadísticas de observaciones frecuentes (RF-16, RN-14)
                estadisticaDAO.registrarObservaciones(cn, id, idTramite, resultados);
                estadisticaDAO.registrarConsulta(cn, "REVISION", idTramite, null);
                return id;
            });
        } catch (RuntimeException e) {
            // Si algo falla, borra el archivo para no dejar copias.
            almacenamiento.eliminar(uuid);
            throw e;
        }
    }

    /** Reporte de conformidad; solo para la sesión que cargó el documento. */
    public RevisionDocumento reporte(int idRevision, String tokenSesion) {
        return consultar(cn -> revisionDAO.buscar(cn, idRevision, tokenSesion));
    }

    /** Registra la confirmación asistida de firma, fotografías y anexos. */
    public void confirmar(int idRevision, String tokenSesion, Set<Integer> confirmados) {
        enTransaccion(cn -> {
            RevisionDocumento r = revisionDAO.buscar(cn, idRevision, tokenSesion);
            if (r == null) {
                throw new ReglaNegocioException("La revisión no existe o ya expiró.");
            }
            // Solo cambian los criterios de confirmación asistida (firma, fotos, anexos).
            for (ResultadoCriterio c : r.getResultados()) {
                if (!"CONFIRMACION_ASISTIDA".equals(c.getTipo())) {
                    continue;
                }
                if (confirmados.contains(c.getId())) {
                    c.setResultado("CUMPLE");
                    c.setDetalle("Confirmado por el usuario.");
                } else {
                    c.setResultado("OBSERVADO");
                    c.setDetalle("No confirmado: " + mensajeRegla(cn, c));
                }
                revisionDAO.actualizarResultado(cn, c.getId(), idRevision, c.getResultado(), c.getDetalle());
                estadisticaDAO.actualizarObservacion(cn, idRevision, c.getCriterio(), c.getResultado());
            }
            // Recalcula el estado general con lo que confirmó el usuario.
            revisionDAO.actualizarEstado(cn, idRevision, EvaluadorReglas.estadoGeneral(r.getResultados()));
            return null;
        });
    }

    private String mensajeRegla(java.sql.Connection cn, ResultadoCriterio c) throws java.sql.SQLException {
        String m = c.getIdRegla() == null ? null : reglaDAO.mensajeCorreccion(cn, c.getIdRegla());
        return m != null ? m : "verifique este elemento antes de presentar su expediente.";
    }
}

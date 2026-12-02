package asistente.dominio.modelo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Expediente presentado en la mesa de partes de la UTD y sus movimientos (seguimiento, RF-17).
 * El número lo asigna la UTD; el sistema no lo genera (RN-16).
 */
public class Expediente {

    /** Recorrido normal de un expediente; «Observado» es una pausa dentro de «En trámite». */
    private static final List<String> RECORRIDO = List.of("RECIBIDO", "DERIVADO", "EN_TRAMITE", "ATENDIDO", "ARCHIVADO");

    private String numero;
    private Integer idTramite;
    private String tramite;
    private String plazoReferencial;
    private LocalDateTime fechaRecepcion;
    private List<MovimientoExpediente> movimientos = new ArrayList<>();

    /** Nombre de un estado para mostrar. */
    public static String textoEstado(String estado) {
        if (estado == null) {
            return "";
        }
        return switch (estado) {
            case "RECIBIDO" -> "Recibido";
            case "DERIVADO" -> "Derivado";
            case "EN_TRAMITE" -> "En trámite";
            case "OBSERVADO" -> "Observado";
            case "ATENDIDO" -> "Atendido";
            case "ARCHIVADO" -> "Archivado";
            default -> estado;
        };
    }

    /** Último movimiento registrado, o null si aún no hay ninguno. */
    public MovimientoExpediente getUltimoMovimiento() {
        return movimientos.isEmpty() ? null : movimientos.get(movimientos.size() - 1);
    }

    public String getEstadoActual() {
        MovimientoExpediente m = getUltimoMovimiento();
        return m == null ? "RECIBIDO" : m.getEstado();
    }

    public String getEstadoActualTexto() {
        return textoEstado(getEstadoActual());
    }

    public boolean isObservado() {
        return "OBSERVADO".equals(getEstadoActual());
    }

    /** Estados del recorrido normal que el expediente aún no alcanza (se muestran como pendientes). */
    public List<String> getEstadosPendientes() {
        String actual = isObservado() ? "EN_TRAMITE" : getEstadoActual();
        int posicion = RECORRIDO.indexOf(actual);
        List<String> pendientes = new ArrayList<>();
        for (String e : RECORRIDO.subList(posicion + 1, RECORRIDO.size())) {
            pendientes.add(textoEstado(e));
        }
        return pendientes;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public Integer getIdTramite() {
        return idTramite;
    }

    public void setIdTramite(Integer idTramite) {
        this.idTramite = idTramite;
    }

    public String getTramite() {
        return tramite;
    }

    public void setTramite(String tramite) {
        this.tramite = tramite;
    }

    public String getPlazoReferencial() {
        return plazoReferencial;
    }

    public void setPlazoReferencial(String plazoReferencial) {
        this.plazoReferencial = plazoReferencial;
    }

    public LocalDateTime getFechaRecepcion() {
        return fechaRecepcion;
    }

    public void setFechaRecepcion(LocalDateTime fechaRecepcion) {
        this.fechaRecepcion = fechaRecepcion;
    }

    public List<MovimientoExpediente> getMovimientos() {
        return movimientos;
    }

    public void setMovimientos(List<MovimientoExpediente> movimientos) {
        this.movimientos = movimientos;
    }
}

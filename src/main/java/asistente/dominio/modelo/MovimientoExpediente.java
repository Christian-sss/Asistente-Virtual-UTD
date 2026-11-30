package asistente.dominio.modelo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Cambio de estado de un expediente registrado por el personal de la UTD (seguimiento, RF-10).
 */
public class MovimientoExpediente {

    private String estado;
    private Integer idDependencia;
    private String dependencia;
    private String detalle;
    private LocalDateTime fecha;

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    /** Nombre del estado para mostrar, por ejemplo «En trámite». */
    public String getEstadoTexto() {
        return Expediente.textoEstado(estado);
    }

    public Integer getIdDependencia() {
        return idDependencia;
    }

    public void setIdDependencia(Integer idDependencia) {
        this.idDependencia = idDependencia;
    }

    public String getDependencia() {
        return dependencia;
    }

    public void setDependencia(String dependencia) {
        this.dependencia = dependencia;
    }

    public String getDetalle() {
        return detalle;
    }

    public void setDetalle(String detalle) {
        this.detalle = detalle;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public String getFechaTexto() {
        return fecha == null ? "" : fecha.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }
}

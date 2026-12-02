package asistente.aplicacion.servicio;

import asistente.aplicacion.puerto.salida.ExpedienteRepositorio;
import asistente.dominio.excepcion.ReglaNegocioException;
import asistente.dominio.modelo.Expediente;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Seguimiento del expediente (RF-17): el solicitante consulta con su número de expediente y su DNI
 * los movimientos que registró el personal de la UTD. El sistema no asigna números de expediente
 * (RN-16) y el DNI se compara por su huella SHA-256, sin guardarse en texto.
 */
@Service
public class ServicioSeguimiento extends ServicioBase {

    private final ExpedienteRepositorio dao;

    /** Spring crea este servicio y le entrega sus dependencias (inyección por constructor). */
    public ServicioSeguimiento(ExpedienteRepositorio dao) {
        this.dao = dao;
    }

    /**
     * Devuelve el expediente si el número y el DNI coinciden; si no, null (sin indicar cuál de los
     * dos datos falló, para no revelar qué expedientes existen).
     */
    public Expediente consultar(String numero, String dni) {
        String n = numero == null ? "" : numero.trim();
        String d = dni == null ? "" : dni.trim();
        // El número de expediente tiene 7 dígitos, como aparece en el cargo.
        if (!n.matches("\\d{7}")) {
            throw new ReglaNegocioException("El número de expediente debe tener exactamente siete dígitos, sin letras ni guiones. Revise su cargo.");
        }
        if (!d.matches("\\d{8}")) {
            throw new ReglaNegocioException("Ingrese el DNI del solicitante: ocho dígitos.");
        }
        // El DNI no se guarda en texto: se compara su huella SHA-256.
        String huella = huellaDni(d);
        return consultar(cn -> dao.buscar(cn, n, huella));
    }

    /** Huella SHA-256 (hexadecimal) del DNI, igual a la que se guarda en la base de datos. */
    static String huellaDni(String dni) {
        try {
            byte[] h = MessageDigest.getInstance("SHA-256").digest(dni.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(h);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no está disponible.", e);
        }
    }
}

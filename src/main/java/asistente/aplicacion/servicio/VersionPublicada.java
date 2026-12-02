package asistente.aplicacion.servicio;

import asistente.dominio.modelo.Tramite;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.ObjectStreamClass;

/**
 * Copia de la versión publicada de un trámite (RN-11): mientras un cambio espera la validación del
 * personal de la UTD, el público sigue viendo esta versión. Solo admite clases del modelo y de Java.
 */
final class VersionPublicada {

    private static final ObjectInputFilter FILTRO = ObjectInputFilter.Config.createFilter(
            "asistente.dominio.modelo.*;java.util.*;java.lang.*;java.math.*;java.time.*;maxdepth=20;!*");

    private VersionPublicada() {
    }

    static byte[] serializar(Tramite t) {
        try (ByteArrayOutputStream b = new ByteArrayOutputStream(); ObjectOutputStream out = new ObjectOutputStream(b)) {
            // Convierte el trámite completo en bytes para guardarlo en la base de datos.
            out.writeObject(t);
            out.flush();
            return b.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo guardar la versión publicada del trámite.", e);
        }
    }

    /** Devuelve la versión guardada, o null si no existe o ya no es compatible con el modelo actual. */
    static Tramite leer(byte[] datos) {
        if (datos == null) {
            return null;
        }
        try (ObjectInputStream in = new LectorCompatible(new ByteArrayInputStream(datos))) {
            // El filtro solo deja leer clases del proyecto y de Java, por seguridad.
            in.setObjectInputFilter(FILTRO);
            return (Tramite) in.readObject();
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            return null;
        }
    }

    /**
     * Lee también las versiones guardadas antes de reorganizar el modelo en el paquete
     * asistente.dominio.modelo (antes asistente.modelo).
     */
    private static final class LectorCompatible extends ObjectInputStream {

        private static final String PAQUETE_ANTERIOR = "asistente.modelo.";
        private static final String PAQUETE_ACTUAL = "asistente.dominio.modelo.";

        LectorCompatible(InputStream in) throws IOException {
            super(in);
        }

        @Override
        protected Class<?> resolveClass(ObjectStreamClass desc) throws IOException, ClassNotFoundException {
            String nombre = desc.getName();
            if (nombre.startsWith(PAQUETE_ANTERIOR)) {
                return Class.forName(PAQUETE_ACTUAL + nombre.substring(PAQUETE_ANTERIOR.length()), false,
                        VersionPublicada.class.getClassLoader());
            }
            return super.resolveClass(desc);
        }
    }
}

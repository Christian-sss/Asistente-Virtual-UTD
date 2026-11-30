package asistente.dominio.modelo;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExpedienteTest {

    private static Expediente conEstados(String... estados) {
        Expediente e = new Expediente();
        for (String s : estados) {
            MovimientoExpediente m = new MovimientoExpediente();
            m.setEstado(s);
            e.getMovimientos().add(m);
        }
        return e;
    }

    @Test
    void enTramiteTienePendientesAtendidoYArchivado() {
        Expediente e = conEstados("RECIBIDO", "DERIVADO", "EN_TRAMITE");
        assertEquals("En trámite", e.getEstadoActualTexto());
        assertEquals(List.of("Atendido", "Archivado"), e.getEstadosPendientes());
        assertFalse(e.isObservado());
    }

    @Test
    void observadoSeTrataComoPausaDentroDeEnTramite() {
        Expediente e = conEstados("RECIBIDO", "DERIVADO", "OBSERVADO");
        assertTrue(e.isObservado());
        assertEquals(List.of("Atendido", "Archivado"), e.getEstadosPendientes());
    }

    @Test
    void archivadoNoTienePendientes() {
        Expediente e = conEstados("RECIBIDO", "DERIVADO", "EN_TRAMITE", "ATENDIDO", "ARCHIVADO");
        assertTrue(e.getEstadosPendientes().isEmpty());
    }

    @Test
    void sinMovimientosSeConsideraRecibido() {
        Expediente e = new Expediente();
        assertEquals("RECIBIDO", e.getEstadoActual());
        assertEquals(4, e.getEstadosPendientes().size());
    }
}

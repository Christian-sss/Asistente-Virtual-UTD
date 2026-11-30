package asistente.aplicacion.servicio;

import asistente.dominio.excepcion.ReglaNegocioException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ServicioSeguimientoTest {

    /** Puerto falso: estas pruebas no llegan a la base de datos. */
    private final ServicioSeguimiento servicio = new ServicioSeguimiento((cn, numero, huella) -> null);

    @Test
    void rechazaNumeroQueNoTieneSieteDigitos() {
        assertThrows(ReglaNegocioException.class, () -> servicio.consultar("123456", "70451236"));
        assertThrows(ReglaNegocioException.class, () -> servicio.consultar("2026-417", "70451236"));
    }

    @Test
    void rechazaDniQueNoTieneOchoDigitos() {
        assertThrows(ReglaNegocioException.class, () -> servicio.consultar("0123456", "7045123"));
        assertThrows(ReglaNegocioException.class, () -> servicio.consultar("0123456", null));
    }

    @Test
    void laHuellaDelDniCoincideConLaDeLaBaseDeDatos() {
        // Mismo valor que encode(sha256(convert_to('70451236', 'UTF8')), 'hex') en PostgreSQL
        assertEquals("6c60cb56fd9d77b7da0457f33a736ccfba7a0ca7845e996359bcbd3d6f323576",
                ServicioSeguimiento.huellaDni("70451236"));
    }
}

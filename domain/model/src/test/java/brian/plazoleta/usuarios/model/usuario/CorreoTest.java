package brian.plazoleta.usuarios.model.usuario;

import brian.plazoleta.usuarios.model.exception.DatosInvalidosException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
class CorreoTest {

    @Test
    void creaUnCorreoValidoYLoNormaliza() {
        Correo correo = new Correo("  Ana.Gomez@Correo.com ");

        assertEquals("ana.gomez@correo.com", correo.valor());
    }

    @Test
    void dosCorreosConElMismoContenidoSonIguales() {
        assertEquals(new Correo("ana@correo.com"), new Correo("ANA@correo.com"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void rechazaCorreoVacio(String valor) {
        assertThrows(DatosInvalidosException.class, () -> new Correo(valor));
    }

    @ParameterizedTest
    @ValueSource(strings = {"ana", "ana@", "@correo.com", "ana@correo", "ana correo@correo.com", "ana@@correo.com"})
    void rechazaCorreoConEstructuraInvalida(String valor) {
        assertThrows(DatosInvalidosException.class, () -> new Correo(valor));
    }

    @Test
    void aceptaUnCorreoEnElLargoMaximo() {
        String valor = "a".repeat(139) + "@correo.com";

        assertEquals(150, new Correo(valor).valor().length());
    }

    @Test
    void rechazaUnCorreoMuyLargo() {
        String valor = "a".repeat(140) + "@correo.com";

        DatosInvalidosException error = assertThrows(DatosInvalidosException.class, () -> new Correo(valor));

        assertEquals("El correo debe tener máximo 150 caracteres", error.getMessage());
    }
}

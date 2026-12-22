package brian.plazoleta.usuarios.model.usuario;

import brian.plazoleta.usuarios.model.exception.DatosInvalidosException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CelularTest {

    @ParameterizedTest
    @ValueSource(strings = {"+573005698325", "3005698325", "1234567890123"})
    void creaUnCelularValido(String valor) {
        assertEquals(valor, new Celular(valor).valor());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void rechazaCelularVacio(String valor) {
        assertThrows(DatosInvalidosException.class, () -> new Celular(valor));
    }

    @ParameterizedTest
    @ValueSource(strings = {"+5730056983251", "12345678901234", "300abc8325", "57+3005698325", "300 569 8325", "+"})
    void rechazaCelularConFormatoInvalido(String valor) {
        assertThrows(DatosInvalidosException.class, () -> new Celular(valor));
    }
}
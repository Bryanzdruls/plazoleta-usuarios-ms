package brian.plazoleta.usuarios.model.usuario;

import brian.plazoleta.usuarios.model.exception.DatosInvalidosException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DocumentoIdentidadTest {

    @Test
    void creaUnDocumentoValido() {
        assertEquals("1000000001", new DocumentoIdentidad(" 1000000001 ").valor());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void rechazaDocumentoVacio(String valor) {
        assertThrows(DatosInvalidosException.class, () -> new DocumentoIdentidad(valor));
    }

    @ParameterizedTest
    @ValueSource(strings = {"10A0000001", "1000-000-001", "1.000.000", "123456789012345678901"})
    void rechazaDocumentoNoNumericoODemasiadoLargo(String valor) {
        assertThrows(DatosInvalidosException.class, () -> new DocumentoIdentidad(valor));
    }
}
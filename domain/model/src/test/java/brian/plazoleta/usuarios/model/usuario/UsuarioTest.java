package brian.plazoleta.usuarios.model.usuario;

import brian.plazoleta.usuarios.model.exception.DatosInvalidosException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UsuarioTest {

    @Test
    void creaUnUsuarioCompleto() {
        Usuario usuario = completo().build();

        assertEquals("Ana", usuario.getNombre());
        assertEquals("Gómez", usuario.getApellido());
        assertEquals(new DocumentoIdentidad("1020304050"), usuario.getDocumentoIdentidad());
        assertEquals(new Celular("+573005698325"), usuario.getCelular());
        assertEquals(new Correo("ana.gomez@correo.com"), usuario.getCorreo());
        assertEquals("Clave123*", usuario.getClave());
    }

    @Test
    void permiteQueIdFechaDeNacimientoYRolNoEstenDefinidos() {
        Usuario usuario = completo().fechaNacimiento(null).build();

        assertNull(usuario.getId());
        assertNull(usuario.getFechaNacimiento());
        assertNull(usuario.getRol());
    }

    @Test
    void quitaLosEspaciosSobrantesDeNombreYApellido() {
        Usuario usuario = completo().nombre("  Ana ").apellido(" Gómez  ").build();

        assertEquals("Ana", usuario.getNombre());
        assertEquals("Gómez", usuario.getApellido());
    }

    @Test
    void laCopiaConservaLosDatosYAplicaElCambio() {
        Usuario copia = completo().build().toBuilder().id(5L).rol(Rol.PROPIETARIO).build();

        assertEquals(5L, copia.getId());
        assertEquals(Rol.PROPIETARIO, copia.getRol());
        assertEquals("Ana", copia.getNombre());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void rechazaNombreVacio(String nombre) {
        verificarRechazo(completo().nombre(nombre), "El nombre es obligatorio");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void rechazaApellidoVacio(String apellido) {
        verificarRechazo(completo().apellido(apellido), "El apellido es obligatorio");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void rechazaClaveVacia(String clave) {
        verificarRechazo(completo().clave(clave), "La clave es obligatoria");
    }

    @Test
    void rechazaDocumentoNulo() {
        verificarRechazo(completo().documentoIdentidad(null), "El documento de identidad es obligatorio");
    }

    @Test
    void rechazaCelularNulo() {
        verificarRechazo(completo().celular(null), "El celular es obligatorio");
    }

    @Test
    void rechazaCorreoNulo() {
        verificarRechazo(completo().correo(null), "El correo es obligatorio");
    }

    private void verificarRechazo(Usuario.UsuarioBuilder incompleto, String mensajeEsperado) {
        DatosInvalidosException error = assertThrows(DatosInvalidosException.class, incompleto::build);

        assertEquals(mensajeEsperado, error.getMessage());
    }

    private Usuario.UsuarioBuilder completo() {
        return Usuario.builder()
                .nombre("Ana")
                .apellido("Gómez")
                .documentoIdentidad(new DocumentoIdentidad("1020304050"))
                .celular(new Celular("+573005698325"))
                .fechaNacimiento(LocalDate.of(1990, 5, 20))
                .correo(new Correo("ana.gomez@correo.com"))
                .clave("Clave123*");
    }
}

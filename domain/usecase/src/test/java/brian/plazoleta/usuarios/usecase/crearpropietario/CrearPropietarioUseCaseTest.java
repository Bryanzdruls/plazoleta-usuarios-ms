package brian.plazoleta.usuarios.usecase.crearpropietario;

import brian.plazoleta.usuarios.model.exception.DatosInvalidosException;
import brian.plazoleta.usuarios.model.exception.UsuarioYaExisteException;
import brian.plazoleta.usuarios.model.usuario.Celular;
import brian.plazoleta.usuarios.model.usuario.Correo;
import brian.plazoleta.usuarios.model.usuario.DocumentoIdentidad;
import brian.plazoleta.usuarios.model.usuario.Rol;
import brian.plazoleta.usuarios.model.usuario.Usuario;
import brian.plazoleta.usuarios.model.usuario.gateways.CifradorClave;
import brian.plazoleta.usuarios.model.usuario.gateways.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDate;
import java.util.function.UnaryOperator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CrearPropietarioUseCaseTest {

    private static final String CLAVE_EN_CLARO = "Clave123*";
    private static final String CLAVE_CIFRADA = "$2a$10$claveCifradaDePrueba";

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private CifradorClave cifradorClave;

    private CrearPropietarioUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new CrearPropietarioUseCase(usuarioRepository, cifradorClave);
        lenient().when(usuarioRepository.existePorDocumento(any())).thenReturn(Mono.just(false));
        lenient().when(usuarioRepository.existePorCorreo(any())).thenReturn(Mono.just(false));
        lenient().when(cifradorClave.cifrar(CLAVE_EN_CLARO)).thenReturn(Mono.just(CLAVE_CIFRADA));
        lenient().when(usuarioRepository.guardar(any()))
                .thenAnswer(invocacion -> Mono.just(invocacion.<Usuario>getArgument(0).toBuilder().id(10L).build()));
    }

    @Test
    void creaElPropietarioConRolYClaveCifrada() {
        StepVerifier.create(useCase.crear(propietarioValido()))
                .assertNext(creado -> {
                    assertEquals(10L, creado.getId());
                    assertEquals(Rol.PROPIETARIO, creado.getRol());
                    assertEquals(CLAVE_CIFRADA, creado.getClave());
                })
                .verifyComplete();

        ArgumentCaptor<Usuario> guardado = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).guardar(guardado.capture());
        assertEquals(Rol.PROPIETARIO, guardado.getValue().getRol());
        assertEquals(CLAVE_CIFRADA, guardado.getValue().getClave());
        assertNull(guardado.getValue().getId());
    }

    @Test
    void ignoraElRolYElIdQueLleguenEnLaSolicitud() {
        Usuario solicitud = propietario(u -> u.toBuilder().id(99L).rol(Rol.ADMINISTRADOR).build());

        StepVerifier.create(useCase.crear(solicitud))
                .assertNext(creado -> assertEquals(Rol.PROPIETARIO, creado.getRol()))
                .verifyComplete();

        ArgumentCaptor<Usuario> guardado = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).guardar(guardado.capture());
        assertNull(guardado.getValue().getId());
        assertEquals(Rol.PROPIETARIO, guardado.getValue().getRol());
    }

    @Test
    void aceptaAQuienCumpleDieciochoHoy() {
        Usuario solicitud = propietario(u -> u.toBuilder().fechaNacimiento(LocalDate.now().minusYears(18)).build());

        StepVerifier.create(useCase.crear(solicitud))
                .expectNextCount(1)
                .verifyComplete();
    }

    @Test
    void rechazaAQuienLeFaltaUnDiaParaLosDieciocho() {
        Usuario solicitud = propietario(u -> u.toBuilder()
                .fechaNacimiento(LocalDate.now().minusYears(18).plusDays(1)).build());

        verificarDatosInvalidos(solicitud, "El propietario debe ser mayor de edad");
    }

    @Test
    void rechazaFechaDeNacimientoFutura() {
        Usuario solicitud = propietario(u -> u.toBuilder().fechaNacimiento(LocalDate.now().plusDays(1)).build());

        verificarDatosInvalidos(solicitud, "El propietario debe ser mayor de edad");
    }

    @Test
    void rechazaSolicitudNula() {
        verificarDatosInvalidos(null, "Los datos del propietario son obligatorios");
    }

    @Test
    void rechazaNombreVacio() {
        verificarDatosInvalidos(propietario(u -> u.toBuilder().nombre(" ").build()), "El nombre es obligatorio");
    }

    @Test
    void rechazaApellidoNulo() {
        verificarDatosInvalidos(propietario(u -> u.toBuilder().apellido(null).build()), "El apellido es obligatorio");
    }

    @Test
    void rechazaDocumentoNulo() {
        verificarDatosInvalidos(propietario(u -> u.toBuilder().documentoIdentidad(null).build()),
                "El documento de identidad es obligatorio");
    }

    @Test
    void rechazaCelularNulo() {
        verificarDatosInvalidos(propietario(u -> u.toBuilder().celular(null).build()), "El celular es obligatorio");
    }

    @Test
    void rechazaFechaDeNacimientoNula() {
        verificarDatosInvalidos(propietario(u -> u.toBuilder().fechaNacimiento(null).build()),
                "La fecha de nacimiento es obligatoria");
    }

    @Test
    void rechazaCorreoNulo() {
        verificarDatosInvalidos(propietario(u -> u.toBuilder().correo(null).build()), "El correo es obligatorio");
    }

    @Test
    void rechazaClaveVacia() {
        verificarDatosInvalidos(propietario(u -> u.toBuilder().clave("").build()), "La clave es obligatoria");
    }

    @Test
    void rechazaDocumentoQueYaExiste() {
        when(usuarioRepository.existePorDocumento(any())).thenReturn(Mono.just(true));

        StepVerifier.create(useCase.crear(propietarioValido()))
                .expectErrorSatisfies(error -> {
                    assertEquals(UsuarioYaExisteException.class, error.getClass());
                    assertEquals("Ya existe un usuario con ese documento de identidad", error.getMessage());
                })
                .verify();

        verify(usuarioRepository, never()).existePorCorreo(any());
        verify(usuarioRepository, never()).guardar(any());
        verifyNoInteractions(cifradorClave);
    }

    @Test
    void rechazaCorreoQueYaExiste() {
        when(usuarioRepository.existePorCorreo(any())).thenReturn(Mono.just(true));

        StepVerifier.create(useCase.crear(propietarioValido()))
                .expectErrorSatisfies(error -> {
                    assertEquals(UsuarioYaExisteException.class, error.getClass());
                    assertEquals("Ya existe un usuario con ese correo", error.getMessage());
                })
                .verify();

        verify(usuarioRepository, never()).guardar(any());
        verifyNoInteractions(cifradorClave);
    }

    private void verificarDatosInvalidos(Usuario solicitud, String mensajeEsperado) {
        StepVerifier.create(useCase.crear(solicitud))
                .expectErrorSatisfies(error -> {
                    assertEquals(DatosInvalidosException.class, error.getClass());
                    assertEquals(mensajeEsperado, error.getMessage());
                })
                .verify();

        verify(usuarioRepository, never()).guardar(any());
        verifyNoInteractions(cifradorClave);
    }

    private Usuario propietario(UnaryOperator<Usuario> cambio) {
        return cambio.apply(propietarioValido());
    }

    private Usuario propietarioValido() {
        return Usuario.builder()
                .nombre("Ana")
                .apellido("Gómez")
                .documentoIdentidad(new DocumentoIdentidad("1020304050"))
                .celular(new Celular("+573005698325"))
                .fechaNacimiento(LocalDate.now().minusYears(30))
                .correo(new Correo("ana.gomez@correo.com"))
                .clave(CLAVE_EN_CLARO)
                .build();
    }
}

package brian.plazoleta.usuarios.usecase.iniciarsesion;

import brian.plazoleta.usuarios.model.autenticacion.TokenAcceso;
import brian.plazoleta.usuarios.model.autenticacion.gateways.GeneradorToken;
import brian.plazoleta.usuarios.model.exception.CredencialesInvalidasException;
import brian.plazoleta.usuarios.model.exception.DatosInvalidosException;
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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IniciarSesionUseCaseTest {

    private static final String CLAVE = "Clave123*";
    private static final String CLAVE_CIFRADA = "$2a$10$claveCifradaDePrueba";
    private static final String MENSAJE_CREDENCIALES = "El correo o la clave no son correctos";

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private CifradorClave cifradorClave;

    @Mock
    private GeneradorToken generadorToken;

    private IniciarSesionUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new IniciarSesionUseCase(usuarioRepository, cifradorClave, generadorToken);
        lenient().when(usuarioRepository.buscarPorCorreo(new Correo("ana.gomez@correo.com")))
                .thenReturn(Mono.just(usuario()));
        lenient().when(cifradorClave.coincide(CLAVE, CLAVE_CIFRADA)).thenReturn(Mono.just(true));
        lenient().when(generadorToken.generar(any()))
                .thenReturn(Mono.just(new TokenAcceso("token-firmado", 3600)));
    }

    @Test
    void entregaElTokenCuandoElCorreoYLaClaveSonCorrectos() {
        StepVerifier.create(useCase.iniciar("ana.gomez@correo.com", CLAVE))
                .expectNext(new TokenAcceso("token-firmado", 3600))
                .verifyComplete();

        ArgumentCaptor<Usuario> autenticado = ArgumentCaptor.forClass(Usuario.class);
        verify(generadorToken).generar(autenticado.capture());
        assertEquals(7L, autenticado.getValue().getId());
        assertEquals(Rol.PROPIETARIO, autenticado.getValue().getRol());
    }

    @Test
    void encuentraAlUsuarioAunqueElCorreoLlegueEnMayusculas() {
        StepVerifier.create(useCase.iniciar("  Ana.Gomez@Correo.com ", CLAVE))
                .expectNextCount(1)
                .verifyComplete();
    }

    @Test
    void rechazaUnCorreoQueNoEstaRegistrado() {
        when(usuarioRepository.buscarPorCorreo(new Correo("nadie@correo.com"))).thenReturn(Mono.empty());

        verificarError(useCase.iniciar("nadie@correo.com", CLAVE),
                CredencialesInvalidasException.class, MENSAJE_CREDENCIALES);

        verifyNoInteractions(cifradorClave, generadorToken);
    }

    @Test
    void rechazaUnaClaveIncorrectaConElMismoMensaje() {
        when(cifradorClave.coincide("otra-clave", CLAVE_CIFRADA)).thenReturn(Mono.just(false));

        verificarError(useCase.iniciar("ana.gomez@correo.com", "otra-clave"),
                CredencialesInvalidasException.class, MENSAJE_CREDENCIALES);

        verifyNoInteractions(generadorToken);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void rechazaUnaClaveVacia(String clave) {
        verificarError(useCase.iniciar("ana.gomez@correo.com", clave),
                DatosInvalidosException.class, "La clave es obligatoria");

        verifyNoInteractions(usuarioRepository, cifradorClave, generadorToken);
    }

    @ParameterizedTest
    @NullAndEmptySource
    void rechazaUnCorreoVacio(String correo) {
        StepVerifier.create(useCase.iniciar(correo, CLAVE))
                .expectError(DatosInvalidosException.class)
                .verify();

        verifyNoInteractions(usuarioRepository, cifradorClave, generadorToken);
    }

    @Test
    void rechazaUnCorreoSinEstructura() {
        verificarError(useCase.iniciar("correo-sin-arroba", CLAVE),
                DatosInvalidosException.class, "El correo no tiene una estructura válida");

        verifyNoInteractions(usuarioRepository, cifradorClave, generadorToken);
    }

    private void verificarError(Mono<TokenAcceso> resultado, Class<? extends Throwable> tipo, String mensaje) {
        StepVerifier.create(resultado)
                .expectErrorSatisfies(error -> {
                    assertEquals(tipo, error.getClass());
                    assertEquals(mensaje, error.getMessage());
                })
                .verify();
    }

    private Usuario usuario() {
        return Usuario.builder()
                .id(7L)
                .nombre("Ana")
                .apellido("Gómez")
                .documentoIdentidad(new DocumentoIdentidad("1020304050"))
                .celular(new Celular("+573005698325"))
                .fechaNacimiento(LocalDate.of(1990, 5, 20))
                .correo(new Correo("ana.gomez@correo.com"))
                .clave(CLAVE_CIFRADA)
                .rol(Rol.PROPIETARIO)
                .build();
    }
}

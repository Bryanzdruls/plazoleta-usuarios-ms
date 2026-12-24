package brian.plazoleta.usuarios.usecase.consultarusuario;

import brian.plazoleta.usuarios.model.exception.DatosInvalidosException;
import brian.plazoleta.usuarios.model.exception.UsuarioNoEncontradoException;
import brian.plazoleta.usuarios.model.usuario.Celular;
import brian.plazoleta.usuarios.model.usuario.Correo;
import brian.plazoleta.usuarios.model.usuario.DocumentoIdentidad;
import brian.plazoleta.usuarios.model.usuario.Rol;
import brian.plazoleta.usuarios.model.usuario.Usuario;
import brian.plazoleta.usuarios.model.usuario.gateways.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConsultarUsuarioUseCaseTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private ConsultarUsuarioUseCase useCase;

    @Test
    void devuelveElUsuarioCuandoExiste() {
        Usuario propietario = Usuario.builder()
                .id(7L)
                .nombre("Ana")
                .apellido("Gómez")
                .documentoIdentidad(new DocumentoIdentidad("1020304050"))
                .celular(new Celular("+573005698325"))
                .fechaNacimiento(LocalDate.of(1990, 5, 20))
                .correo(new Correo("ana.gomez@correo.com"))
                .clave("claveCifrada")
                .rol(Rol.PROPIETARIO)
                .build();
        when(usuarioRepository.buscarPorId(7L)).thenReturn(Mono.just(propietario));

        StepVerifier.create(useCase.consultar(7L))
                .expectNext(propietario)
                .verifyComplete();
    }

    @Test
    void fallaCuandoElUsuarioNoExiste() {
        when(usuarioRepository.buscarPorId(99L)).thenReturn(Mono.empty());

        StepVerifier.create(useCase.consultar(99L))
                .expectErrorSatisfies(error -> {
                    assertEquals(UsuarioNoEncontradoException.class, error.getClass());
                    assertEquals("No existe un usuario con el id 99", error.getMessage());
                })
                .verify();
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0L, -1L})
    void rechazaUnIdQueNoEsPositivo(Long id) {
        StepVerifier.create(useCase.consultar(id))
                .expectErrorSatisfies(error -> {
                    assertEquals(DatosInvalidosException.class, error.getClass());
                    assertEquals("El id del usuario debe ser un número positivo", error.getMessage());
                })
                .verify();

        verifyNoInteractions(usuarioRepository);
    }
}

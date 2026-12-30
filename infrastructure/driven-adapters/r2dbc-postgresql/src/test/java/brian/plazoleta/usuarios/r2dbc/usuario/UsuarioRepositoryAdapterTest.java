package brian.plazoleta.usuarios.r2dbc.usuario;

import brian.plazoleta.usuarios.model.exception.UsuarioYaExisteException;
import brian.plazoleta.usuarios.model.usuario.Celular;
import brian.plazoleta.usuarios.model.usuario.Correo;
import brian.plazoleta.usuarios.model.usuario.DocumentoIdentidad;
import brian.plazoleta.usuarios.model.usuario.Rol;
import brian.plazoleta.usuarios.model.usuario.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioRepositoryAdapterTest {

    private static final Long ID_ROL_PROPIETARIO = 2L;
    private static final LocalDate FECHA_NACIMIENTO = LocalDate.of(1990, 5, 20);

    @Mock
    private UsuarioReactiveRepository repository;

    private UsuarioRepositoryAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new UsuarioRepositoryAdapter(repository);
    }

    @Test
    void guardaTraduciendoElRolYDevuelveElUsuarioConId() {
        when(repository.buscarIdRolPorNombre("PROPIETARIO")).thenReturn(Mono.just(ID_ROL_PROPIETARIO));
        when(repository.save(any(UsuarioEntity.class)))
                .thenAnswer(invocacion -> Mono.just(
                        invocacion.<UsuarioEntity>getArgument(0).toBuilder().id(7L).build()));

        StepVerifier.create(adapter.guardar(propietario()))
                .assertNext(guardado -> {
                    assertEquals(7L, guardado.getId());
                    assertEquals(Rol.PROPIETARIO, guardado.getRol());
                    assertEquals(new Correo("ana.gomez@correo.com"), guardado.getCorreo());
                    assertEquals(new DocumentoIdentidad("1020304050"), guardado.getDocumentoIdentidad());
                    assertEquals(new Celular("+573005698325"), guardado.getCelular());
                    assertEquals(FECHA_NACIMIENTO, guardado.getFechaNacimiento());
                })
                .verifyComplete();

        ArgumentCaptor<UsuarioEntity> entidad = ArgumentCaptor.forClass(UsuarioEntity.class);
        verify(repository).save(entidad.capture());
        assertNull(entidad.getValue().getId());
        assertEquals(ID_ROL_PROPIETARIO, entidad.getValue().getIdRol());
        assertEquals("1020304050", entidad.getValue().getDocumentoIdentidad());
        assertEquals("+573005698325", entidad.getValue().getCelular());
        assertEquals("ana.gomez@correo.com", entidad.getValue().getCorreo());
        assertEquals("claveCifrada", entidad.getValue().getClave());
        assertEquals("Ana", entidad.getValue().getNombre());
        assertEquals("Gómez", entidad.getValue().getApellido());
        assertEquals(FECHA_NACIMIENTO, entidad.getValue().getFechaNacimiento());
    }

    @Test
    void fallaSiElRolNoEstaRegistrado() {
        when(repository.buscarIdRolPorNombre("PROPIETARIO")).thenReturn(Mono.empty());

        StepVerifier.create(adapter.guardar(propietario()))
                .expectError(IllegalStateException.class)
                .verify();

        verify(repository, never()).save(any(UsuarioEntity.class));
    }

    @Test
    void traduceElCorreoDuplicado() {
        verificarDuplicado("uq_usuarios_correo", "Ya existe un usuario con ese correo");
    }

    @Test
    void traduceElDocumentoDuplicado() {
        verificarDuplicado("uq_usuarios_documento", "Ya existe un usuario con ese documento de identidad");
    }

    @Test
    void traduceCualquierOtroDuplicado() {
        verificarDuplicado("otra_restriccion", "Ya existe un usuario con esos datos");
    }

    @Test
    void consultaSiExisteElDocumento() {
        when(repository.existeDocumento("1020304050")).thenReturn(Mono.just(true));

        StepVerifier.create(adapter.existePorDocumento(new DocumentoIdentidad("1020304050")))
                .expectNext(true)
                .verifyComplete();
    }

    @Test
    void consultaSiExisteElCorreoEnMinusculas() {
        when(repository.existeCorreo("ana.gomez@correo.com")).thenReturn(Mono.just(false));

        StepVerifier.create(adapter.existePorCorreo(new Correo("Ana.Gomez@Correo.com")))
                .expectNext(false)
                .verifyComplete();
    }

    @Test
    void buscaPorIdYTraduceElRol() {
        UsuarioEntity entidad = UsuarioEntity.builder()
                .id(7L)
                .nombre("Ana")
                .apellido("Gómez")
                .documentoIdentidad("1020304050")
                .celular("+573005698325")
                .fechaNacimiento(FECHA_NACIMIENTO)
                .correo("ana.gomez@correo.com")
                .clave("claveCifrada")
                .idRol(ID_ROL_PROPIETARIO)
                .build();
        when(repository.findById(7L)).thenReturn(Mono.just(entidad));
        when(repository.buscarNombreRolPorId(ID_ROL_PROPIETARIO)).thenReturn(Mono.just("PROPIETARIO"));

        StepVerifier.create(adapter.buscarPorId(7L))
                .assertNext(encontrado -> {
                    assertEquals(7L, encontrado.getId());
                    assertEquals("Ana", encontrado.getNombre());
                    assertEquals(Rol.PROPIETARIO, encontrado.getRol());
                    assertEquals(new Correo("ana.gomez@correo.com"), encontrado.getCorreo());
                })
                .verifyComplete();
    }

    @Test
    void buscaPorCorreoEnMinusculasYTraduceElRol() {
        UsuarioEntity entidad = UsuarioEntity.builder()
                .id(7L)
                .nombre("Ana")
                .apellido("Gómez")
                .documentoIdentidad("1020304050")
                .celular("+573005698325")
                .fechaNacimiento(FECHA_NACIMIENTO)
                .correo("ana.gomez@correo.com")
                .clave("claveCifrada")
                .idRol(ID_ROL_PROPIETARIO)
                .build();
        when(repository.buscarPorCorreo("ana.gomez@correo.com")).thenReturn(Mono.just(entidad));
        when(repository.buscarNombreRolPorId(ID_ROL_PROPIETARIO)).thenReturn(Mono.just("PROPIETARIO"));

        StepVerifier.create(adapter.buscarPorCorreo(new Correo("Ana.Gomez@Correo.com")))
                .assertNext(encontrado -> {
                    assertEquals(7L, encontrado.getId());
                    assertEquals("claveCifrada", encontrado.getClave());
                    assertEquals(Rol.PROPIETARIO, encontrado.getRol());
                })
                .verifyComplete();
    }

    @Test
    void noDevuelveNadaSiElCorreoNoExiste() {
        when(repository.buscarPorCorreo("nadie@correo.com")).thenReturn(Mono.empty());

        StepVerifier.create(adapter.buscarPorCorreo(new Correo("nadie@correo.com")))
                .verifyComplete();

        verify(repository, never()).buscarNombreRolPorId(any());
    }

    @Test
    void noDevuelveNadaSiElIdNoExiste() {
        when(repository.findById(99L)).thenReturn(Mono.empty());

        StepVerifier.create(adapter.buscarPorId(99L))
                .verifyComplete();

        verify(repository, never()).buscarNombreRolPorId(any());
    }

    private void verificarDuplicado(String restriccion, String mensajeEsperado) {
        when(repository.buscarIdRolPorNombre("PROPIETARIO")).thenReturn(Mono.just(ID_ROL_PROPIETARIO));
        when(repository.save(any(UsuarioEntity.class))).thenReturn(Mono.error(new DuplicateKeyException(
                "duplicate key value violates unique constraint \"" + restriccion + "\"")));

        StepVerifier.create(adapter.guardar(propietario()))
                .expectErrorSatisfies(error -> {
                    assertEquals(UsuarioYaExisteException.class, error.getClass());
                    assertEquals(mensajeEsperado, error.getMessage());
                })
                .verify();
    }

    private Usuario propietario() {
        return Usuario.builder()
                .nombre("Ana")
                .apellido("Gómez")
                .documentoIdentidad(new DocumentoIdentidad("1020304050"))
                .celular(new Celular("+573005698325"))
                .fechaNacimiento(FECHA_NACIMIENTO)
                .correo(new Correo("ana.gomez@correo.com"))
                .clave("claveCifrada")
                .rol(Rol.PROPIETARIO)
                .build();
    }
}

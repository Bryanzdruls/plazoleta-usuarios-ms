package brian.plazoleta.usuarios.api;

import brian.plazoleta.usuarios.api.config.AuthorizationJwt;
import brian.plazoleta.usuarios.api.error.ManejadorGlobalErrores;
import brian.plazoleta.usuarios.model.exception.DatosInvalidosException;
import brian.plazoleta.usuarios.model.exception.UsuarioYaExisteException;
import brian.plazoleta.usuarios.model.exception.UsuarioNoEncontradoException;
import brian.plazoleta.usuarios.model.usuario.Celular;
import brian.plazoleta.usuarios.model.usuario.Correo;
import brian.plazoleta.usuarios.model.usuario.DocumentoIdentidad;
import brian.plazoleta.usuarios.model.usuario.Rol;
import brian.plazoleta.usuarios.model.usuario.Usuario;
import brian.plazoleta.usuarios.usecase.consultarusuario.ConsultarUsuarioUseCase;
import brian.plazoleta.usuarios.usecase.crearpropietario.CrearPropietarioUseCase;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Base64;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@WebFluxTest
@ContextConfiguration(classes = {UsuarioController.class, ManejadorGlobalErrores.class, AuthorizationJwt.class})
@TestPropertySource(properties = {
        "jwt.issuer=" + UsuarioControllerTest.EMISOR,
        "jwt.json-exp-roles=/roles",
        "jwt.secret=" + UsuarioControllerTest.SECRETO
})
class UsuarioControllerTest {

    static final String EMISOR = "plazoleta-usuarios";
    static final String SECRETO = "cGxhem9sZXRhLXVzdWFyaW9zLWNsYXZlLWRlLXBydWViYXMtMDAwMQ==";

    private static final String RUTA = "/api/usuarios/propietarios";
    private static final String SOLICITUD_VALIDA = """
            {
              "nombre": "Ana",
              "apellido": "Gómez",
              "documentoIdentidad": "1020304050",
              "celular": "+573005698325",
              "fechaNacimiento": "1990-05-20",
              "correo": "Ana.Gomez@Correo.com",
              "clave": "Clave123*"
            }
            """;

    @Autowired
    private WebTestClient webTestClient;

    @MockitoBean
    private CrearPropietarioUseCase crearPropietarioUseCase;

    @MockitoBean
    private ConsultarUsuarioUseCase consultarUsuarioUseCase;

    @Test
    void creaElPropietarioCuandoLoPideUnAdministrador() throws JOSEException {
        when(crearPropietarioUseCase.crear(any())).thenAnswer(invocacion -> Mono.just(
                invocacion.<Usuario>getArgument(0).toBuilder().id(2L).clave("hash").rol(Rol.PROPIETARIO).build()));

        webTestClient.post().uri(RUTA)
                .header("Authorization", "Bearer " + token("ADMINISTRADOR"))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(SOLICITUD_VALIDA)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isEqualTo(2)
                .jsonPath("$.nombre").isEqualTo("Ana")
                .jsonPath("$.apellido").isEqualTo("Gómez")
                .jsonPath("$.documentoIdentidad").isEqualTo("1020304050")
                .jsonPath("$.celular").isEqualTo("+573005698325")
                .jsonPath("$.fechaNacimiento").isEqualTo("1990-05-20")
                .jsonPath("$.correo").isEqualTo("ana.gomez@correo.com")
                .jsonPath("$.rol").isEqualTo("PROPIETARIO")
                .jsonPath("$.clave").doesNotExist();

        ArgumentCaptor<Usuario> recibido = ArgumentCaptor.forClass(Usuario.class);
        verify(crearPropietarioUseCase).crear(recibido.capture());
        assertEquals("Clave123*", recibido.getValue().getClave());
        assertNull(recibido.getValue().getRol());
        assertNull(recibido.getValue().getId());
    }

    @Test
    void respondeNoAutorizadoSinToken() {
        webTestClient.post().uri(RUTA)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(SOLICITUD_VALIDA)
                .exchange()
                .expectStatus().isUnauthorized();

        verifyNoInteractions(crearPropietarioUseCase);
    }

    @Test
    void respondeNoAutorizadoConTokenVencido() throws JOSEException {
        webTestClient.post().uri(RUTA)
                .header("Authorization", "Bearer " + token("ADMINISTRADOR", Instant.now().minusSeconds(3600)))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(SOLICITUD_VALIDA)
                .exchange()
                .expectStatus().isUnauthorized();

        verifyNoInteractions(crearPropietarioUseCase);
    }

    @Test
    void respondeProhibidoSiElRolNoEsAdministrador() throws JOSEException {
        webTestClient.post().uri(RUTA)
                .header("Authorization", "Bearer " + token("PROPIETARIO"))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(SOLICITUD_VALIDA)
                .exchange()
                .expectStatus().isForbidden();

        verifyNoInteractions(crearPropietarioUseCase);
    }

    @Test
    void respondeSolicitudIncorrectaSiUnDatoTieneFormatoInvalido() throws JOSEException {
        String solicitud = SOLICITUD_VALIDA.replace("Ana.Gomez@Correo.com", "correo-sin-arroba");

        webTestClient.post().uri(RUTA)
                .header("Authorization", "Bearer " + token("ADMINISTRADOR"))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(solicitud)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.codigo").isEqualTo("DATOS_INVALIDOS")
                .jsonPath("$.mensaje").isEqualTo("El correo no tiene una estructura válida");

        verifyNoInteractions(crearPropietarioUseCase);
    }

    @Test
    void respondeSolicitudIncorrectaSiElCasoDeUsoRechazaLosDatos() throws JOSEException {
        when(crearPropietarioUseCase.crear(any()))
                .thenReturn(Mono.error(new DatosInvalidosException("El propietario debe ser mayor de edad")));

        webTestClient.post().uri(RUTA)
                .header("Authorization", "Bearer " + token("ADMINISTRADOR"))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(SOLICITUD_VALIDA)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.codigo").isEqualTo("DATOS_INVALIDOS")
                .jsonPath("$.mensaje").isEqualTo("El propietario debe ser mayor de edad");
    }

    @Test
    void respondeSolicitudIncorrectaSiElCuerpoNoSePuedeLeer() throws JOSEException {
        String solicitud = SOLICITUD_VALIDA.replace("1990-05-20", "20/05/1990");

        webTestClient.post().uri(RUTA)
                .header("Authorization", "Bearer " + token("ADMINISTRADOR"))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(solicitud)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.codigo").isEqualTo("SOLICITUD_INVALIDA");

        verifyNoInteractions(crearPropietarioUseCase);
    }

    @Test
    void respondeConflictoSiElUsuarioYaExiste() throws JOSEException {
        when(crearPropietarioUseCase.crear(any()))
                .thenReturn(Mono.error(new UsuarioYaExisteException("Ya existe un usuario con ese correo")));

        webTestClient.post().uri(RUTA)
                .header("Authorization", "Bearer " + token("ADMINISTRADOR"))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(SOLICITUD_VALIDA)
                .exchange()
                .expectStatus().isEqualTo(409)
                .expectBody()
                .jsonPath("$.codigo").isEqualTo("USUARIO_YA_EXISTE")
                .jsonPath("$.mensaje").isEqualTo("Ya existe un usuario con ese correo");
    }

    @Test
    void devuelveElUsuarioConsultadoPorUnAdministrador() throws JOSEException {
        when(consultarUsuarioUseCase.consultar(7L)).thenReturn(Mono.just(Usuario.builder()
                .id(7L)
                .nombre("Ana")
                .apellido("Gómez")
                .documentoIdentidad(new DocumentoIdentidad("1020304050"))
                .celular(new Celular("+573005698325"))
                .fechaNacimiento(LocalDate.of(1990, 5, 20))
                .correo(new Correo("ana.gomez@correo.com"))
                .clave("claveCifrada")
                .rol(Rol.PROPIETARIO)
                .build()));

        webTestClient.get().uri("/api/usuarios/7")
                .header("Authorization", "Bearer " + token("ADMINISTRADOR"))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo(7)
                .jsonPath("$.nombre").isEqualTo("Ana")
                .jsonPath("$.rol").isEqualTo("PROPIETARIO")
                .jsonPath("$.clave").doesNotExist();
    }

    @Test
    void respondeNoEncontradoSiElUsuarioNoExiste() throws JOSEException {
        when(consultarUsuarioUseCase.consultar(99L))
                .thenReturn(Mono.error(new UsuarioNoEncontradoException("No existe un usuario con el id 99")));

        webTestClient.get().uri("/api/usuarios/99")
                .header("Authorization", "Bearer " + token("ADMINISTRADOR"))
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.codigo").isEqualTo("USUARIO_NO_ENCONTRADO")
                .jsonPath("$.mensaje").isEqualTo("No existe un usuario con el id 99");
    }

    @Test
    void respondeSolicitudIncorrectaSiElIdNoEsNumerico() throws JOSEException {
        webTestClient.get().uri("/api/usuarios/abc")
                .header("Authorization", "Bearer " + token("ADMINISTRADOR"))
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.codigo").isEqualTo("SOLICITUD_INVALIDA");

        verifyNoInteractions(consultarUsuarioUseCase);
    }

    @Test
    void laConsultaRespondeNoAutorizadoSinToken() {
        webTestClient.get().uri("/api/usuarios/7")
                .exchange()
                .expectStatus().isUnauthorized();

        verifyNoInteractions(consultarUsuarioUseCase);
    }

    @Test
    void laConsultaRespondeProhibidoSiElRolNoEsAdministrador() throws JOSEException {
        webTestClient.get().uri("/api/usuarios/7")
                .header("Authorization", "Bearer " + token("PROPIETARIO"))
                .exchange()
                .expectStatus().isForbidden();

        verifyNoInteractions(consultarUsuarioUseCase);
    }

    private String token(String rol) throws JOSEException {
        return token(rol, Instant.now().plusSeconds(3600));
    }

    private String token(String rol, Instant expira) throws JOSEException {
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .issuer(EMISOR)
                .subject("1")
                .claim("roles", List.of(rol))
                .issueTime(Date.from(expira.minusSeconds(7200)))
                .expirationTime(Date.from(expira))
                .build();
        SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
        jwt.sign(new MACSigner(Base64.getDecoder().decode(SECRETO)));
        return jwt.serialize();
    }
}

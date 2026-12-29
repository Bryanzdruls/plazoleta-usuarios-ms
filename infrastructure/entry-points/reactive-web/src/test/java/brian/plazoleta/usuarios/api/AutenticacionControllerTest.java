package brian.plazoleta.usuarios.api;

import brian.plazoleta.usuarios.api.config.AuthorizationJwt;
import brian.plazoleta.usuarios.api.error.ManejadorGlobalErrores;
import brian.plazoleta.usuarios.model.autenticacion.TokenAcceso;
import brian.plazoleta.usuarios.model.exception.CredencialesInvalidasException;
import brian.plazoleta.usuarios.model.exception.DatosInvalidosException;
import brian.plazoleta.usuarios.usecase.iniciarsesion.IniciarSesionUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@WebFluxTest
@ContextConfiguration(classes = {AutenticacionController.class, ManejadorGlobalErrores.class, AuthorizationJwt.class})
@TestPropertySource(properties = {
        "jwt.issuer=plazoleta-usuarios",
        "jwt.json-exp-roles=/roles",
        "jwt.secret=cGxhem9sZXRhLXVzdWFyaW9zLWNsYXZlLWRlLXBydWViYXMtMDAwMQ=="
})
class AutenticacionControllerTest {

    private static final String RUTA = "/api/login";
    private static final String CREDENCIALES = """
            {"correo": "ana.gomez@correo.com", "clave": "Clave123*"}
            """;

    @Autowired
    private WebTestClient webTestClient;

    @MockitoBean
    private IniciarSesionUseCase iniciarSesionUseCase;

    @Test
    void entregaElTokenSinExigirAutenticacionPrevia() {
        when(iniciarSesionUseCase.iniciar("ana.gomez@correo.com", "Clave123*"))
                .thenReturn(Mono.just(new TokenAcceso("token-firmado", 3600)));

        webTestClient.post().uri(RUTA)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(CREDENCIALES)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.token").isEqualTo("token-firmado")
                .jsonPath("$.tipo").isEqualTo("Bearer")
                .jsonPath("$.expiraEn").isEqualTo(3600)
                .jsonPath("$.clave").doesNotExist();

        verify(iniciarSesionUseCase).iniciar("ana.gomez@correo.com", "Clave123*");
    }

    @Test
    void respondeNoAutorizadoConCredencialesIncorrectas() {
        when(iniciarSesionUseCase.iniciar(any(), any())).thenReturn(Mono.error(
                new CredencialesInvalidasException("El correo o la clave no son correctos")));

        webTestClient.post().uri(RUTA)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(CREDENCIALES)
                .exchange()
                .expectStatus().isUnauthorized()
                .expectBody()
                .jsonPath("$.codigo").isEqualTo("CREDENCIALES_INVALIDAS")
                .jsonPath("$.mensaje").isEqualTo("El correo o la clave no son correctos")
                .jsonPath("$.token").doesNotExist();
    }

    @Test
    void respondeSolicitudIncorrectaSiFaltaLaClave() {
        when(iniciarSesionUseCase.iniciar("ana.gomez@correo.com", null)).thenReturn(Mono.error(
                new DatosInvalidosException("La clave es obligatoria")));

        webTestClient.post().uri(RUTA)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"correo\": \"ana.gomez@correo.com\"}")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.codigo").isEqualTo("DATOS_INVALIDOS")
                .jsonPath("$.mensaje").isEqualTo("La clave es obligatoria");
    }

    @Test
    void respondeSolicitudIncorrectaSiElJsonEstaMalFormado() {
        webTestClient.post().uri(RUTA)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"correo\": ")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.codigo").isEqualTo("SOLICITUD_INVALIDA");

        verifyNoInteractions(iniciarSesionUseCase);
    }

    @Test
    void soloElMetodoPostEsPublico() {
        webTestClient.get().uri(RUTA)
                .exchange()
                .expectStatus().isUnauthorized();

        verifyNoInteractions(iniciarSesionUseCase);
    }
}

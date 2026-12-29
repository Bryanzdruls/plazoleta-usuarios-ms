package brian.plazoleta.usuarios.api;

import brian.plazoleta.usuarios.api.dto.ErrorResponse;
import brian.plazoleta.usuarios.api.dto.IniciarSesionRequest;
import brian.plazoleta.usuarios.api.dto.TokenResponse;
import brian.plazoleta.usuarios.usecase.iniciarsesion.IniciarSesionUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping(value = "/api", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@Tag(name = "Autenticación", description = "Inicio de sesión")
public class AutenticacionController {

    private static final String TIPO_TOKEN = "Bearer";

    private final IniciarSesionUseCase iniciarSesionUseCase;

    @PostMapping(path = "/login", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            summary = "Iniciar sesión",
            description = "Valida el correo y la clave, y entrega un token JWT. No requiere autenticación.")
    @ApiResponse(responseCode = "200", description = "Credenciales correctas",
            content = @Content(schema = @Schema(implementation = TokenResponse.class)))
    @ApiResponse(responseCode = "400", description = "Falta el correo o la clave, o el correo no tiene formato válido",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "401", description = "El correo o la clave no son correctos",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public Mono<TokenResponse> iniciarSesion(@RequestBody IniciarSesionRequest solicitud) {
        return iniciarSesionUseCase.iniciar(solicitud.correo(), solicitud.clave())
                .map(token -> new TokenResponse(token.valor(), TIPO_TOKEN, token.expiraEnSegundos()));
    }
}

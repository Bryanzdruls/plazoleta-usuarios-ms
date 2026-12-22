package brian.plazoleta.usuarios.api;

import brian.plazoleta.usuarios.api.config.OpenApiConfig;
import brian.plazoleta.usuarios.api.dto.CrearPropietarioRequest;
import brian.plazoleta.usuarios.api.dto.ErrorResponse;
import brian.plazoleta.usuarios.api.dto.UsuarioResponse;
import brian.plazoleta.usuarios.api.mapper.UsuarioDtoMapper;
import brian.plazoleta.usuarios.usecase.crearpropietario.CrearPropietarioUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping(value = "/api/usuarios", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@Tag(name = "Usuarios", description = "Creación de cuentas de la plazoleta")
public class UsuarioController {

    private final CrearPropietarioUseCase crearPropietarioUseCase;

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @PostMapping(path = "/propietarios", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Crear propietario",
            description = "Crea la cuenta de un propietario. Solo la puede usar un administrador.",
            security = @SecurityRequirement(name = OpenApiConfig.ESQUEMA_BEARER))
    @ApiResponse(responseCode = "201", description = "Propietario creado",
            content = @Content(schema = @Schema(implementation = UsuarioResponse.class)))
    @ApiResponse(responseCode = "400", description = "Datos inválidos o faltantes",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "401", description = "Token ausente, vencido o inválido", content = @Content)
    @ApiResponse(responseCode = "403", description = "El usuario autenticado no es administrador", content = @Content)
    @ApiResponse(responseCode = "409", description = "El documento o el correo ya están registrados",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public Mono<UsuarioResponse> crearPropietario(@RequestBody CrearPropietarioRequest solicitud) {
        return Mono.fromCallable(() -> UsuarioDtoMapper.aDominio(solicitud))
                .flatMap(crearPropietarioUseCase::crear)
                .map(UsuarioDtoMapper::aRespuesta);
    }
}

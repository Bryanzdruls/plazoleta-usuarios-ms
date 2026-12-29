package brian.plazoleta.usuarios.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Credenciales para iniciar sesión")
public record IniciarSesionRequest(
        @Schema(example = "ana.gomez@correo.com")
        String correo,
        @Schema(example = "Clave123*")
        String clave) {
}

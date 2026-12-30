package brian.plazoleta.usuarios.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Token de acceso para usar en la cabecera Authorization")
public record TokenResponse(
        @Schema(example = "eyJhbGciOiJIUzI1NiJ9...")
        String token,
        @Schema(example = "Bearer")
        String tipo,
        @Schema(example = "3600", description = "Segundos que faltan para que el token venza")
        long expiraEn) {
}

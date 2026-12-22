package brian.plazoleta.usuarios.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Detalle de un error de la API")
public record ErrorResponse(
        @Schema(example = "DATOS_INVALIDOS")
        String codigo,
        @Schema(example = "El correo no tiene una estructura válida")
        String mensaje) {
}

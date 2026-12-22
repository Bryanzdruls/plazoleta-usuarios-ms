package brian.plazoleta.usuarios.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(description = "Datos para crear la cuenta de un propietario")
public record CrearPropietarioRequest(
        @Schema(example = "Ana", requiredMode = Schema.RequiredMode.REQUIRED)
        String nombre,
        @Schema(example = "Gómez", requiredMode = Schema.RequiredMode.REQUIRED)
        String apellido,
        @Schema(description = "Solo dígitos", example = "1020304050", requiredMode = Schema.RequiredMode.REQUIRED)
        String documentoIdentidad,
        @Schema(description = "Máximo 13 caracteres; puede iniciar con +", example = "+573005698325",
                requiredMode = Schema.RequiredMode.REQUIRED)
        String celular,
        @Schema(description = "El propietario debe ser mayor de edad", example = "1990-05-20",
                requiredMode = Schema.RequiredMode.REQUIRED)
        LocalDate fechaNacimiento,
        @Schema(example = "ana.gomez@correo.com", requiredMode = Schema.RequiredMode.REQUIRED)
        String correo,
        @Schema(description = "Se almacena cifrada", example = "Clave123*", requiredMode = Schema.RequiredMode.REQUIRED)
        String clave) {
}

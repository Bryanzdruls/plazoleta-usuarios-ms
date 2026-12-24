package brian.plazoleta.usuarios.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(description = "Datos de un usuario; nunca incluye la clave")
public record UsuarioResponse(
        @Schema(example = "2")
        Long id,
        @Schema(example = "Ana")
        String nombre,
        @Schema(example = "Gómez")
        String apellido,
        @Schema(example = "1020304050")
        String documentoIdentidad,
        @Schema(example = "+573005698325")
        String celular,
        @Schema(example = "1990-05-20")
        LocalDate fechaNacimiento,
        @Schema(example = "ana.gomez@correo.com")
        String correo,
        @Schema(example = "PROPIETARIO")
        String rol) {
}

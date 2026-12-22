package brian.plazoleta.usuarios.model.usuario;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.Getter;
import java.time.LocalDate;

@Getter
@AllArgsConstructor
@Builder(toBuilder = true)
public class Usuario {
    private final Long id;
    private final String nombre;
    private final String apellido;
    private final DocumentoIdentidad documentoIdentidad;
    private final Celular celular;
    private final LocalDate fechaNacimiento;
    private final Correo correo;
    private final String clave;
    private final Rol rol;
}
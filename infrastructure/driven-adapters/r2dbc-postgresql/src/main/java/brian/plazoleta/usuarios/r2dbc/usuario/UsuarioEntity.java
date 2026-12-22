package brian.plazoleta.usuarios.r2dbc.usuario;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Table("usuarios")
public class UsuarioEntity {

    @Id
    private Long id;

    private String nombre;

    private String apellido;

    @Column("documento_identidad")
    private String documentoIdentidad;

    private String celular;

    @Column("fecha_nacimiento")
    private LocalDate fechaNacimiento;

    private String correo;

    private String clave;

    @Column("id_rol")
    private Long idRol;
}

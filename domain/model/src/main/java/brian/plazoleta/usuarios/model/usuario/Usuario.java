package brian.plazoleta.usuarios.model.usuario;

import brian.plazoleta.usuarios.model.exception.DatosInvalidosException;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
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

    @Builder(toBuilder = true)
    public Usuario(Long id, String nombre, String apellido, DocumentoIdentidad documentoIdentidad, Celular celular,
                   LocalDate fechaNacimiento, Correo correo, String clave, Rol rol) {
        this.id = id;
        this.nombre = exigirTexto(nombre, "El nombre es obligatorio").trim();
        this.apellido = exigirTexto(apellido, "El apellido es obligatorio").trim();
        this.documentoIdentidad = exigirValor(documentoIdentidad, "El documento de identidad es obligatorio");
        this.celular = exigirValor(celular, "El celular es obligatorio");
        this.fechaNacimiento = fechaNacimiento;
        this.correo = exigirValor(correo, "El correo es obligatorio");
        this.clave = exigirTexto(clave, "La clave es obligatoria");
        this.rol = rol;
    }

    private static String exigirTexto(String valor, String mensaje) {
        if (valor == null || valor.isBlank()) {
            throw new DatosInvalidosException(mensaje);
        }
        return valor;
    }

    private static <T> T exigirValor(T valor, String mensaje) {
        if (valor == null) {
            throw new DatosInvalidosException(mensaje);
        }
        return valor;
    }
}

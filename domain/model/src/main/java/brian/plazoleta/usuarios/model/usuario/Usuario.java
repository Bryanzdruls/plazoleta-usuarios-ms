package brian.plazoleta.usuarios.model.usuario;

import brian.plazoleta.usuarios.model.exception.DatosInvalidosException;
import lombok.Builder;
import lombok.Getter;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

@Getter
public class Usuario {

    private static final int LARGO_MAXIMO_NOMBRE = 80;
    private static final int LARGO_MAXIMO_APELLIDO = 80;
    private static final int BYTES_MAXIMOS_CLAVE = 72;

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
        this.nombre = exigirLargo(exigirTexto(nombre, "El nombre es obligatorio").trim(),
                LARGO_MAXIMO_NOMBRE, "El nombre debe tener máximo 80 caracteres");
        this.apellido = exigirLargo(exigirTexto(apellido, "El apellido es obligatorio").trim(),
                LARGO_MAXIMO_APELLIDO, "El apellido debe tener máximo 80 caracteres");
        this.documentoIdentidad = exigirValor(documentoIdentidad, "El documento de identidad es obligatorio");
        this.celular = exigirValor(celular, "El celular es obligatorio");
        this.fechaNacimiento = fechaNacimiento;
        this.correo = exigirValor(correo, "El correo es obligatorio");
        this.clave = exigirClave(clave);
        this.rol = rol;
    }

    private static String exigirTexto(String valor, String mensaje) {
        if (valor == null || valor.isBlank()) {
            throw new DatosInvalidosException(mensaje);
        }
        return valor;
    }

    private static String exigirLargo(String valor, int largoMaximo, String mensaje) {
        if (valor.length() > largoMaximo) {
            throw new DatosInvalidosException(mensaje);
        }
        return valor;
    }

    private static String exigirClave(String clave) {
        exigirTexto(clave, "La clave es obligatoria");
        if (clave.getBytes(StandardCharsets.UTF_8).length > BYTES_MAXIMOS_CLAVE) {
            throw new DatosInvalidosException("La clave debe ocupar máximo 72 bytes");
        }
        return clave;
    }

    private static <T> T exigirValor(T valor, String mensaje) {
        if (valor == null) {
            throw new DatosInvalidosException(mensaje);
        }
        return valor;
    }
}

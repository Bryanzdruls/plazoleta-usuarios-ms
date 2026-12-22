package brian.plazoleta.usuarios.model.usuario;

import brian.plazoleta.usuarios.model.exception.DatosInvalidosException;

import java.util.regex.Pattern;

public record Correo(String valor) {

    private static final Pattern FORMATO =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$");

    public Correo {
        if (valor == null || valor.isBlank()) {
            throw new DatosInvalidosException("El correo es obligatorio");
        }
        valor = valor.trim().toLowerCase();
        if (!FORMATO.matcher(valor).matches()) {
            throw new DatosInvalidosException("El correo no tiene una estructura válida");
        }
    }
}
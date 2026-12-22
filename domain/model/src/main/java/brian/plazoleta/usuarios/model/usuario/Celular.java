package brian.plazoleta.usuarios.model.usuario;

import brian.plazoleta.usuarios.model.exception.DatosInvalidosException;

import java.util.regex.Pattern;

public record Celular(String valor) {

    private static final int LARGO_MAXIMO = 13;
    private static final Pattern FORMATO = Pattern.compile("^\\+?[0-9]+$");

    public Celular {
        if (valor == null || valor.isBlank()) {
            throw new DatosInvalidosException("El celular es obligatorio");
        }
        valor = valor.trim();
        if (valor.length() > LARGO_MAXIMO) {
            throw new DatosInvalidosException("El celular debe tener máximo 13 caracteres");
        }
        if (!FORMATO.matcher(valor).matches()) {
            throw new DatosInvalidosException(
                    "El celular solo puede contener números y, opcionalmente, el símbolo + al inicio");
        }
    }
}
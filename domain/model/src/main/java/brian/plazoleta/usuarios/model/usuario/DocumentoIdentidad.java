package brian.plazoleta.usuarios.model.usuario;

import brian.plazoleta.usuarios.model.exception.DatosInvalidosException;

import java.util.regex.Pattern;

public record DocumentoIdentidad(String valor) {

    private static final int LARGO_MAXIMO = 20;
    private static final Pattern FORMATO = Pattern.compile("^[0-9]+$");

    public DocumentoIdentidad {
        if (valor == null || valor.isBlank()) {
            throw new DatosInvalidosException("El documento de identidad es obligatorio");
        }
        valor = valor.trim();
        if (valor.length() > LARGO_MAXIMO) {
            throw new DatosInvalidosException("El documento de identidad debe tener máximo 20 dígitos");
        }
        if (!FORMATO.matcher(valor).matches()) {
            throw new DatosInvalidosException("El documento de identidad debe ser únicamente numérico");
        }
    }
}
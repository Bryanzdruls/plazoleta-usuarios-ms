package brian.plazoleta.usuarios.api.error;

import brian.plazoleta.usuarios.api.dto.ErrorResponse;
import brian.plazoleta.usuarios.model.exception.DatosInvalidosException;
import brian.plazoleta.usuarios.model.exception.UsuarioYaExisteException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ServerWebInputException;

@RestControllerAdvice
public class ManejadorGlobalErrores {

    @ExceptionHandler(DatosInvalidosException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse datosInvalidos(DatosInvalidosException error) {
        return new ErrorResponse("DATOS_INVALIDOS", error.getMessage());
    }

    @ExceptionHandler(UsuarioYaExisteException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse usuarioYaExiste(UsuarioYaExisteException error) {
        return new ErrorResponse("USUARIO_YA_EXISTE", error.getMessage());
    }

    @ExceptionHandler(ServerWebInputException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse solicitudIlegible(ServerWebInputException error) {
        return new ErrorResponse("SOLICITUD_INVALIDA",
                "El cuerpo de la solicitud no se pudo leer; revisa el formato JSON y el de las fechas (AAAA-MM-DD)");
    }
}

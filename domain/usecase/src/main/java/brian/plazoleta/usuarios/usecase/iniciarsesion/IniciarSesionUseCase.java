package brian.plazoleta.usuarios.usecase.iniciarsesion;

import brian.plazoleta.usuarios.model.autenticacion.TokenAcceso;
import brian.plazoleta.usuarios.model.autenticacion.gateways.GeneradorToken;
import brian.plazoleta.usuarios.model.exception.CredencialesInvalidasException;
import brian.plazoleta.usuarios.model.exception.DatosInvalidosException;
import brian.plazoleta.usuarios.model.usuario.Correo;
import brian.plazoleta.usuarios.model.usuario.Usuario;
import brian.plazoleta.usuarios.model.usuario.gateways.CifradorClave;
import brian.plazoleta.usuarios.model.usuario.gateways.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class IniciarSesionUseCase {

    private static final String MENSAJE_CREDENCIALES = "Credenciales inválidas";

    private final UsuarioRepository usuarioRepository;
    private final CifradorClave cifradorClave;
    private final GeneradorToken generadorToken;

    public Mono<TokenAcceso> iniciar(String correo, String clave) {
        if (clave == null || clave.isBlank()) {
            return Mono.error(new CredencialesInvalidasException(MENSAJE_CREDENCIALES));
        }
        return Mono.fromCallable(() -> new Correo(correo))
                .onErrorMap(DatosInvalidosException.class,
                        error -> new CredencialesInvalidasException(MENSAJE_CREDENCIALES))
                .flatMap(usuarioRepository::buscarPorCorreo)
                .switchIfEmpty(Mono.error(() -> new CredencialesInvalidasException(MENSAJE_CREDENCIALES)))
                .flatMap(usuario -> validarClave(usuario, clave))
                .flatMap(generadorToken::generar);
    }

    private Mono<Usuario> validarClave(Usuario usuario, String clave) {
        return cifradorClave.coincide(clave, usuario.getClave())
                .flatMap(coincide -> Boolean.TRUE.equals(coincide)
                        ? Mono.just(usuario)
                        : Mono.error(new CredencialesInvalidasException(MENSAJE_CREDENCIALES)));
    }
}

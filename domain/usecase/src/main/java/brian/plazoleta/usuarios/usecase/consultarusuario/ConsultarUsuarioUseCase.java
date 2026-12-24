package brian.plazoleta.usuarios.usecase.consultarusuario;

import brian.plazoleta.usuarios.model.exception.DatosInvalidosException;
import brian.plazoleta.usuarios.model.exception.UsuarioNoEncontradoException;
import brian.plazoleta.usuarios.model.usuario.Usuario;
import brian.plazoleta.usuarios.model.usuario.gateways.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class ConsultarUsuarioUseCase {

    private final UsuarioRepository usuarioRepository;

    public Mono<Usuario> consultar(Long id) {
        if (id == null || id <= 0) {
            return Mono.error(new DatosInvalidosException("El id del usuario debe ser un número positivo"));
        }
        return usuarioRepository.buscarPorId(id)
                .switchIfEmpty(Mono.error(() ->
                        new UsuarioNoEncontradoException("No existe un usuario con el id " + id)));
    }
}

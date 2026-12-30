package brian.plazoleta.usuarios.model.usuario.gateways;

import brian.plazoleta.usuarios.model.usuario.Correo;
import brian.plazoleta.usuarios.model.usuario.DocumentoIdentidad;
import brian.plazoleta.usuarios.model.usuario.Usuario;
import reactor.core.publisher.Mono;

public interface UsuarioRepository {

    Mono<Usuario> guardar(Usuario usuario);

    Mono<Usuario> buscarPorId(Long id);

    Mono<Usuario> buscarPorCorreo(Correo correo);

    Mono<Boolean> existePorDocumento(DocumentoIdentidad documentoIdentidad);

    Mono<Boolean> existePorCorreo(Correo correo);
}

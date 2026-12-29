package brian.plazoleta.usuarios.model.autenticacion.gateways;

import brian.plazoleta.usuarios.model.autenticacion.TokenAcceso;
import brian.plazoleta.usuarios.model.usuario.Usuario;
import reactor.core.publisher.Mono;

public interface GeneradorToken {

    Mono<TokenAcceso> generar(Usuario usuario);
}

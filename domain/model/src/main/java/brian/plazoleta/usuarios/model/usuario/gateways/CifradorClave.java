package brian.plazoleta.usuarios.model.usuario.gateways;

import reactor.core.publisher.Mono;

public interface CifradorClave {

    Mono<String> cifrar(String claveEnClaro);

    Mono<Boolean> coincide(String claveEnClaro, String claveCifrada);
}

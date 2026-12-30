package brian.plazoleta.usuarios.security;

import brian.plazoleta.usuarios.model.usuario.gateways.CifradorClave;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Component
public class CifradorClaveAdapter implements CifradorClave {

    private final PasswordEncoder passwordEncoder;

    public CifradorClaveAdapter() {
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    @Override
    public Mono<String> cifrar(String claveEnClaro) {
        return Mono.fromCallable(() -> passwordEncoder.encode(claveEnClaro))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<Boolean> coincide(String claveEnClaro, String claveCifrada) {
        return Mono.fromCallable(() -> passwordEncoder.matches(claveEnClaro, claveCifrada))
                .subscribeOn(Schedulers.boundedElastic());
    }
}

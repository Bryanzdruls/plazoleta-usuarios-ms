package brian.plazoleta.usuarios.security;

import brian.plazoleta.usuarios.model.autenticacion.TokenAcceso;
import brian.plazoleta.usuarios.model.autenticacion.gateways.GeneradorToken;
import brian.plazoleta.usuarios.model.usuario.Usuario;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.List;

@Component
public class GeneradorTokenAdapter implements GeneradorToken {

    private final byte[] secreto;
    private final String emisor;
    private final Duration vigencia;
    private final Clock reloj;

    public GeneradorTokenAdapter(@Value("${jwt.secret}") String secreto,
                                 @Value("${jwt.issuer}") String emisor,
                                 @Value("${jwt.expiration-minutes}") long minutosDeVigencia) {
        this.secreto = Base64.getDecoder().decode(secreto);
        this.emisor = emisor;
        this.vigencia = Duration.ofMinutes(minutosDeVigencia);
        this.reloj = Clock.systemUTC();
    }

    @Override
    public Mono<TokenAcceso> generar(Usuario usuario) {
        return Mono.fromCallable(() -> firmar(usuario));
    }

    private TokenAcceso firmar(Usuario usuario) throws JOSEException {
        Instant ahora = reloj.instant();
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .issuer(emisor)
                .subject(String.valueOf(usuario.getId()))
                .claim("roles", List.of(usuario.getRol().name()))
                .issueTime(Date.from(ahora))
                .expirationTime(Date.from(ahora.plus(vigencia)))
                .build();
        SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
        jwt.sign(new MACSigner(secreto));
        return new TokenAcceso(jwt.serialize(), vigencia.toSeconds());
    }
}

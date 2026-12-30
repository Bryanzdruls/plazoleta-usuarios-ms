package brian.plazoleta.usuarios.security;

import brian.plazoleta.usuarios.model.usuario.Celular;
import brian.plazoleta.usuarios.model.usuario.Correo;
import brian.plazoleta.usuarios.model.usuario.DocumentoIdentidad;
import brian.plazoleta.usuarios.model.usuario.Rol;
import brian.plazoleta.usuarios.model.usuario.Usuario;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.Test;

import java.text.ParseException;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Base64;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GeneradorTokenAdapterTest {

    private static final String SECRETO = "cGxhem9sZXRhLXVzdWFyaW9zLWNsYXZlLWRlLXBydWViYXMtMDAwMQ==";
    private static final String OTRO_SECRETO = "b3Ryby1zZWNyZXRvLWRlLXBydWViYXMtcGFyYS1maXJtYXItMDAwMg==";
    private static final String EMISOR = "plazoleta-usuarios";

    private final GeneradorTokenAdapter adapter = new GeneradorTokenAdapter(SECRETO, EMISOR, 60);

    @Test
    void generaUnTokenConElContratoQueEsperanLosServicios() throws ParseException {
        Instant antes = Instant.now().minusSeconds(1);

        var token = adapter.generar(usuario(7L, Rol.PROPIETARIO)).block();

        SignedJWT jwt = SignedJWT.parse(token.valor());
        JWTClaimsSet claims = jwt.getJWTClaimsSet();
        assertEquals(JWSAlgorithm.HS256, jwt.getHeader().getAlgorithm());
        assertEquals(EMISOR, claims.getIssuer());
        assertEquals("7", claims.getSubject());
        assertEquals(List.of("PROPIETARIO"), claims.getStringListClaim("roles"));
        assertEquals(3600, token.expiraEnSegundos());
        Instant emitido = claims.getIssueTime().toInstant();
        assertFalse(emitido.isBefore(antes.minusSeconds(1)));
        assertEquals(Duration.ofMinutes(60),
                Duration.between(emitido, claims.getExpirationTime().toInstant()));
    }

    @Test
    void firmaElTokenConElSecretoConfigurado() throws ParseException, JOSEException {
        SignedJWT jwt = SignedJWT.parse(adapter.generar(usuario(1L, Rol.ADMINISTRADOR)).block().valor());

        assertTrue(jwt.verify(new MACVerifier(Base64.getDecoder().decode(SECRETO))));
        assertFalse(jwt.verify(new MACVerifier(Base64.getDecoder().decode(OTRO_SECRETO))));
    }

    @Test
    void noIncluyeDatosSensiblesDelUsuario() throws ParseException {
        JWTClaimsSet claims = SignedJWT.parse(adapter.generar(usuario(7L, Rol.CLIENTE)).block().valor())
                .getJWTClaimsSet();

        assertNull(claims.getClaim("clave"));
        assertNull(claims.getClaim("correo"));
        assertNull(claims.getClaim("documentoIdentidad"));
        assertEquals(List.of("CLIENTE"), claims.getStringListClaim("roles"));
    }

    @Test
    void respetaLaVigenciaConfigurada() {
        GeneradorTokenAdapter corto = new GeneradorTokenAdapter(SECRETO, EMISOR, 5);

        assertEquals(300, corto.generar(usuario(7L, Rol.EMPLEADO)).block().expiraEnSegundos());
    }

    private Usuario usuario(Long id, Rol rol) {
        return Usuario.builder()
                .id(id)
                .nombre("Ana")
                .apellido("Gómez")
                .documentoIdentidad(new DocumentoIdentidad("1020304050"))
                .celular(new Celular("+573005698325"))
                .fechaNacimiento(LocalDate.of(1990, 5, 20))
                .correo(new Correo("ana.gomez@correo.com"))
                .clave("claveCifrada")
                .rol(rol)
                .build();
    }
}

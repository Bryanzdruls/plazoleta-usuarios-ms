package brian.plazoleta.usuarios.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CifradorClaveAdapterTest {

    private static final String CLAVE = "Clave123*";

    private final CifradorClaveAdapter adapter = new CifradorClaveAdapter();
    private final BCryptPasswordEncoder verificador = new BCryptPasswordEncoder();

    @Test
    void cifraLaClaveConBcrypt() {
        StepVerifier.create(adapter.cifrar(CLAVE))
                .assertNext(hash -> {
                    assertNotEquals(CLAVE, hash);
                    assertEquals(60, hash.length());
                    assertTrue(hash.startsWith("$2"));
                    assertTrue(verificador.matches(CLAVE, hash));
                })
                .verifyComplete();
    }

    @Test
    void reconoceLaClaveQueCorrespondeAlHash() {
        String hash = verificador.encode(CLAVE);

        StepVerifier.create(adapter.coincide(CLAVE, hash))
                .expectNext(true)
                .verifyComplete();
    }

    @Test
    void rechazaUnaClaveQueNoCorrespondeAlHash() {
        String hash = verificador.encode(CLAVE);

        StepVerifier.create(adapter.coincide("OtraClave456*", hash))
                .expectNext(false)
                .verifyComplete();
    }

    @Test
    void generaUnHashDistintoCadaVez() {
        String primero = adapter.cifrar(CLAVE).block();
        String segundo = adapter.cifrar(CLAVE).block();

        assertNotEquals(primero, segundo);
        assertTrue(verificador.matches(CLAVE, primero));
        assertTrue(verificador.matches(CLAVE, segundo));
    }
}

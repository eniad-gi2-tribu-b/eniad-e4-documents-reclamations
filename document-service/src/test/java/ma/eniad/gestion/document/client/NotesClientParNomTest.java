package ma.eniad.gestion.document.client;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import ma.eniad.gestion.document.web.error.PvIntrouvableException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/**
 * Sans adresse, Feign trouve notes-service par son nom. Un annuaire simple de Spring Cloud remplace
 * Eureka : le vrai serveur Eureka n'est pas testé ici.
 */
@SpringBootTest(properties = {"eniad.clients.mode=feign", "eniad.clients.notes.url="})
@ActiveProfiles("local")
class NotesClientParNomTest {

    private static HttpServer serveur;

    @Autowired
    private NotesClient notes;

    @DynamicPropertySource
    static void inscrire(DynamicPropertyRegistry registre) throws IOException {
        serveur = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        serveur.createContext("/", echange -> {
            echange.sendResponseHeaders(404, -1);
            echange.close();
        });
        serveur.start();
        String adresse = "http://127.0.0.1:" + serveur.getAddress().getPort();
        registre.add("spring.cloud.discovery.client.simple.instances.notes-service[0].uri", () -> adresse);
    }

    @AfterAll
    static void arreter() {
        serveur.stop(0);
    }

    @Test
    void trouveNotesServiceParSonNom() {
        // Le 404 vient du faux serveur : s'il n'était pas trouvé, ce serait NotesServiceIndisponibleException.
        assertThatThrownBy(() -> notes.deliberation(7L)).isInstanceOf(PvIntrouvableException.class);
    }
}

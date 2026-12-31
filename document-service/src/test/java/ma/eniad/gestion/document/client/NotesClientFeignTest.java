package ma.eniad.gestion.document.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import ma.eniad.gestion.document.pv.NoteElement;
import ma.eniad.gestion.document.pv.PvData;
import ma.eniad.gestion.document.pv.StatutPv;
import ma.eniad.gestion.document.web.error.NotesServiceIndisponibleException;
import ma.eniad.gestion.document.web.error.PvIntrouvableException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** Le vrai client Feign, face à un faux notes-service (serveur HTTP du JDK). */
@SpringBootTest(properties = {
    "eniad.clients.mode=feign",
    "spring.cloud.openfeign.client.config.notes-service.read-timeout=500"})
@ActiveProfiles("local")
class NotesClientFeignTest {

    private static final String EXEMPLE = lireExemple();
    private static final HttpServer SERVEUR = demarrer();
    private static final ExecutorService FILS = Executors.newCachedThreadPool();

    private static volatile int statut;
    private static volatile String corps;
    private static volatile long attenteMs;
    private static volatile String requeteRecue;

    @Autowired
    private NotesClient notes;

    private static String lireExemple() {
        try (InputStream flux = NotesClientFeignTest.class
                .getResourceAsStream("/notes-service/deliberation-exemple-provisoire.json")) {
            return new String(flux.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static HttpServer demarrer() {
        try {
            return HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    @DynamicPropertySource
    static void adresse(DynamicPropertyRegistry registre) {
        SERVEUR.setExecutor(FILS);
        SERVEUR.createContext("/", echange -> {
            requeteRecue = echange.getRequestMethod() + " " + echange.getRequestURI();
            try {
                Thread.sleep(attenteMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            byte[] octets = corps.getBytes(StandardCharsets.UTF_8);
            echange.getResponseHeaders().add("Content-Type", "application/json");
            echange.sendResponseHeaders(statut, octets.length == 0 ? -1 : octets.length);
            if (octets.length > 0) {
                echange.getResponseBody().write(octets);
            }
            echange.close();
        });
        SERVEUR.start();
        registre.add("eniad.clients.notes.url", () -> "http://127.0.0.1:" + SERVEUR.getAddress().getPort());
    }

    @AfterAll
    static void arreter() {
        SERVEUR.stop(0);
        FILS.shutdownNow();
    }

    @BeforeEach
    void reponseParDefaut() {
        attenteMs = 0;
        repondre(200, EXEMPLE);
    }

    private static void repondre(int nouveauStatut, String nouveauCorps) {
        statut = nouveauStatut;
        corps = nouveauCorps;
    }

    @Test
    void litLExempleDeNotesServiceCompleteParLAnnee() {
        // L'année manque dans l'exemple reçu : elle est ajoutée ici en attendant la réponse de notes-service.
        repondre(200, EXEMPLE.replaceFirst("\\{", "{ \"anneeUniversitaire\": \"2025-2026\","));

        PvData pv = notes.deliberation(7L);

        assertThat(notes).isInstanceOf(NotesClientFeign.class);
        assertThat(requeteRecue).isEqualTo("GET /api/pv/7/deliberation");
        assertThat(pv.pvId()).isEqualTo(7L);
        assertThat(pv.statut()).isEqualTo(StatutPv.PROVISOIRE);
        assertThat(pv.lignes()).singleElement().satisfies(l -> {
            assertThat(l.numero()).isEqualTo("200101");
            assertThat(l.moyenne()).isEqualByComparingTo("11.38");
            assertThat(l.resultat()).isEqualTo("VALIDE");
            assertThat(l.notes()).extracting(NoteElement::elementCode).containsExactly("AIIR2105", "AIIR2505");
            assertThat(l.notes().get(1).valeur()).isEqualByComparingTo("7.00");
        });
    }

    @Test
    void lExempleActuelEstRefuseCarLAnneeManque() {
        assertThatThrownBy(() -> notes.deliberation(7L))
                .isInstanceOf(NotesServiceIndisponibleException.class)
                .hasMessageContaining("anneeUniversitaire");
    }

    @Test
    void pvInconnuDonnePvIntrouvable() {
        repondre(404, "{}");
        assertThatThrownBy(() -> notes.deliberation(7L)).isInstanceOf(PvIntrouvableException.class);
    }

    @Test
    void erreurDuServiceDonneIndisponible() {
        repondre(500, "{}");
        assertThatThrownBy(() -> notes.deliberation(7L)).isInstanceOf(NotesServiceIndisponibleException.class);
    }

    @Test
    void reponseTropLenteDonneIndisponible() {
        attenteMs = 2000;
        assertThatThrownBy(() -> notes.deliberation(7L)).isInstanceOf(NotesServiceIndisponibleException.class);
    }

    @Test
    void jsonIllisibleDonneIndisponible() {
        repondre(200, "pas du json");
        assertThatThrownBy(() -> notes.deliberation(7L)).isInstanceOf(NotesServiceIndisponibleException.class);
    }

    @Test
    void reponseVideDonneIndisponible() {
        repondre(200, "");
        assertThatThrownBy(() -> notes.deliberation(7L)).isInstanceOf(NotesServiceIndisponibleException.class);
    }
}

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
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import ma.eniad.gestion.document.pv.ElementPv;
import ma.eniad.gestion.document.pv.NoteElement;
import ma.eniad.gestion.document.pv.PvData;
import ma.eniad.gestion.document.pv.StatutPv;
import ma.eniad.gestion.document.web.error.AccesRefuseException;
import ma.eniad.gestion.document.web.error.JetonRefuseException;
import ma.eniad.gestion.document.web.error.NotesServiceIndisponibleException;
import ma.eniad.gestion.document.web.error.PvIntrouvableException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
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
    private static volatile int statutPv;
    private static volatile String corpsPv;
    private static final List<String> REQUETES = new CopyOnWriteArrayList<>();
    private static final List<String> JETONS = new CopyOnWriteArrayList<>();

    @Autowired
    private NotesClient notes;

    private static String lireExemple() {
        try (InputStream flux = NotesClientFeignTest.class
                .getResourceAsStream("/notes-service/deliberation-exemple.json")) {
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
            REQUETES.add(echange.getRequestMethod() + " " + echange.getRequestURI());
            JETONS.add(String.valueOf(echange.getRequestHeaders().getFirst("Authorization")));
            boolean deliberation = echange.getRequestURI().getPath().endsWith("/deliberation");
            try {
                Thread.sleep(attenteMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            byte[] octets = (deliberation ? corps : corpsPv).getBytes(StandardCharsets.UTF_8);
            echange.getResponseHeaders().add("Content-Type", "application/json");
            echange.sendResponseHeaders(deliberation ? statut : statutPv, octets.length == 0 ? -1 : octets.length);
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
        statutPv = 200;
        corpsPv = "{\"id\": 1, \"dateEdition\": \"2026-06-24T09:30:00Z\"}";
        REQUETES.clear();
        JETONS.clear();
    }

    @AfterEach
    void deconnecter() {
        SecurityContextHolder.clearContext();
    }

    private static void repondre(int nouveauStatut, String nouveauCorps) {
        statut = nouveauStatut;
        corps = nouveauCorps;
    }

    @Test
    void litLExempleDeNotesService() {
        PvData pv = notes.deliberation(1L);

        assertThat(notes).isInstanceOf(NotesClientFeign.class);
        assertThat(REQUETES).containsExactly("GET /api/pv/1/deliberation", "GET /api/pv/1");
        assertThat(pv.pvId()).isEqualTo(1L);
        assertThat(pv.numeroPv()).isEqualTo("1");
        assertThat(pv.statut()).isEqualTo(StatutPv.PROVISOIRE);
        assertThat(pv.anneeUniversitaire()).isEqualTo("2025-2026");
        assertThat(pv.filiere()).isEqualTo("GI");
        assertThat(pv.semestre()).isEqualTo("S2");
        assertThat(pv.objet()).isEqualTo("AIIR2005");
        assertThat(pv.session()).isEqualTo("1");
        assertThat(pv.dateEdition()).isEqualTo(LocalDate.of(2026, 6, 24));
        assertThat(pv.elements()).containsExactly(new ElementPv("AIIR2105", "ADM SYS"),
                new ElementPv("AIIR2505", "RECH OPER"));
        assertThat(pv.lignes()).singleElement().satisfies(l -> {
            assertThat(l.numero()).isEqualTo("123456");
            assertThat(l.moyenne()).isEqualByComparingTo("11.38");
            assertThat(l.resultat()).isEqualTo("VALIDE");
            assertThat(l.mention()).isNull();
            assertThat(l.notes()).extracting(NoteElement::elementCode).containsExactly("AIIR2105", "AIIR2505");
            assertThat(l.notes().get(1).valeur()).isEqualByComparingTo("7.00");
        });
        assertThat(pv.decisions()).singleElement().satisfies(d -> {
            assertThat(d.numero()).isEqualTo("123477");
            assertThat(d.decision()).isEqualTo("NON_VALIDE");
        });
    }

    @Test
    void transmetLeJetonDeLUtilisateurAuxDeuxAppels() {
        Jwt jwt = Jwt.withTokenValue("jeton-de-test").header("alg", "none").subject("scolarite01").build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt));

        notes.deliberation(1L);

        assertThat(JETONS).containsExactly("Bearer jeton-de-test", "Bearer jeton-de-test");
    }

    @Test
    void sansUtilisateurAucunJetonNEstEnvoye() {
        notes.deliberation(1L);
        assertThat(JETONS).containsExactly("null", "null");
    }

    @Test
    void jetonRefuseParNotesService() {
        repondre(401, "{}");
        assertThatThrownBy(() -> notes.deliberation(7L)).isInstanceOf(JetonRefuseException.class);
    }

    @Test
    void roleInsuffisantPourNotesService() {
        repondre(403, "{}");
        assertThatThrownBy(() -> notes.deliberation(7L)).isInstanceOf(AccesRefuseException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{\"dateEdition\": null}", "{\"dateEdition\": \"\"}"})
    void accepteUneDateDEditionVide(String corpsSansDate) {
        corpsPv = corpsSansDate;
        assertThat(notes.deliberation(1L).dateEdition()).isNull();
    }

    @Test
    void panneSurLeSecondAppelDonneIndisponible() {
        statutPv = 500;
        assertThatThrownBy(() -> notes.deliberation(7L)).isInstanceOf(NotesServiceIndisponibleException.class);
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

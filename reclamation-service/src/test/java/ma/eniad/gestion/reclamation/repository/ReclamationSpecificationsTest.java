package ma.eniad.gestion.reclamation.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import ma.eniad.gestion.reclamation.domain.Reclamation;
import ma.eniad.gestion.reclamation.domain.Statut;
import ma.eniad.gestion.reclamation.service.ReclamationSpecifications;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.util.ReflectionTestUtils;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("local")
class ReclamationSpecificationsTest {

    private static final Instant MAINTENANT = Instant.parse("2026-12-24T10:00:00Z");
    // PV réservés à ce test : les comptages ignorent les autres lignes éventuelles de la base locale
    private static final long PV_A = 9101L;
    private static final long PV_B = 9102L;

    @Autowired
    private ReclamationRepository repository;

    @BeforeEach
    void donnees() {
        // PV_A, enseignant ens042, limite de réponse dépassée => en retard
        enregistrer("123456", PV_A, "AIIR2505", "ens042", Statut.DEPOSEE, MAINTENANT.minus(1, ChronoUnit.DAYS));
        // PV_A, enseignant ens042, EN_COURS, limite dans le futur
        enregistrer("123456", PV_A, "AIIR2105", "ens042", Statut.EN_COURS, MAINTENANT.plus(3, ChronoUnit.DAYS));
        // PV_B, autre enseignant, ACCEPTEE même si la limite est passée => jamais "en retard"
        enregistrer("654321", PV_B, "AIIR2005", "ens017", Statut.ACCEPTEE, MAINTENANT.minus(2, ChronoUnit.DAYS));
    }

    private void enregistrer(String etudiant, long pvId, String element, String enseignant,
                             Statut statut, Instant limiteReponse) {
        Instant depot = MAINTENANT.minus(10, ChronoUnit.DAYS);
        Reclamation r = new Reclamation(etudiant, pvId, element, new BigDecimal("9.50"),
                "Je demande la vérification de ma note.", null, enseignant, depot, limiteReponse);
        ReflectionTestUtils.setField(r, "statut", statut);
        repository.saveAndFlush(r);
    }

    private long compter(Long pvId, Statut statut, String element, String enseignant, Instant enRetardA) {
        var spec = ReclamationSpecifications.filtrer(pvId, statut, element, enseignant, enRetardA);
        return repository.findAll(spec, PageRequest.of(0, 1000)).getContent().stream()
                .filter(r -> r.getPvId() == PV_A || r.getPvId() == PV_B)
                .count();
    }

    @Test
    void sansFiltreRenvoieTout() {
        assertThat(compter(null, null, null, null, null)).isEqualTo(3);
    }

    @Test
    void filtreParPv() {
        assertThat(compter(PV_A, null, null, null, null)).isEqualTo(2);
    }

    @Test
    void filtreParStatut() {
        assertThat(compter(null, Statut.EN_COURS, null, null, null)).isEqualTo(1);
    }

    @Test
    void filtreParElement() {
        assertThat(compter(null, null, "AIIR2005", null, null)).isEqualTo(1);
    }

    @Test
    void unEnseignantNeVoitQueSesReclamations() {
        assertThat(compter(null, null, null, "ens042", null)).isEqualTo(2);
        assertThat(compter(null, null, null, "ens017", null)).isEqualTo(1);
    }

    @Test
    void enRetardGardeLesReclamationsOuvertesDontLaLimiteEstPassee() {
        assertThat(compter(null, null, null, null, MAINTENANT)).isEqualTo(1);
    }

    @Test
    void lesFiltresSeCombinent() {
        assertThat(compter(PV_A, Statut.DEPOSEE, "AIIR2505", "ens042", MAINTENANT)).isEqualTo(1);
        assertThat(compter(PV_B, Statut.DEPOSEE, null, null, null)).isEqualTo(0);
    }
}
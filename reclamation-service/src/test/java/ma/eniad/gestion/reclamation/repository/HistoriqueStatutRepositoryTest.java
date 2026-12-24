package ma.eniad.gestion.reclamation.repository;

import ma.eniad.gestion.reclamation.domain.HistoriqueStatut;
import ma.eniad.gestion.reclamation.domain.Reclamation;
import ma.eniad.gestion.reclamation.domain.Statut;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("local")
class HistoriqueStatutRepositoryTest {

    private static final Instant DEPOT = Instant.parse("2026-12-21T09:05:00Z");

    @Autowired
    private ReclamationRepository reclamations;

    @Autowired
    private HistoriqueStatutRepository historique;

    private Reclamation uneReclamation(String etudiant, String element) {
        return reclamations.saveAndFlush(new Reclamation(etudiant, 1L, element, new BigDecimal("9.50"),
                "Je demande la vérification de ma note.", null, "ens042",
                DEPOT, DEPOT.plus(5, ChronoUnit.DAYS)));
    }

    @Test
    void enregistreLaPremiereLigneSansAncienStatut() {
        Reclamation r = uneReclamation("123456", "AIIR2505");

        HistoriqueStatut ligne = historique.saveAndFlush(
                new HistoriqueStatut(r.getId(), null, Statut.DEPOSEE, "123456", DEPOT));

        assertThat(ligne.getId()).isNotNull();
        assertThat(historique.findById(ligne.getId())).get()
                .satisfies(h -> {
                    assertThat(h.getAncienStatut()).isNull();
                    assertThat(h.getNouveauStatut()).isEqualTo(Statut.DEPOSEE);
                    assertThat(h.getAuteur()).isEqualTo("123456");
                });
    }

    @Test
    void listeLHistoriqueDansLOrdreChronologique() {
        Reclamation r = uneReclamation("123456", "AIIR2505");
        // enregistré volontairement dans le désordre
        historique.saveAndFlush(new HistoriqueStatut(r.getId(), Statut.DEPOSEE, Statut.EN_COURS,
                "ens042", DEPOT.plus(1, ChronoUnit.DAYS)));
        historique.saveAndFlush(new HistoriqueStatut(r.getId(), null, Statut.DEPOSEE, "123456", DEPOT));

        List<HistoriqueStatut> lignes = historique.findByReclamationIdOrderByDateAsc(r.getId());

        assertThat(lignes).extracting(HistoriqueStatut::getNouveauStatut)
                .containsExactly(Statut.DEPOSEE, Statut.EN_COURS);
    }

    @Test
    void neListeQueLHistoriqueDeLaReclamationDemandee() {
        Reclamation r1 = uneReclamation("123456", "AIIR2505");
        Reclamation r2 = uneReclamation("654321", "AIIR2505");
        historique.saveAndFlush(new HistoriqueStatut(r1.getId(), null, Statut.DEPOSEE, "123456", DEPOT));
        historique.saveAndFlush(new HistoriqueStatut(r2.getId(), null, Statut.DEPOSEE, "654321", DEPOT));

        assertThat(historique.findByReclamationIdOrderByDateAsc(r1.getId())).hasSize(1);
    }

    @Test
    void refuseUneLigneSansReclamationExistante() {
        assertThatThrownBy(() -> historique.saveAndFlush(
                new HistoriqueStatut(999_999L, null, Statut.DEPOSEE, "123456", DEPOT)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
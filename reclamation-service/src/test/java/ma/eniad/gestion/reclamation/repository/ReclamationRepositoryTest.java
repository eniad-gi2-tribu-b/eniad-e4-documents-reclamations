package ma.eniad.gestion.reclamation.repository;

import ma.eniad.gestion.reclamation.domain.Reclamation;
import ma.eniad.gestion.reclamation.domain.Statut;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("local")
class ReclamationRepositoryTest {

    @Autowired
    private ReclamationRepository repository;

    private Reclamation uneReclamation(String etudiant, String element) {
        Instant depot = Instant.parse("2026-12-21T09:05:00Z");
        return new Reclamation(etudiant, 1L, element, new BigDecimal("9.50"),
                "Je demande la vérification de ma note.", null, "ens042",
                depot, depot.plus(5, ChronoUnit.DAYS));
    }

    @Test
    void enregistre_une_reclamation_au_statut_deposee() {
        Reclamation enregistree = repository.saveAndFlush(uneReclamation("123456", "AIIR2505"));

        assertThat(enregistree.getId()).isNotNull();
        assertThat(enregistree.getStatut()).isEqualTo(Statut.DEPOSEE);
        assertThat(repository.findById(enregistree.getId())).isPresent();
    }

    @Test
    void refuse_une_seconde_reclamation_pour_le_meme_element() {
        repository.saveAndFlush(uneReclamation("123456", "AIIR2505"));

        assertThatThrownBy(() -> repository.saveAndFlush(uneReclamation("123456", "AIIR2505")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void detecte_une_reclamation_deja_deposee() {
        repository.saveAndFlush(uneReclamation("123456", "AIIR2505"));

        assertThat(repository.existsByEtudiantNumeroAndPvIdAndElementCode("123456", 1L, "AIIR2505")).isTrue();
        assertThat(repository.existsByEtudiantNumeroAndPvIdAndElementCode("123456", 1L, "AIIR2105")).isFalse();
    }

    @Test
    void liste_seulement_les_reclamations_d_un_etudiant() {
        repository.saveAndFlush(uneReclamation("123456", "AIIR2505"));
        repository.saveAndFlush(uneReclamation("123456", "AIIR2105"));
        repository.saveAndFlush(uneReclamation("654321", "AIIR2505"));

        Page<Reclamation> page = repository.findByEtudiantNumero("123456", PageRequest.of(0, 20));

        assertThat(page.getTotalElements()).isEqualTo(2);
    }
}
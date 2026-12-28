package ma.eniad.gestion.reclamation.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import ma.eniad.gestion.reclamation.config.UtilisateurCourantProvisoire;
import ma.eniad.gestion.reclamation.domain.FenetreReclamation;
import ma.eniad.gestion.reclamation.domain.HistoriqueStatut;
import ma.eniad.gestion.reclamation.domain.Reclamation;
import ma.eniad.gestion.reclamation.domain.Statut;
import ma.eniad.gestion.reclamation.repository.FenetreReclamationRepository;
import ma.eniad.gestion.reclamation.repository.HistoriqueStatutRepository;
import ma.eniad.gestion.reclamation.repository.ReclamationRepository;
import ma.eniad.gestion.reclamation.web.error.AccesRefuseException;
import ma.eniad.gestion.reclamation.web.error.FenetreIntrouvableException;
import ma.eniad.gestion.reclamation.web.error.ReclamationIntrouvableException;
import ma.eniad.gestion.reclamation.web.error.TriInvalideException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.util.ReflectionTestUtils;

class ReclamationConsultationServiceTest {

    private static final Instant MAINTENANT = Instant.parse("2026-12-24T10:00:00Z");
    private static final Pageable PAGE = PageRequest.of(0, 20);

    private ReclamationRepository reclamations;
    private HistoriqueStatutRepository historique;
    private FenetreReclamationRepository fenetres;
    private Reclamation reclamation;

    @BeforeEach
    void preparer() {
        reclamations = mock(ReclamationRepository.class);
        historique = mock(HistoriqueStatutRepository.class);
        fenetres = mock(FenetreReclamationRepository.class);

        Instant depot = MAINTENANT.minus(1, ChronoUnit.DAYS);
        reclamation = new Reclamation("123456", 1L, "AIIR2505", new BigDecimal("9.50"),
                "Je demande la vérification de ma note.", null, "ens042", depot, depot.plus(5, ChronoUnit.DAYS));
        ReflectionTestUtils.setField(reclamation, "id", 15L);
    }

    /** Le service vu par un utilisateur donné (valeurs par défaut du provisoire, hors requête HTTP). */
    private ReclamationConsultationService service(String numero, String matricule, String roles) {
        var utilisateur = new UtilisateurCourantProvisoire(numero, matricule, "", roles);
        return new ReclamationConsultationService(reclamations, historique, fenetres, utilisateur,
                Clock.fixed(MAINTENANT, ZoneOffset.UTC));
    }

    // ----- /moi -----

    @Test
    void unEtudiantVoitSesReclamations() {
        when(reclamations.findByEtudiantNumero("123456", PAGE))
                .thenReturn(new PageImpl<>(List.of(reclamation), PAGE, 1));

        var page = service("123456", "", "ETUDIANT").mesReclamations(PAGE);

        assertThat(page.totalElements()).isEqualTo(1);
        assertThat(page.content().get(0).id()).isEqualTo(15L);
        verify(reclamations).findByEtudiantNumero("123456", PAGE);
    }

    @Test
    void unEnseignantNePeutPasConsulterMoi() {
        assertThatThrownBy(() -> service("", "ens042", "ENSEIGNANT").mesReclamations(PAGE))
                .isInstanceOf(AccesRefuseException.class);
    }

    // ----- /{id} -----

    @Test
    void detailIntrouvable() {
        when(reclamations.findById(15L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service("123456", "", "ETUDIANT").detail(15L))
                .isInstanceOf(ReclamationIntrouvableException.class);
    }

    @Test
    void lEtudiantConcerneVoitLeDetailAvecSonHistorique() {
        when(reclamations.findById(15L)).thenReturn(Optional.of(reclamation));
        when(historique.findByReclamationIdOrderByDateAsc(15L)).thenReturn(List.of(
                new HistoriqueStatut(15L, null, Statut.DEPOSEE, "123456", reclamation.getDateDepot())));

        var detail = service("123456", "", "ETUDIANT").detail(15L);

        assertThat(detail.id()).isEqualTo(15L);
        assertThat(detail.historique()).hasSize(1);
        assertThat(detail.historique().get(0).nouveauStatut()).isEqualTo(Statut.DEPOSEE);
    }

    @Test
    void unAutreEtudiantNeVoitPasLeDetail() {
        when(reclamations.findById(15L)).thenReturn(Optional.of(reclamation));
        assertThatThrownBy(() -> service("654321", "", "ETUDIANT").detail(15L))
                .isInstanceOf(AccesRefuseException.class);
    }

    @Test
    void lEnseignantDestinataireVoitLeDetail() {
        when(reclamations.findById(15L)).thenReturn(Optional.of(reclamation));
        assertThat(service("", "ens042", "ENSEIGNANT").detail(15L).id()).isEqualTo(15L);
    }

    @Test
    void unAutreEnseignantNeVoitPasLeDetail() {
        when(reclamations.findById(15L)).thenReturn(Optional.of(reclamation));
        assertThatThrownBy(() -> service("", "ens017", "ENSEIGNANT").detail(15L))
                .isInstanceOf(AccesRefuseException.class);
    }

    @Test
    void laScolariteVoitTousLesDetails() {
        when(reclamations.findById(15L)).thenReturn(Optional.of(reclamation));
        assertThat(service("", "", "SCOLARITE").detail(15L).id()).isEqualTo(15L);
    }

    // ----- liste -----

    @SuppressWarnings("unchecked")
    private void listeVide() {
        Page<Reclamation> vide = new PageImpl<>(List.of(), PAGE, 0);
        when(reclamations.findAll(any(Specification.class), any(Pageable.class))).thenReturn(vide);
    }

    @Test
    void unEtudiantNePeutPasListerLesReclamations() {
        assertThatThrownBy(() -> service("123456", "", "ETUDIANT").lister(null, null, null, null, PAGE))
                .isInstanceOf(AccesRefuseException.class);
    }

    @Test
    void unEnseignantSansMatriculeEstRefuse() {
        assertThatThrownBy(() -> service("", "", "ENSEIGNANT").lister(null, null, null, null, PAGE))
                .isInstanceOf(AccesRefuseException.class);
    }

    @Test
    @SuppressWarnings("unchecked")
    void lesEnseignantsEtLePersonnelPeuventLister() {
        listeVide();
        assertThat(service("", "ens042", "ENSEIGNANT").lister(1L, Statut.EN_COURS, "AIIR2505", true, PAGE)
                .totalElements()).isZero();
        assertThat(service("", "", "SCOLARITE").lister(null, null, null, null, PAGE).totalElements()).isZero();
        assertThat(service("", "ens042", "ENSEIGNANT,COORDONNATEUR").lister(null, null, null, null, PAGE)
                .totalElements()).isZero();
        verify(reclamations, times(3)).findAll(any(Specification.class), any(Pageable.class));
    }

    // ----- fenêtre -----

    @Test
    void fenetreIntrouvable() {
        when(fenetres.findById(1L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service("123456", "", "ETUDIANT").fenetre(1L))
                .isInstanceOf(FenetreIntrouvableException.class);
    }

    @Test
    void fenetreRenvoieLesDatesEtLeStatutDuPv() {
        when(fenetres.findById(1L)).thenReturn(Optional.of(new FenetreReclamation(1L, "2025-2026", "S2",
                MAINTENANT.minus(1, ChronoUnit.DAYS), MAINTENANT.plus(1, ChronoUnit.DAYS), "PROVISOIRE")));

        var fenetre = service("123456", "", "ETUDIANT").fenetre(1L);

        assertThat(fenetre.pvId()).isEqualTo(1L);
        assertThat(fenetre.semestreCode()).isEqualTo("S2");
        assertThat(fenetre.statutPv()).isEqualTo("PROVISOIRE");
        assertThat(fenetre.dateLimite()).isEqualTo(MAINTENANT.plus(1, ChronoUnit.DAYS));
    }


    @Test
    void leCoordonnateurSeulNePeutPasEncoreLister() {
        assertThatThrownBy(() -> service("", "", "COORDONNATEUR").lister(null, null, null, null, PAGE)).isInstanceOf(AccesRefuseException.class);
    }
    
    @Test
    void leCoordonnateurSeulNeVoitPasLeDetail() {
        when(reclamations.findById(15L)).thenReturn(Optional.of(reclamation));
        assertThatThrownBy(() -> service("", "", "COORDONNATEUR").detail(15L)).isInstanceOf(AccesRefuseException.class);
    }

    @Test
    void unTriSurUnChampInconnuEstRefuse() {

        Pageable tri = PageRequest.of(0, 20, Sort.by("abc"));
        assertThatThrownBy(() -> service("123456", "", "ETUDIANT").mesReclamations(tri)).isInstanceOf(TriInvalideException.class);
        assertThatThrownBy(() -> service("", "", "SCOLARITE").lister(null, null, null, null, tri)).isInstanceOf(TriInvalideException.class);
    }
}
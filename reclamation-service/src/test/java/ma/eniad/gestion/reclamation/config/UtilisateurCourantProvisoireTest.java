package ma.eniad.gestion.reclamation.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

class UtilisateurCourantProvisoireTest {

    private final UtilisateurCourantProvisoire etudiantParDefaut =
            new UtilisateurCourantProvisoire("123456", "", "", "ETUDIANT");

    @AfterEach
    void nettoyer() {
        RequestContextHolder.resetRequestAttributes();
    }

    private static void appelAvecEntetes(String... nomsEtValeurs) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        for (int i = 0; i < nomsEtValeurs.length; i += 2) {
            request.addHeader(nomsEtValeurs[i], nomsEtValeurs[i + 1]);
        }
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    @Test
    void horsRequeteOnLitLesValeursParDefaut() {
        assertThat(etudiantParDefaut.numeroEtudiant()).contains("123456");
        assertThat(etudiantParDefaut.matricule()).isEmpty();
        assertThat(etudiantParDefaut.filiere()).isEmpty();
        assertThat(etudiantParDefaut.roles()).containsExactly("ETUDIANT");
        assertThat(etudiantParDefaut.estEtudiant()).isTrue();
        assertThat(etudiantParDefaut.estEnseignant()).isFalse();
    }

    @Test
    void lesEntetesRemplacentLesValeursParDefaut() {
        appelAvecEntetes(
                UtilisateurCourantProvisoire.ENTETE_MATRICULE, "M42",
                UtilisateurCourantProvisoire.ENTETE_FILIERE, "GINF",
                UtilisateurCourantProvisoire.ENTETE_ROLES, "enseignant, coordonnateur");

        assertThat(etudiantParDefaut.matricule()).contains("M42");
        assertThat(etudiantParDefaut.filiere()).contains("GINF");
        assertThat(etudiantParDefaut.roles()).containsExactlyInAnyOrder("ENSEIGNANT", "COORDONNATEUR");
        assertThat(etudiantParDefaut.estEnseignant()).isTrue();
        assertThat(etudiantParDefaut.estCoordonnateur()).isTrue();
        assertThat(etudiantParDefaut.estEtudiant()).isFalse();
       
        assertThat(etudiantParDefaut.numeroEtudiant()).contains("123456");
    }

    @Test
    void unEnteteVideEstIgnore() {
        appelAvecEntetes(UtilisateurCourantProvisoire.ENTETE_NUMERO, "  ");
        assertThat(etudiantParDefaut.numeroEtudiant()).contains("123456");
    }

    @Test
    void sansRoleLaListeEstVide() {
        var sansRole = new UtilisateurCourantProvisoire("", "", "", "");
        assertThat(sansRole.roles()).isEmpty();
        assertThat(sansRole.numeroEtudiant()).isEmpty();
    }
}

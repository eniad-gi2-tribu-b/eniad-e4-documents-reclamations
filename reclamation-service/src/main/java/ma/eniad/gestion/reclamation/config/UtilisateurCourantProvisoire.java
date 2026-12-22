package ma.eniad.gestion.reclamation.config;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
@ConditionalOnProperty(name = "eniad.securite.mode", havingValue = "provisoire", matchIfMissing = false)
public class UtilisateurCourantProvisoire implements UtilisateurCourant {

    static final String ENTETE_NUMERO = "X-Test-Numero-Etudiant";
    static final String ENTETE_MATRICULE = "X-Test-Matricule";
    static final String ENTETE_FILIERE = "X-Test-Filiere";
    static final String ENTETE_ROLES = "X-Test-Roles";

    private static final Logger LOG = LoggerFactory.getLogger(UtilisateurCourantProvisoire.class);

    private final String numeroEtudiant;
    private final String matricule;
    private final String filiere;
    private final String roles;

    public UtilisateurCourantProvisoire(
            @Value("${eniad.utilisateur-provisoire.numero-etudiant:123456}") String numeroEtudiant,
            @Value("${eniad.utilisateur-provisoire.matricule:}") String matricule,
            @Value("${eniad.utilisateur-provisoire.filiere:}") String filiere,
            @Value("${eniad.utilisateur-provisoire.roles:ETUDIANT}") String roles) {
        this.numeroEtudiant = numeroEtudiant;
        this.matricule = matricule;
        this.filiere = filiere;
        this.roles = roles;
        LOG.warn("UtilisateurCourant PROVISOIRE actif : le jeton JWT n'est pas lu (eniad.securite.mode != jwt).");
    }

    @Override
    public Optional<String> numeroEtudiant() {
        return valeur(ENTETE_NUMERO, numeroEtudiant);
    }

    @Override
    public Optional<String> matricule() {
        return valeur(ENTETE_MATRICULE, matricule);
    }

    @Override
    public Optional<String> filiere() {
        return valeur(ENTETE_FILIERE, filiere);
    }

    @Override
    public Set<String> roles() {
        String brut = valeur(ENTETE_ROLES, roles).orElse("");
        Set<String> resultat = Arrays.stream(brut.split(","))
                .map(String::trim)
                .filter(r -> !r.isEmpty())
                .map(String::toUpperCase)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        return Collections.unmodifiableSet(resultat);
    }

    private Optional<String> valeur(String entete, String parDefaut) {
        return nonVide(enteteCourant(entete)).or(() -> nonVide(parDefaut));
    }

    private static Optional<String> nonVide(String s) {
        return Optional.ofNullable(s).map(String::trim).filter(v -> !v.isEmpty());
    }

    private static String enteteCourant(String nom) {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
            HttpServletRequest request = attrs.getRequest();
            return request.getHeader(nom);
        }
        return null;
    }
}

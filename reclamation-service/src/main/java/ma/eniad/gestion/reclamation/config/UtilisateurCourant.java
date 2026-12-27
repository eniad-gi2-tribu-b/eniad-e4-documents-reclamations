package ma.eniad.gestion.reclamation.config;

import java.util.Optional;
import java.util.Set;

public interface UtilisateurCourant {
    Optional<String> numeroEtudiant();
    Optional<String> matricule();
    Optional<String> filiere();
    Set<String> roles();
}
package ma.eniad.gestion.reclamation.config;

import java.util.Optional;
import java.util.Set;

public interface UtilisateurCourant {

    // Attribut numero_etudiant du jeton (rôle ETUDIANT) 
    Optional<String> numeroEtudiant();

    //Attribut matricule du jeton (rôle ENSEIGNANT ou COORDONNATEUR)
    Optional<String> matricule();

    //Attribut filiere du jeton (rôle COORDONNATEUR)
    Optional<String> filiere();

    Set<String> roles();

    default boolean aLeRole(String role) {
        return roles().contains(role);
    }

    default boolean estEtudiant() {
        return aLeRole("ETUDIANT");
    }

    default boolean estEnseignant() {
        return aLeRole("ENSEIGNANT");
    }

    default boolean estCoordonnateur() {
        return aLeRole("COORDONNATEUR");
    }

    default boolean estScolarite() {
        return aLeRole("SCOLARITE");
    }

    default boolean estDirection() {
        return aLeRole("DIRECTION");
    }
}
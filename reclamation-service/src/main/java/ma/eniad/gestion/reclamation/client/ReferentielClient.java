package ma.eniad.gestion.reclamation.client;

import java.util.Optional;

/** Lecture du référentiel (service E2). */
public interface ReferentielClient {

    /** Matricule de l'enseignant responsable d'un élément, s'il est connu. */
    Optional<String> enseignantResponsable(String elementCode);
}
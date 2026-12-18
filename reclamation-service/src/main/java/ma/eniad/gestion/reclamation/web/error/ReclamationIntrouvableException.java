package ma.eniad.gestion.reclamation.web.error;

import org.springframework.http.HttpStatus;

/** 404 - réclamation inexistante (ou invisible pour l'appelant). */
public class ReclamationIntrouvableException extends ReclamationException {

    public static final String CODE = "RECLAMATION_INTROUVABLE";

    public ReclamationIntrouvableException(Object id) {
        super(HttpStatus.NOT_FOUND, CODE, "Réclamation introuvable",
                "Aucune réclamation avec l'identifiant " + id + ".");
    }
}
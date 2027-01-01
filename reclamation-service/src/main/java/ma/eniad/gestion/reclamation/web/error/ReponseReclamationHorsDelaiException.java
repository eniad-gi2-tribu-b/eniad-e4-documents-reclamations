package ma.eniad.gestion.reclamation.web.error;

import org.springframework.http.HttpStatus;

/**
 * 409 - l'enseignant ne peut plus traiter une réclamation après son échéance.
 */
public class ReponseReclamationHorsDelaiException extends ReclamationException {

    public static final String CODE = "REPONSE_RECLAMATION_HORS_DELAI";

    public ReponseReclamationHorsDelaiException() {
        super(
                HttpStatus.CONFLICT,
                CODE,
                "Réponse hors délai",
                "La date limite de réponse à cette réclamation est dépassée."
        );
    }
}
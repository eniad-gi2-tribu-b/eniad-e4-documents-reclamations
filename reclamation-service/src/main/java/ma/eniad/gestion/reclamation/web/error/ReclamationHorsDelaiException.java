package ma.eniad.gestion.reclamation.web.error;

import java.time.Instant;
import org.springframework.http.HttpStatus;

/** 409 - dépôt hors délai (ou PV non publié en provisoire). */
public class ReclamationHorsDelaiException extends ReclamationException {

    public static final String CODE = "RECLAMATION_HORS_DELAI";

    public ReclamationHorsDelaiException(Instant dateLimite) {
        super(HttpStatus.CONFLICT, CODE, "Réclamation hors délai",
                "Le délai de réclamation pour ce PV a expiré le " + dateLimite + ".");
    }

    public ReclamationHorsDelaiException(String detail) {
        super(HttpStatus.CONFLICT, CODE, "Réclamation hors délai", detail);
    }
}
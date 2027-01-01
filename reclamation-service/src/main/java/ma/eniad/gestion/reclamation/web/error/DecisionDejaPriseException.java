package ma.eniad.gestion.reclamation.web.error;

import org.springframework.http.HttpStatus;

/** 409 - une décision est définitive. */
public class DecisionDejaPriseException extends ReclamationException {

    public static final String CODE = "DECISION_DEJA_PRISE";

    public DecisionDejaPriseException(Object reclamationId) {
        super(HttpStatus.CONFLICT, CODE, "Décision déjà prise",
                "Une décision a déjà été prise pour la réclamation " + reclamationId
                        + " ; elle est définitive.");
    }
}
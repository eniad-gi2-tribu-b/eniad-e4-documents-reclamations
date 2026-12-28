package ma.eniad.gestion.reclamation.web.error;

import org.springframework.http.HttpStatus;

public class DecisionReclamationInvalideException
        extends ReclamationException {

    public static final String CODE = "DECISION_RECLAMATION_INVALIDE";

    public DecisionReclamationInvalideException(String detail) {
        super(
                HttpStatus.BAD_REQUEST,
                CODE,
                "Décision invalide",
                detail
        );
    }
}

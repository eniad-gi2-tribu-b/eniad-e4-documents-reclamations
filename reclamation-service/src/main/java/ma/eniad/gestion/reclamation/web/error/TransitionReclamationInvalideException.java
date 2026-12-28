package ma.eniad.gestion.reclamation.web.error;

import org.springframework.http.HttpStatus;

public class TransitionReclamationInvalideException
        extends ReclamationException {

    public static final String CODE = "TRANSITION_RECLAMATION_INVALIDE";

    public TransitionReclamationInvalideException(String detail) {
        super(
                HttpStatus.CONFLICT,
                CODE,
                "Transition invalide",
                detail
        );
    }
}

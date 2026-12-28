package ma.eniad.gestion.reclamation.web.error;

import org.springframework.http.HttpStatus;

/** 400 - tri demandé sur un champ non autorisé. */
public class TriInvalideException extends ReclamationException {

    public static final String CODE = "TRI_INVALIDE";

    public TriInvalideException(String champ) {
        super(HttpStatus.BAD_REQUEST, CODE, "Tri invalide",
                "Le tri sur le champ '" + champ + "' n'est pas autorisé.");
    }
}
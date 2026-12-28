package ma.eniad.gestion.reclamation.web.error;

import org.springframework.http.HttpStatus;

/** 409 - une réclamation existe déjà pour cet élément et ce PV. */
public class ReclamationDejaDeposeeException extends ReclamationException {

    public static final String CODE = "RECLAMATION_DEJA_DEPOSEE";

    public ReclamationDejaDeposeeException(String elementCode) {
        super(HttpStatus.CONFLICT, CODE, "Réclamation déjà déposée",
                "Une réclamation a déjà été déposée pour l'élément " + elementCode + " de ce PV.");
    }
}
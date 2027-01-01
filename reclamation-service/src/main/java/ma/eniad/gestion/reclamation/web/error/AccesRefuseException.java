//marwa
package ma.eniad.gestion.reclamation.web.error;

import org.springframework.http.HttpStatus;

/** 403 - l'appelant n'a pas le droit d'agir sur cette ressource (note d'un autre, autre enseignant...). */
public class AccesRefuseException extends ReclamationException {

    public static final String CODE = "ACCES_REFUSE";

    public AccesRefuseException() {
        this("Vous n'avez pas le droit d'effectuer cette action.");
    }

    public AccesRefuseException(String detail) {
        super(HttpStatus.FORBIDDEN, CODE, "Accès refusé", detail);
    }
}
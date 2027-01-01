package ma.eniad.gestion.document.web.error;

import org.springframework.http.HttpStatus;

/** 403 - l'utilisateur n'a pas le rôle nécessaire. */
public class AccesRefuseException extends DocumentException {

    public static final String CODE = "ACCES_REFUSE";

    public AccesRefuseException() {
        super(HttpStatus.FORBIDDEN, CODE, "Accès refusé", "Rôle insuffisant pour cette opération.");
    }
}

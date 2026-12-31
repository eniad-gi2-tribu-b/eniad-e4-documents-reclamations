package ma.eniad.gestion.document.web.error;

import org.springframework.http.HttpStatus;

/** 401 - notes-service n'accepte pas le jeton : absent, expiré, ou émis par un autre Keycloak. */
public class JetonRefuseException extends DocumentException {

    public static final String CODE = "JETON_REFUSE";

    public JetonRefuseException() {
        super(HttpStatus.UNAUTHORIZED, CODE, "Jeton refusé",
                "Le jeton est absent, expiré ou refusé par le service des notes. Reconnectez-vous.");
    }
}

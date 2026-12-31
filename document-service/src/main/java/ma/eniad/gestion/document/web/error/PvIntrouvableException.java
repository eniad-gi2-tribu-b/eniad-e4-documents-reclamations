package ma.eniad.gestion.document.web.error;

import org.springframework.http.HttpStatus;

/** 404 - le PV n'existe pas dans notes-service. */
public class PvIntrouvableException extends DocumentException {

    public static final String CODE = "PV_INTROUVABLE";

    public PvIntrouvableException(Long pvId) {
        super(HttpStatus.NOT_FOUND, CODE, "PV introuvable", "Aucun PV avec l'identifiant " + pvId + ".");
    }
}

package ma.eniad.gestion.document.web.error;

import org.springframework.http.HttpStatus;

/** 409 - le PV n'est encore ni PUBLIE (provisoire) ni DEFINITIF : aucun document officiel à produire. */
public class PvNonPublieException extends DocumentException {

    public static final String CODE = "PV_NON_PUBLIE";

    public PvNonPublieException(Long pvId, String statut) {
        super(HttpStatus.CONFLICT, CODE, "PV non publié",
                "Le PV " + pvId + " n'est pas encore publié (statut " + statut + ").");
    }
}

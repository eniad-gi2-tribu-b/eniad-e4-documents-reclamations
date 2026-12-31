package ma.eniad.gestion.document.web.error;

import org.springframework.http.HttpStatus;

/** 503 - notes-service est en panne, trop lent, ou sa réponse est inexploitable. */
public class NotesServiceIndisponibleException extends DocumentException {

    public static final String CODE = "NOTES_SERVICE_INDISPONIBLE";

    public NotesServiceIndisponibleException(Throwable cause) {
        super(HttpStatus.SERVICE_UNAVAILABLE, CODE, "notes-service indisponible",
                "Le service des notes ne répond pas correctement. Réessayez plus tard.", cause);
    }

    public NotesServiceIndisponibleException(String detail) {
        super(HttpStatus.SERVICE_UNAVAILABLE, CODE, "notes-service indisponible", detail);
    }

    public static NotesServiceIndisponibleException champInexploitable(Long pvId, String champ) {
        return new NotesServiceIndisponibleException("La réponse du service des notes pour le PV " + pvId
                + " est inexploitable (champ '" + champ + "' absent ou inattendu).");
    }
}

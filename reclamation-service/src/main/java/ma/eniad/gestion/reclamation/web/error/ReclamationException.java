package ma.eniad.gestion.reclamation.web.error;

import java.net.URI;
import java.util.Locale;
import org.springframework.http.HttpStatus;

/**
 * Racine des exceptions métier du service. Chaque exception porte le statut HTTP,
 * le code applicatif et le titre qui seront repris dans le ProblemDetail.
 */
public abstract class ReclamationException extends RuntimeException {

    private static final String BASE_TYPE = "https://gestion.eniad/erreurs/";

    private final HttpStatus status;
    private final String code;
    private final String title;

    protected ReclamationException(HttpStatus status, String code, String title, String detail) {
        super(detail);
        this.status = status;
        this.code = code;
        this.title = title;
    }

    /** RECLAMATION_HORS_DELAI -> https://gestion.eniad/erreurs/reclamation-hors-delai */
    public static URI typePour(String code) {
        return URI.create(BASE_TYPE + code.toLowerCase(Locale.ROOT).replace('_', '-'));
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getCode() {
        return code;
    }

    public String getTitle() {
        return title;
    }
}
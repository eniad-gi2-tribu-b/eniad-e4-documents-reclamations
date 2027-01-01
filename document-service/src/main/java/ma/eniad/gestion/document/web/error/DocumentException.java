package ma.eniad.gestion.document.web.error;

import java.net.URI;
import java.util.Locale;
import org.springframework.http.HttpStatus;

/** Erreur métier de document-service : porte le statut HTTP et le code du contrat. */
public abstract class DocumentException extends RuntimeException {

    private static final String BASE_TYPE = "https://gestion.eniad/erreurs/";

    private final HttpStatus status;
    private final String code;
    private final String title;

    protected DocumentException(HttpStatus status, String code, String title, String detail) {
        this(status, code, title, detail, null);
    }

    protected DocumentException(HttpStatus status, String code, String title, String detail, Throwable cause) {
        super(detail, cause);
        this.status = status;
        this.code = code;
        this.title = title;
    }

    /** PV_INTROUVABLE -> https://gestion.eniad/erreurs/pv-introuvable */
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

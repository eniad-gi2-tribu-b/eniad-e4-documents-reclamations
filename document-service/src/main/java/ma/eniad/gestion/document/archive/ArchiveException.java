package ma.eniad.gestion.document.archive;

import org.springframework.http.HttpStatus;

public class ArchiveException extends RuntimeException {

    private final HttpStatus statut;
    private final String code;

    public ArchiveException(HttpStatus statut, String code, String detail) {
        super(detail);
        this.statut = statut;
        this.code = code;
    }

    public HttpStatus getStatut() { return statut; }
    public String getCode() { return code; }
}

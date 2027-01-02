package ma.eniad.gestion.document.archive;

import java.net.URI;
import java.util.Locale;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// Global : VerrouAnnee est aussi appelé par d'autres contrôleurs (409 et non 500).
@RestControllerAdvice
public class ArchiveErreurHandler {

    @ExceptionHandler(ArchiveException.class)
    public ProblemDetail gerer(ArchiveException e) {
        var probleme = ProblemDetail.forStatusAndDetail(e.getStatut(), e.getMessage());
        probleme.setType(URI.create("https://gestion.eniad/erreurs/"
                + e.getCode().toLowerCase(Locale.ROOT).replace('_', '-')));
        probleme.setProperty("code", e.getCode());
        return probleme;
    }
}

package ma.eniad.gestion.reclamation.web.error;

import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Format d'erreur commun à tous les services : ProblemDetail (RFC 7807) avec les champs
 * type, title, status, detail, instance et code.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    public static final String CODE_VALIDATION = "VALIDATION_ERREUR";
    public static final String CODE_CORPS_ILLISIBLE = "CORPS_ILLISIBLE";
    public static final String CODE_PARAMETRE_INVALIDE = "PARAMETRE_INVALIDE";

    @ExceptionHandler(ReclamationException.class)
    public ResponseEntity<ProblemDetail> handleReclamation(ReclamationException ex, HttpServletRequest request) {
        return reponse(ex.getStatus(), ex.getCode(), ex.getTitle(), ex.getMessage(), request, null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleValidation(MethodArgumentNotValidException ex,
                                                          HttpServletRequest request) {
        List<ErreurChamp> erreurs = new ArrayList<>();
        for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
            erreurs.add(new ErreurChamp(fe.getField(), fe.getDefaultMessage()));
        }
        ex.getBindingResult().getGlobalErrors()
                .forEach(ge -> erreurs.add(new ErreurChamp(ge.getObjectName(), ge.getDefaultMessage())));
        return reponse(HttpStatus.BAD_REQUEST, CODE_VALIDATION, "Données invalides",
                "La requête contient des données invalides.", request, erreurs);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemDetail> handleCorpsIllisible(HttpMessageNotReadableException ex,
                                                              HttpServletRequest request) {
        return reponse(HttpStatus.BAD_REQUEST, CODE_CORPS_ILLISIBLE, "Corps de requête illisible",
                "Le corps de la requête est absent ou mal formé.", request, null);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ProblemDetail> handleTypeParametre(MethodArgumentTypeMismatchException ex,
                                                             HttpServletRequest request) {
        return reponse(HttpStatus.BAD_REQUEST, CODE_PARAMETRE_INVALIDE, "Paramètre invalide",
                "Le paramètre '" + ex.getName() + "' a une valeur invalide : '" + ex.getValue() + "'.",
                request, null);
    }

    private ResponseEntity<ProblemDetail> reponse(HttpStatus status, String code, String title, String detail,
                                                  HttpServletRequest request, List<ErreurChamp> erreurs) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detail);
        pd.setType(ReclamationException.typePour(code));
        pd.setTitle(title);
        pd.setInstance(URI.create(request.getRequestURI()));
        pd.setProperty("code", code);
        if (erreurs != null) {
            pd.setProperty("erreurs", erreurs);
        }
        return ResponseEntity.status(status).contentType(MediaType.APPLICATION_PROBLEM_JSON).body(pd);
    }
}
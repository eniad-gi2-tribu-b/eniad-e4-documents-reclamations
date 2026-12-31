package ma.eniad.gestion.document.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.DateTimeException;
import java.time.LocalDate;
import ma.eniad.gestion.document.web.error.NotesServiceIndisponibleException;

/**
 * JSON de GET /api/pv/{id} (notes-service) : seule la date d'édition nous intéresse.
 * À CONFIRMER : son format. Une date (2026-06-24) et une date avec heure (2026-06-24T09:30:00Z) sont acceptées.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
record PvReponse(String dateEdition) {

    /** Date d'édition, ou null si notes-service ne la donne pas. */
    LocalDate date(Long pvId) {
        if (dateEdition == null || dateEdition.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(dateEdition.split("T")[0]);
        } catch (DateTimeException e) {
            throw NotesServiceIndisponibleException.champInexploitable(pvId, "dateEdition");
        }
    }
}

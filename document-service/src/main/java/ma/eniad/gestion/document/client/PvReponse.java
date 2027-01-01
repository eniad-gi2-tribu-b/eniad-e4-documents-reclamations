package ma.eniad.gestion.document.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

/** JSON de GET /api/pv/{id} (notes-service) : seule la date d'édition nous intéresse. Elle peut être vide. */
@JsonIgnoreProperties(ignoreUnknown = true)
record PvReponse(Instant dateEdition) {

    private static final ZoneId MAROC = ZoneId.of("Africa/Casablanca");

    /** Jour d'édition au Maroc (notes-service donne l'heure UTC), ou null. */
    LocalDate date() {
        return dateEdition == null ? null : dateEdition.atZone(MAROC).toLocalDate();
    }
}

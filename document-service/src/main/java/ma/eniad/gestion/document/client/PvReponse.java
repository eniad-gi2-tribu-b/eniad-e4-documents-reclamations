package ma.eniad.gestion.document.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

@JsonIgnoreProperties(ignoreUnknown = true)
record PvReponse(Instant dateEdition) {

    private static final ZoneId MAROC = ZoneId.of("Africa/Casablanca");

    LocalDate date() {
        return dateEdition == null ? null : dateEdition.atZone(MAROC).toLocalDate();
    }
}
//marwa
package ma.eniad.gestion.reclamation.web.error;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.http.HttpStatus;

class ExceptionsMetierTest {

    static Stream<Arguments> exceptions() {
        return Stream.of(
                Arguments.of(new ReclamationHorsDelaiException(Instant.parse("2026-06-25T13:08:00Z")),
                        HttpStatus.CONFLICT, "RECLAMATION_HORS_DELAI"),
                Arguments.of(new ReclamationDejaDeposeeException("ELP-01"),
                        HttpStatus.CONFLICT, "RECLAMATION_DEJA_DEPOSEE"),
                Arguments.of(new ReclamationIntrouvableException(42L),
                        HttpStatus.NOT_FOUND, "RECLAMATION_INTROUVABLE"),
                Arguments.of(new AccesRefuseException(),
                        HttpStatus.FORBIDDEN, "ACCES_REFUSE"),
                Arguments.of(new DecisionDejaPriseException(42L),
                        HttpStatus.CONFLICT, "DECISION_DEJA_PRISE"));
    }

    @ParameterizedTest
    @MethodSource("exceptions")
    void chaqueExceptionPorteSonStatutEtSonCode(ReclamationException ex, HttpStatus statut, String code) {
        assertThat(ex.getStatus()).isEqualTo(statut);
        assertThat(ex.getCode()).isEqualTo(code);
        assertThat(ex.getTitle()).isNotBlank();
        assertThat(ex.getMessage()).isNotBlank();
    }

    @Test
    void leTypeEstDeduitDuCode() {
        assertThat(ReclamationException.typePour("RECLAMATION_HORS_DELAI"))
                .hasToString("https://gestion.eniad/erreurs/reclamation-hors-delai");
    }

    @Test
    void horsDelaiMentionneLaDateLimite() {
        var ex = new ReclamationHorsDelaiException(Instant.parse("2026-06-25T13:08:00Z"));
        assertThat(ex.getMessage()).contains("2026-06-25T13:08:00Z");
    }
}
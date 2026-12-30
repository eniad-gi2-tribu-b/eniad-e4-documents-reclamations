package ma.eniad.gestion.reclamation.event;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ma.eniad.gestion.reclamation.domain.FenetreReclamation;
import ma.eniad.gestion.reclamation.repository.EvenementTraiteRepository;
import ma.eniad.gestion.reclamation.repository.FenetreReclamationRepository;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import tools.jackson.databind.json.JsonMapper;

class ResultatsPubliesListenerTest {

    private static final String MESSAGE = """
            {"eventId":"e-1","type":"ResultatsPublies","version":1,
             "occurredAt":"2026-12-29T10:00:00Z","source":"notes-service",
             "payload":{"pvId":1,"anneeUniversitaire":"2026-2027","semestreCode":"S1","statut":"PROVISOIRE"}}
            """;

    private final FenetreReclamationRepository fenetres = mock(FenetreReclamationRepository.class);
    private final EvenementTraiteRepository traites = mock(EvenementTraiteRepository.class);
    private final ResultatsPubliesListener listener =
            new ResultatsPubliesListener(fenetres, traites, JsonMapper.builder().build(), 48);

    @Test
    void creeLaFenetrePour48Heures() {
        when(fenetres.findById(1L)).thenReturn(Optional.empty());

        listener.recevoir(MESSAGE);

        var fenetre = ArgumentCaptor.forClass(FenetreReclamation.class);
        verify(fenetres).save(fenetre.capture());
        assertThat(fenetre.getValue().getDateLimite()).isEqualTo(Instant.parse("2026-12-31T10:00:00Z"));
    }

    @Test
    void ignoreUnEvenementDejaTraite() {
        when(traites.existsById("e-1")).thenReturn(true);

        listener.recevoir(MESSAGE);

        verify(fenetres, never()).save(any());
        verify(traites, never()).save(any());
    }

    @Test
    void refuseUnEvenementJsonNull() {
        assertThatThrownBy(() -> listener.recevoir("null")).isInstanceOf(IllegalArgumentException.class).hasMessage("Événement ResultatsPublies absent.");
    }

    @Test
    void refuseUnEvenementSansPayload() {
        String messageIncomplet = """
        {
        "eventId": "e-2",
        "occurredAt": "2026-12-29T10:00:00Z"
        }
        """;
        assertThatThrownBy(() -> listener.recevoir(messageIncomplet)).isInstanceOf(IllegalArgumentException.class).hasMessage("Événement ResultatsPublies incomplet.");
    }

    @Test
    void metAJourLeStatutSansModifierLaDateLimite() {
        Instant dateLimiteInitiale = Instant.parse("2026-12-31T10:00:00Z");

        FenetreReclamation fenetreExistante = new FenetreReclamation(
            1L,
            "2026-2027",
            "S1",
            Instant.parse("2026-12-29T10:00:00Z"),
            dateLimiteInitiale,
            "PROVISOIRE"
        );

        when(fenetres.findById(1L)).thenReturn(Optional.of(fenetreExistante));

        listener.recevoir(MESSAGE);

        assertThat(fenetreExistante.getDateLimite()).isEqualTo(dateLimiteInitiale);
        assertThat(fenetreExistante.getStatutPv()).isEqualTo("PROVISOIRE");

        verify(fenetres, never()).save(any());
        verify(traites).save(any());
    }

    @Test
    void metAJourLeStatutLorsqueLePvChange() {
        Instant dateLimiteInitiale = Instant.parse("2026-12-31T10:00:00Z");

        FenetreReclamation fenetreExistante = new FenetreReclamation(
            1L,
            "2026-2027",
            "S1",
            Instant.parse("2026-12-29T10:00:00Z"),
            dateLimiteInitiale,
            "PROVISOIRE"
        );

        when(fenetres.findById(1L)).thenReturn(Optional.of(fenetreExistante));

        String nouvelEvenement = """
            {
                "eventId": "e-3",
                "occurredAt": "2026-12-29T11:00:00Z",
                "payload": {
                    "pvId": 1,
                    "anneeUniversitaire": "2026-2027",
                    "semestreCode": "S1",
                    "statut": "DEFINITIF"
                }
            }
            """;

        listener.recevoir(nouvelEvenement);

        assertThat(fenetreExistante.getStatutPv()).isEqualTo("DEFINITIF");
        assertThat(fenetreExistante.getDateLimite()).isEqualTo(dateLimiteInitiale);

        verify(fenetres, never()).save(any());
        verify(traites).save(any());
    }
}

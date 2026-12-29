package ma.eniad.gestion.reclamation.event;

import static org.assertj.core.api.Assertions.assertThat;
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
}

package ma.eniad.gestion.reclamation.event;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.serializer.JacksonJsonSerializer;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
class KafkaReclamationEventPublisherTest {

    @Mock
    private KafkaTemplate<String, Object> kafkaTemplate;

    @InjectMocks
    private KafkaReclamationEventPublisher publisher;

    @BeforeEach
    void preparer() {
        lenient().when(kafkaTemplate.send(anyString(), anyString(), any()))
                .thenReturn(CompletableFuture.completedFuture(null));
    }

    @Test
    void publie_le_depot_sur_son_topic_avec_le_pvId_comme_cle() {
        var payload = new ReclamationPayloads.Deposee(15L, "123456", 1L, "AIIR2505", "ens042");

        publisher.publierDeposee(payload);

        ArgumentCaptor<String> topic = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> cle = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Object> valeur = ArgumentCaptor.forClass(Object.class);
        verify(kafkaTemplate).send(topic.capture(), cle.capture(), valeur.capture());

        assertThat(topic.getValue()).isEqualTo("reclamation-deposee");
        assertThat(cle.getValue()).isEqualTo("1");
        Enveloppe<?> enveloppe = (Enveloppe<?>) valeur.getValue();
        assertThat(enveloppe.type()).isEqualTo("ReclamationDeposee");
        assertThat(enveloppe.version()).isEqualTo(1);
        assertThat(enveloppe.source()).isEqualTo("reclamation-service");
        assertThat(enveloppe.eventId()).isNotBlank();
        assertThat(enveloppe.payload()).isEqualTo(payload);
    }

    @Test
    void publie_l_acceptation_sur_son_topic() {
        var payload = new ReclamationPayloads.Acceptee(15L, "123456", 1L, "AIIR2505",
                new BigDecimal("12.0"), "ens042", "Erreur de report, la note corrigée est 12.");

        publisher.publierAcceptee(payload);

        ArgumentCaptor<String> topic = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Object> valeur = ArgumentCaptor.forClass(Object.class);
        verify(kafkaTemplate).send(topic.capture(), anyString(), valeur.capture());

        assertThat(topic.getValue()).isEqualTo("reclamation-acceptee");
        assertThat(((Enveloppe<?>) valeur.getValue()).type()).isEqualTo("ReclamationAcceptee");
    }

    @Test
    void publie_le_rejet_sur_son_topic() {
        var payload = new ReclamationPayloads.Rejetee(16L, "123457", 1L, "AIIR2105",
                "La note est conforme à la copie après revérification.");

        publisher.publierRejetee(payload);

        ArgumentCaptor<String> topic = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Object> valeur = ArgumentCaptor.forClass(Object.class);
        verify(kafkaTemplate).send(topic.capture(), anyString(), valeur.capture());

        assertThat(topic.getValue()).isEqualTo("reclamation-rejetee");
        assertThat(((Enveloppe<?>) valeur.getValue()).type()).isEqualTo("ReclamationRejetee");
    }

    @Test
    void l_enveloppe_est_serialisee_au_format_du_catalogue() {
        var enveloppe = new Enveloppe<>("6f1c2b1e-8c1d-4d5a-9b0e-2f6f3a1d9c77", "ReclamationDeposee", 1,
                Instant.parse("2026-12-21T09:05:00Z"), "reclamation-service",
                new ReclamationPayloads.Deposee(15L, "123456", 1L, "AIIR2505", "ens042"));

        byte[] json = new JacksonJsonSerializer<Object>().serialize("reclamation-deposee", enveloppe);
        String texte = new String(json, StandardCharsets.UTF_8);

        assertThat(texte)
                .contains("\"eventId\":\"6f1c2b1e-8c1d-4d5a-9b0e-2f6f3a1d9c77\"")
                .contains("\"type\":\"ReclamationDeposee\"")
                .contains("\"occurredAt\":\"2026-12-21T09:05:00Z\"")
                .contains("\"enseignantMatricule\":\"ens042\"");
    }
}
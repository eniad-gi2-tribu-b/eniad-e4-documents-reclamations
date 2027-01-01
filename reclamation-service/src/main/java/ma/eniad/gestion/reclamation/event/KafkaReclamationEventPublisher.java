package ma.eniad.gestion.reclamation.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class KafkaReclamationEventPublisher implements ReclamationEventPublisher {

    static final String TOPIC_DEPOSEE = "reclamation-deposee";
    static final String TOPIC_ACCEPTEE = "reclamation-acceptee";
    static final String TOPIC_REJETEE = "reclamation-rejetee";

    private static final Logger LOG = LoggerFactory.getLogger(KafkaReclamationEventPublisher.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public KafkaReclamationEventPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public void publierDeposee(ReclamationPayloads.Deposee payload) {
        envoyer(TOPIC_DEPOSEE, "ReclamationDeposee", payload.pvId(), payload);
    }

    @Override
    public void publierAcceptee(ReclamationPayloads.Acceptee payload) {
        envoyer(TOPIC_ACCEPTEE, "ReclamationAcceptee", payload.pvId(), payload);
    }

    @Override
    public void publierRejetee(ReclamationPayloads.Rejetee payload) {
        envoyer(TOPIC_REJETEE, "ReclamationRejetee", payload.pvId(), payload);
    }

    private void envoyer(String topic, String type, Long pvId, Object payload) {
        Enveloppe<Object> enveloppe = Enveloppe.de(type, payload);
        kafkaTemplate.send(topic, String.valueOf(pvId), enveloppe)
                .whenComplete((resultat, erreur) -> {
                    if (erreur != null) {
                        LOG.error("Échec de publication de {} sur {}", type, topic, erreur);
                    }
                });
    }
}
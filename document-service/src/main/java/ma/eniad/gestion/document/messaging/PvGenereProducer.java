package ma.eniad.gestion.document.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class PvGenereProducer {

    private static final Logger log = LoggerFactory.getLogger(PvGenereProducer.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String topic;

    @SuppressWarnings("unchecked")
    public PvGenereProducer(
            ObjectProvider<KafkaTemplate<?, ?>> kafkaTemplateProvider,
            @Value("${app.kafka.topics.pv-genere:pv.genere}") String topic
    ) {
        this.kafkaTemplate = (KafkaTemplate<String, Object>) kafkaTemplateProvider.getIfAvailable();
        this.topic = topic;
    }

    public void publish(PvGenereEvent event) {
        if (kafkaTemplate == null) {
            log.warn("KafkaTemplate indisponible, événement PvGenere non publié pour documentId={}", event.documentId());
            return;
        }
        kafkaTemplate.send(topic, String.valueOf(event.documentId()), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Échec publication PvGenere pour documentId={}", event.documentId(), ex);
                    } else if (result != null) {
                        log.info("PvGenere publié sur {} partition={} offset={}",
                                topic,
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset());
                    }
                });
    }
}
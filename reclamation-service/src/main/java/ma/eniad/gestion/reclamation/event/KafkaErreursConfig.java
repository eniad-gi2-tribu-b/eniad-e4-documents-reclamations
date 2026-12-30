package ma.eniad.gestion.reclamation.event;

import org.apache.kafka.common.TopicPartition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

/** Gestion des erreurs Kafka : erreurs permanentes directement au DLT. */
@Configuration
public class KafkaErreursConfig {

    @Bean
    DefaultErrorHandler gestionErreursKafka(KafkaTemplate<String, Object> kafka) {
        var recuperateur = new DeadLetterPublishingRecoverer(kafka,
            (record, erreur) -> new TopicPartition(record.topic() + ".DLT", -1));
        var gestionnaire = new DefaultErrorHandler(
            recuperateur,
            new FixedBackOff(1000L, 2)
        );

        // Ces erreurs ne peuvent pas être corrigées par une nouvelle tentative.
        gestionnaire.addNotRetryableExceptions(IllegalArgumentException.class);

        return gestionnaire;
    }
}

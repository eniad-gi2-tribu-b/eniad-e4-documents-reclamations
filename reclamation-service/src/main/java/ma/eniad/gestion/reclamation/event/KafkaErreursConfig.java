
package ma.eniad.gestion.reclamation.event;

import java.util.HashMap;
import java.util.Map;

import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringSerializer;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaErreursConfig {

    @Bean
    DefaultErrorHandler gestionErreursKafka(
            @Value("${spring.kafka.bootstrap-servers}") String bootstrapServers) {

        Map<String, Object> proprietes = new HashMap<>();
        proprietes.put(
                ProducerConfig.BOOTSTRAP_SERVERS_CONFIG,
                bootstrapServers
        );

        // Template dédié au DLT : conserve le message String original.
        var factory = new DefaultKafkaProducerFactory<String, String>(
                proprietes,
                new StringSerializer(),
                new StringSerializer()
        );

        var kafkaTemplateDlt = new KafkaTemplate<>(factory);

        var recuperateur = new DeadLetterPublishingRecoverer(
                kafkaTemplateDlt,
                (record, erreur) ->
                        new TopicPartition(record.topic() + ".DLT", -1)
        );

        var gestionnaire = new DefaultErrorHandler(
                recuperateur,
                new FixedBackOff(1000L, 2)
        );

        // Les erreurs de validation ne doivent pas être réessayées.
        gestionnaire.addNotRetryableExceptions(
                IllegalArgumentException.class
        );

        return gestionnaire;
    }
}

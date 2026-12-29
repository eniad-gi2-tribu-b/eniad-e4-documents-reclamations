package ma.eniad.gestion.reclamation.event;

import org.apache.kafka.common.TopicPartition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

/** 3 tentatives, puis le message part dans le topic « .DLT ». */
@Configuration
public class KafkaErreursConfig {

    @Bean
    DefaultErrorHandler gestionErreursKafka(KafkaTemplate<String, Object> kafka) {
        var recuperateur = new DeadLetterPublishingRecoverer(kafka,
                (record, erreur) -> new TopicPartition(record.topic() + ".DLT", -1));
        return new DefaultErrorHandler(recuperateur, new FixedBackOff(1000L, 2));
    }
}

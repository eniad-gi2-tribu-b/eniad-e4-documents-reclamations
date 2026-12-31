package ma.eniad.gestion.document.client;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Configuration;

/** Active Feign, sauf si le client simulé est demandé. */
@Configuration
@ConditionalOnProperty(name = "eniad.clients.mode", havingValue = "feign", matchIfMissing = true)
@EnableFeignClients(clients = NotesFeignApi.class)
class NotesFeignConfig {
}

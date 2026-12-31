package ma.eniad.gestion.document.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Appel HTTP vers notes-service. Sans adresse (eniad.clients.notes.url vide), Feign cherche "notes-service"
 * dans Eureka. Les délais (timeouts) sont dans application.properties.
 */
@FeignClient(name = "notes-service", url = "${eniad.clients.notes.url}", configuration = JetonInterceptor.class)
interface NotesFeignApi {

    @GetMapping("/api/pv/{id}")
    PvReponse pv(@PathVariable("id") Long id);

    @GetMapping("/api/pv/{id}/deliberation")
    DeliberationReponse deliberation(@PathVariable("id") Long id);
}

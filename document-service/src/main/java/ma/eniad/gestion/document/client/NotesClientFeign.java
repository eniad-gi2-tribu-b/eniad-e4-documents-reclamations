package ma.eniad.gestion.document.client;

import feign.FeignException;
import ma.eniad.gestion.document.pv.PvData;
import ma.eniad.gestion.document.web.error.NotesServiceIndisponibleException;
import ma.eniad.gestion.document.web.error.PvIntrouvableException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Version RÉELLE : appelle notes-service et traduit ses erreurs en 404 ou 503. */
@Component
@ConditionalOnProperty(name = "eniad.clients.mode", havingValue = "feign", matchIfMissing = true)
class NotesClientFeign implements NotesClient {

    private final NotesFeignApi api;

    NotesClientFeign(NotesFeignApi api) {
        this.api = api;
    }

    @Override
    public PvData deliberation(Long pvId) {
        DeliberationReponse reponse;
        try {
            reponse = api.deliberation(pvId);
        } catch (FeignException.NotFound e) {
            throw new PvIntrouvableException(pvId);
        } catch (FeignException e) {
            // Service arrêté, délai dépassé, erreur HTTP ou JSON illisible.
            throw new NotesServiceIndisponibleException(e);
        }
        if (reponse == null) {
            throw new NotesServiceIndisponibleException("Le service des notes a renvoyé une réponse vide.");
        }
        return reponse.versPvData(pvId);
    }
}

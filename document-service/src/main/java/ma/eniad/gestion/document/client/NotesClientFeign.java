package ma.eniad.gestion.document.client;

import feign.FeignException;
import java.util.function.Function;
import ma.eniad.gestion.document.pv.PvData;
import ma.eniad.gestion.document.web.error.AccesRefuseException;
import ma.eniad.gestion.document.web.error.JetonRefuseException;
import ma.eniad.gestion.document.web.error.NotesServiceIndisponibleException;
import ma.eniad.gestion.document.web.error.PvIntrouvableException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Version RÉELLE : appelle notes-service et traduit ses erreurs (401, 403, 404, 503). */
@Component
@ConditionalOnProperty(name = "eniad.clients.mode", havingValue = "feign", matchIfMissing = true)
class NotesClientFeign implements NotesClient {

    private final NotesFeignApi api;

    NotesClientFeign(NotesFeignApi api) {
        this.api = api;
    }

    @Override
    public PvData deliberation(Long pvId) {
        DeliberationReponse deliberation = appeler(pvId, api::deliberation);
        // La date d'édition n'est pas dans la délibération : elle demande un second appel.
        PvReponse pv = appeler(pvId, api::pv);
        return deliberation.versPvData(pvId, pv.date());
    }

    private static <T> T appeler(Long pvId, Function<Long, T> appel) {
        T reponse;
        try {
            reponse = appel.apply(pvId);
        } catch (FeignException.NotFound e) {
            throw new PvIntrouvableException(pvId);
        } catch (FeignException.Unauthorized e) {
            throw new JetonRefuseException();
        } catch (FeignException.Forbidden e) {
            throw new AccesRefuseException();
        } catch (FeignException e) {
            // Service arrêté, délai dépassé, erreur HTTP ou JSON illisible.
            throw new NotesServiceIndisponibleException(e);
        }
        if (reponse == null) {
            throw new NotesServiceIndisponibleException("Le service des notes a renvoyé une réponse vide.");
        }
        return reponse;
    }
}

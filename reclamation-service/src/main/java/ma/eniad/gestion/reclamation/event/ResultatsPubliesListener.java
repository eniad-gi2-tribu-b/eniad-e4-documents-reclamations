package ma.eniad.gestion.reclamation.event;

import ma.eniad.gestion.reclamation.domain.EvenementTraite;
import ma.eniad.gestion.reclamation.domain.FenetreReclamation;
import ma.eniad.gestion.reclamation.repository.EvenementTraiteRepository;
import ma.eniad.gestion.reclamation.repository.FenetreReclamationRepository;
import java.time.Instant;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

/** Crée ou ferme la fenêtre de dépôt d'un PV à la publication des résultats. */
@Component
public class ResultatsPubliesListener {

    record Message(
        String eventId,
        String type,
        Integer version,
        Instant occurredAt,
        String source,
        Payload payload
    ) {

    }
    record Payload(
        Long pvId,
        String anneeUniversitaire,
        String semestre,
        Integer session,
        String objetElp,
        String statut,
        Instant dateLimiteReclamation
    ) {

    }

    private final FenetreReclamationRepository fenetres;
    private final EvenementTraiteRepository traites;
    private final JsonMapper json;

    public ResultatsPubliesListener(FenetreReclamationRepository fenetres, EvenementTraiteRepository traites,
                                    JsonMapper json) {
        this.fenetres = fenetres;
        this.traites = traites;
        this.json = json;
    }

    @KafkaListener(topics = "resultats-publies", groupId = "reclamation-service",
            properties = "auto.offset.reset=earliest")
    @Transactional
    public void recevoir(String contenu) {
        Message message;

        try {
            message = json.readValue(contenu, Message.class);
        } catch (JacksonException e) {
            throw new IllegalArgumentException(
                    "Format JSON de l'événement ResultatsPublies invalide.", e);
        }

        verifier(message);

        if (traites.existsById(message.eventId())) {
            return;
        }

        Payload p = message.payload();

        fenetres.findById(p.pvId()).ifPresentOrElse(
            fenetre -> fenetre.appliquerEvenement(
                    message.occurredAt(),
                    p.statut()
            ),
            () -> fenetres.save(new FenetreReclamation(
                    p.pvId(),
                    p.anneeUniversitaire(),
                    p.semestre(),
                    message.occurredAt(),
                    p.dateLimiteReclamation(),
                    p.statut()
            ))
        );

        traites.save(new EvenementTraite(message.eventId(), Instant.now()));
    }

    private void verifier(Message m) {
        if (m == null) {
            throw new IllegalArgumentException(
                    "Événement ResultatsPublies absent."
            );
        }

        Payload p = m.payload();

        if (m.eventId() == null || m.eventId().isBlank()
                || !"ResultatsPublies".equals(m.type())
                || m.version() == null || m.version() != 1
                || !"notes-service".equals(m.source())
                || m.occurredAt() == null
                || p == null
                || p.pvId() == null
                || p.anneeUniversitaire() == null
                || p.semestre() == null
                || p.session() == null
                || p.objetElp() == null
                || p.statut() == null
                || p.dateLimiteReclamation() == null) {

            throw new IllegalArgumentException(
                    "Événement ResultatsPublies incomplet ou invalide."
            );
        }
        if (!p.dateLimiteReclamation().isAfter(m.occurredAt())) {
            throw new IllegalArgumentException(
                    "La date limite de réclamation doit être postérieure à la publication."
            );
        }
    }
}

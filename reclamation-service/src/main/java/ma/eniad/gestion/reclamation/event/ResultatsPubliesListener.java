package ma.eniad.gestion.reclamation.event;

import ma.eniad.gestion.reclamation.domain.EvenementTraite;
import ma.eniad.gestion.reclamation.domain.FenetreReclamation;
import ma.eniad.gestion.reclamation.repository.EvenementTraiteRepository;
import ma.eniad.gestion.reclamation.repository.FenetreReclamationRepository;
import java.time.Duration;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

/** Crée ou ferme la fenêtre de dépôt d'un PV à la publication des résultats. */
@Component
public class ResultatsPubliesListener {

    /** Format attendu de notes-service (E3), à confirmer avec cette équipe. */
    record Message(String eventId, Instant occurredAt, Payload payload) {
    }

    record Payload(Long pvId, String anneeUniversitaire, String semestreCode, String statut) {
    }

    private final FenetreReclamationRepository fenetres;
    private final EvenementTraiteRepository traites;
    private final JsonMapper json;
    private final Duration delaiDepot;

    public ResultatsPubliesListener(FenetreReclamationRepository fenetres, EvenementTraiteRepository traites,
                                    JsonMapper json,
                                    @Value("${eniad.reclamation.delai-heures:48}") long delaiHeures) {
        this.fenetres = fenetres;
        this.traites = traites;
        this.json = json;
        this.delaiDepot = Duration.ofHours(delaiHeures);
    }

    @KafkaListener(topics = "resultats-publies", groupId = "reclamation-service",
            properties = "auto.offset.reset=earliest")
    @Transactional
    public void recevoir(String contenu) {
        Message message = json.readValue(contenu, Message.class);
        verifier(message);
        if (traites.existsById(message.eventId())) {
            return;
        }
        Payload p = message.payload();
        fenetres.findById(p.pvId()).ifPresentOrElse(
                // PV déjà connu : la date limite ne change pas, seul le statut évolue
                fenetre -> fenetre.mettreAJour(fenetre.getDateLimite(), p.statut()),
                () -> fenetres.save(new FenetreReclamation(p.pvId(), p.anneeUniversitaire(), p.semestreCode(),
                        message.occurredAt(), message.occurredAt().plus(delaiDepot), p.statut())));
        traites.save(new EvenementTraite(message.eventId(), Instant.now()));
    }

    private void verifier(Message m) {
        if (m == null) {
            throw new IllegalArgumentException("Événement ResultatsPublies absent.");
        }
        Payload p = m.payload();
        if (m.eventId() == null || m.occurredAt() == null || p == null || p.pvId() == null
                || p.anneeUniversitaire() == null || p.semestreCode() == null || p.statut() == null) {
            throw new IllegalArgumentException("Événement ResultatsPublies incomplet.");
        }
    }
}

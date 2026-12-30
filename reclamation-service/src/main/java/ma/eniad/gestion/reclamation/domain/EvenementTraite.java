package ma.eniad.gestion.reclamation.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/** Événement Kafka déjà traité (idempotence par eventId). */
@Entity
@Table(name = "evenement_traite")
public class EvenementTraite {

    @Id
    @Column(name = "event_id", length = 64)
    private String eventId;

    @Column(name = "date_traitement", nullable = false)
    private Instant dateTraitement;

    protected EvenementTraite() {
    }

    public EvenementTraite(String eventId, Instant dateTraitement) {
        this.eventId = eventId;
        this.dateTraitement = dateTraitement;
    }

    public String getEventId() { return eventId; }
}

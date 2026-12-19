package ma.eniad.gestion.reclamation.event;

public interface ReclamationEventPublisher {

    void publierDeposee(ReclamationPayloads.Deposee payload);

    void publierAcceptee(ReclamationPayloads.Acceptee payload);

    void publierRejetee(ReclamationPayloads.Rejetee payload);
}
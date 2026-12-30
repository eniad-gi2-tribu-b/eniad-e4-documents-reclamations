package ma.eniad.gestion.reclamation.service;

import ma.eniad.gestion.reclamation.client.NotesClient;
import ma.eniad.gestion.reclamation.client.ReferentielClient;
import ma.eniad.gestion.reclamation.config.UtilisateurCourant;
import ma.eniad.gestion.reclamation.domain.FenetreReclamation;
import ma.eniad.gestion.reclamation.domain.HistoriqueStatut;
import ma.eniad.gestion.reclamation.domain.Reclamation;
import ma.eniad.gestion.reclamation.domain.Statut;
import ma.eniad.gestion.reclamation.event.ReclamationEventPublisher;
import ma.eniad.gestion.reclamation.event.ReclamationPayloads;
import ma.eniad.gestion.reclamation.repository.FenetreReclamationRepository;
import ma.eniad.gestion.reclamation.repository.HistoriqueStatutRepository;
import ma.eniad.gestion.reclamation.repository.ReclamationRepository;
import ma.eniad.gestion.reclamation.web.dto.DecisionRequete;
import ma.eniad.gestion.reclamation.web.dto.ReclamationCreation;
import ma.eniad.gestion.reclamation.web.dto.ReclamationReponse;
import ma.eniad.gestion.reclamation.web.error.AccesRefuseException;
import ma.eniad.gestion.reclamation.web.error.ReclamationDejaDeposeeException;
import ma.eniad.gestion.reclamation.web.error.ReclamationHorsDelaiException;
import ma.eniad.gestion.reclamation.web.error.ReclamationIntrouvableException;
import ma.eniad.gestion.reclamation.web.error.ReponseReclamationHorsDelaiException;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/** Écritures : dépôt, prise en charge et décision. */
@Service
@Transactional
public class ReclamationService {

    /** Délai laissé à l'enseignant pour répondre. */
    private final Duration delaiReponse;

    private final ReclamationRepository reclamations;
    private final HistoriqueStatutRepository historique;
    private final FenetreReclamationRepository fenetres;
    private final NotesClient notes;
    private final ReferentielClient referentiel;
    private final ReclamationEventPublisher evenements;
    private final UtilisateurCourant utilisateur;
    private final Clock clock;

    public ReclamationService(ReclamationRepository reclamations, HistoriqueStatutRepository historique,
                              FenetreReclamationRepository fenetres, NotesClient notes,
                              ReferentielClient referentiel, ReclamationEventPublisher evenements,
                              UtilisateurCourant utilisateur, Clock clock,
                              @Value("${eniad.reclamation.delai-reponse-jours:5}") long delaiReponseJours) {
        this.reclamations = reclamations;
        this.historique = historique;
        this.fenetres = fenetres;
        this.notes = notes;
        this.referentiel = referentiel;
        this.evenements = evenements;
        this.utilisateur = utilisateur;
        this.clock = clock;
        this.delaiReponse = Duration.ofDays(delaiReponseJours);
    }

    public ReclamationReponse deposer(ReclamationCreation demande) {
        if (!utilisateur.estEtudiant()) {
            throw new AccesRefuseException("Le dépôt est réservé aux étudiants.");
        }
        String numero = utilisateur.numeroEtudiant()
                .orElseThrow(() -> new AccesRefuseException("Numéro d'étudiant absent du jeton."));
        Instant maintenant = Instant.now(clock);

        FenetreReclamation fenetre = fenetres.findById(demande.pvId())
                .orElseThrow(() -> new ReclamationHorsDelaiException("Aucune fenêtre de dépôt n'est ouverte pour ce PV."));
        if (!fenetre.estOuverteA(maintenant)) {
            throw new ReclamationHorsDelaiException(fenetre.getDateLimite());
        }
        if (reclamations.existsByEtudiantNumeroAndPvIdAndElementCode(numero, demande.pvId(), demande.elementCode())) {
            throw new ReclamationDejaDeposeeException(demande.elementCode());
        }
        BigDecimal note = notes.noteDe(numero, demande.pvId(), demande.elementCode())
                .orElseThrow(() -> new AccesRefuseException("Aucune note à vous pour cet élément dans ce PV."));
        String enseignant = referentiel.enseignantResponsable(demande.elementCode())
                .orElseThrow(() -> new AccesRefuseException("Aucun enseignant responsable connu pour cet élément."));

        Reclamation r = reclamations.save(new Reclamation(numero, demande.pvId(), demande.elementCode(), note,
                demande.motif().trim(), demande.pieceJointeDocumentId(), enseignant,
                maintenant, maintenant.plus(delaiReponse)));
        historique.save(new HistoriqueStatut(r.getId(), null, Statut.DEPOSEE, numero, maintenant));

        var evenement = new ReclamationPayloads.Deposee(r.getId(), numero, r.getPvId(), r.getElementCode(), enseignant);
        apresValidation(() -> evenements.publierDeposee(evenement));
        return ReclamationReponse.from(r);
    }

    public ReclamationReponse prendreEnCharge(Long id) {
        Reclamation r = pourEnseignantDestinataire(id);
        verifierDelaiReponse(r);

        Statut ancien = r.getStatut();
        r.prendreEnCharge();
        historique.save(new HistoriqueStatut(id, ancien, r.getStatut(), r.getEnseignantMatricule(), Instant.now(clock)));
        return ReclamationReponse.from(r);
    }

    public ReclamationReponse decider(Long id, DecisionRequete demande) {
        Reclamation r = pourEnseignantDestinataire(id);
        verifierDelaiReponse(r);

        Statut ancien = r.getStatut();
        Instant maintenant = Instant.now(clock);
        boolean acceptee = demande.decision() == DecisionRequete.Choix.ACCEPTEE;
        if (acceptee) {
            r.accepter(demande.nouvelleNote(), demande.reponse(), maintenant);
        } else {
            r.rejeter(demande.reponse(), maintenant);
        }
        historique.save(new HistoriqueStatut(id, ancien, r.getStatut(), r.getEnseignantMatricule(), maintenant));

        if (acceptee) {
            var evenement = new ReclamationPayloads.Acceptee(r.getId(), r.getEtudiantNumero(), r.getPvId(),
                    r.getElementCode(), r.getNouvelleNote(), r.getEnseignantMatricule(), r.getReponse());
            apresValidation(() -> evenements.publierAcceptee(evenement));
        } else {
            var evenement = new ReclamationPayloads.Rejetee(r.getId(), r.getEtudiantNumero(), r.getPvId(),
                    r.getElementCode(), r.getReponse());
            apresValidation(() -> evenements.publierRejetee(evenement));
        }
        return ReclamationReponse.from(r);
    }

    private void verifierDelaiReponse(Reclamation reclamation) {
        Instant maintenant = Instant.now(clock);

        if (!maintenant.isBefore(reclamation.getDateLimiteReponse())) {
            throw new ReponseReclamationHorsDelaiException();
        }
    }

    private Reclamation pourEnseignantDestinataire(Long id) {
        Reclamation r = reclamations.findById(id).orElseThrow(() -> new ReclamationIntrouvableException(id));
        boolean destinataire = utilisateur.estEnseignant()
                && utilisateur.matricule().filter(r.getEnseignantMatricule()::equals).isPresent();
        if (!destinataire) {
            throw new AccesRefuseException("Seul l'enseignant destinataire peut traiter cette réclamation.");
        }
        return r;
    }

    /** Publie seulement si la transaction est validée (tout de suite s'il n'y en a pas). */
    private void apresValidation(Runnable publication) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            publication.run();
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                publication.run();
            }
        });
    }
}

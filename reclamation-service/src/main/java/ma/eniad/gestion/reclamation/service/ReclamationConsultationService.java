package ma.eniad.gestion.reclamation.service;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import ma.eniad.gestion.reclamation.config.UtilisateurCourant;
import ma.eniad.gestion.reclamation.domain.FenetreReclamation;
import ma.eniad.gestion.reclamation.domain.HistoriqueStatut;
import ma.eniad.gestion.reclamation.domain.Reclamation;
import ma.eniad.gestion.reclamation.domain.Statut;
import ma.eniad.gestion.reclamation.repository.FenetreReclamationRepository;
import ma.eniad.gestion.reclamation.repository.HistoriqueStatutRepository;
import ma.eniad.gestion.reclamation.repository.ReclamationRepository;
import ma.eniad.gestion.reclamation.web.dto.FenetreReponse;
import ma.eniad.gestion.reclamation.web.dto.PageReponse;
import ma.eniad.gestion.reclamation.web.dto.ReclamationDetailReponse;
import ma.eniad.gestion.reclamation.web.dto.ReclamationReponse;
import ma.eniad.gestion.reclamation.web.error.AccesRefuseException;
import ma.eniad.gestion.reclamation.web.error.FenetreIntrouvableException;
import ma.eniad.gestion.reclamation.web.error.ReclamationIntrouvableException;
import ma.eniad.gestion.reclamation.web.error.TriInvalideException;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Lecture des réclamations : consultation, filtres, pagination. Aucune écriture ici. */
@Service
@Transactional(readOnly = true)
public class ReclamationConsultationService {
    
    private static final Set<String> CHAMPS_TRI = Set.of(
        "id", "dateDepot", "dateLimiteReponse", "statut", "pvId", "elementCode");
    private final ReclamationRepository reclamations;
    private final HistoriqueStatutRepository historique;
    private final FenetreReclamationRepository fenetres;
    private final UtilisateurCourant utilisateur;
    private final Clock clock;

    public ReclamationConsultationService(ReclamationRepository reclamations,
                                          HistoriqueStatutRepository historique,
                                          FenetreReclamationRepository fenetres,
                                          UtilisateurCourant utilisateur,
                                          Clock clock) {
        this.reclamations = reclamations;
        this.historique = historique;
        this.fenetres = fenetres;
        this.utilisateur = utilisateur;
        this.clock = clock;
    }

    /** GET /moi : les réclamations de l'étudiant connecté. */
    public PageReponse<ReclamationReponse> mesReclamations(Pageable pageable) {
        if (!utilisateur.estEtudiant()) {
            throw new AccesRefuseException("Cette consultation est réservée aux étudiants.");
        }
        String numero = utilisateur.numeroEtudiant()
                .orElseThrow(() -> new AccesRefuseException("Numéro d'étudiant absent du jeton."));
        verifierTri(pageable);
        return PageReponse.de(reclamations.findByEtudiantNumero(numero, pageable).map(ReclamationReponse::from));
    }

    /** GET /{id} : détail et historique, pour l'étudiant concerné, l'enseignant destinataire ou le personnel. */
    public ReclamationDetailReponse detail(Long id) {
        Reclamation r = reclamations.findById(id).orElseThrow(() -> new ReclamationIntrouvableException(id));
        if (!peutVoir(r)) {
            throw new AccesRefuseException("Vous n'avez pas accès à cette réclamation.");
        }
        List<HistoriqueStatut> lignes = historique.findByReclamationIdOrderByDateAsc(r.getId());
        return ReclamationDetailReponse.from(r, lignes);
    }

    /**
     * GET liste filtrée. Un enseignant ne voit que les réclamations qui lui sont adressées ;
     * la scolarité et la direction voient tout.
     */
    public PageReponse<ReclamationReponse> lister(Long pvId, Statut statut, String elementCode,
                                                  Boolean enRetard, Pageable pageable) {
        String enseignantMatricule = null;
        if (!estPersonnel()) {
            if (!utilisateur.estEnseignant()) {
                throw new AccesRefuseException("Cette liste est réservée au personnel.");
            }
            enseignantMatricule = utilisateur.matricule()
                    .orElseThrow(() -> new AccesRefuseException("Matricule absent du jeton."));
        }
        Instant enRetardA = Boolean.TRUE.equals(enRetard) ? Instant.now(clock) : null;
        var spec = ReclamationSpecifications.filtrer(pvId, statut, elementCode, enseignantMatricule, enRetardA);
        verifierTri(pageable);
        return PageReponse.de(reclamations.findAll(spec, pageable).map(ReclamationReponse::from));
    }

    /** GET /fenetres/{pvId} : dates d'ouverture et de limite du dépôt, statut du PV. */
    public FenetreReponse fenetre(Long pvId) {
        FenetreReclamation f = fenetres.findById(pvId).orElseThrow(() -> new FenetreIntrouvableException(pvId));
        return FenetreReponse.from(f);
    }

    // Le coordonnateur sera ajouté quand l'accès par filière existera.
    private boolean estPersonnel() {
        return utilisateur.estScolarite() || utilisateur.estDirection();
    }

    private void verifierTri(Pageable pageable) {
        pageable.getSort().forEach(ordre -> {
            if (!CHAMPS_TRI.contains(ordre.getProperty())) {
                throw new TriInvalideException(ordre.getProperty());
            }
        });
    }

    private boolean peutVoir(Reclamation r) {
        boolean etudiantConcerne = utilisateur.estEtudiant()
                && utilisateur.numeroEtudiant().filter(r.getEtudiantNumero()::equals).isPresent();
        boolean enseignantDestinataire = utilisateur.estEnseignant()
                && utilisateur.matricule().filter(r.getEnseignantMatricule()::equals).isPresent();
        return etudiantConcerne || enseignantDestinataire || estPersonnel();
    }
}
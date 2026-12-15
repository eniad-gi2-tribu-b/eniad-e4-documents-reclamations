package ma.eniad.gestion.reclamation.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "reclamation")
public class Reclamation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "etudiant_numero", nullable = false, length = 20)
    private String etudiantNumero;

    @Column(name = "pv_id", nullable = false)
    private Long pvId;

    @Column(name = "element_code", nullable = false, length = 20)
    private String elementCode;

    @Column(name = "note_contestee", nullable = false, precision = 4, scale = 2)
    private BigDecimal noteContestee;

    @Column(nullable = false, length = 2000)
    private String motif;

    @Column(name = "piece_jointe_document_id")
    private UUID pieceJointeDocumentId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Statut statut;

    @Column(name = "enseignant_matricule", nullable = false, length = 50)
    private String enseignantMatricule;

    @Column(name = "date_depot", nullable = false)
    private Instant dateDepot;

    @Column(name = "date_limite_reponse", nullable = false)
    private Instant dateLimiteReponse;

    @Column(length = 2000)
    private String reponse;

    @Column(name = "nouvelle_note", precision = 4, scale = 2)
    private BigDecimal nouvelleNote;

    @Column(name = "date_decision")
    private Instant dateDecision;

    protected Reclamation() {
        // requis par JPA
    }

    public Reclamation(String etudiantNumero, Long pvId, String elementCode,
                       BigDecimal noteContestee, String motif, UUID pieceJointeDocumentId,
                       String enseignantMatricule, Instant dateDepot, Instant dateLimiteReponse) {
        this.etudiantNumero = etudiantNumero;
        this.pvId = pvId;
        this.elementCode = elementCode;
        this.noteContestee = noteContestee;
        this.motif = motif;
        this.pieceJointeDocumentId = pieceJointeDocumentId;
        this.enseignantMatricule = enseignantMatricule;
        this.dateDepot = dateDepot;
        this.dateLimiteReponse = dateLimiteReponse;
        this.statut = Statut.DEPOSEE;
    }

    public Long getId() { return id; }
    public String getEtudiantNumero() { return etudiantNumero; }
    public Long getPvId() { return pvId; }
    public String getElementCode() { return elementCode; }
    public BigDecimal getNoteContestee() { return noteContestee; }
    public String getMotif() { return motif; }
    public UUID getPieceJointeDocumentId() { return pieceJointeDocumentId; }
    public Statut getStatut() { return statut; }
    public String getEnseignantMatricule() { return enseignantMatricule; }
    public Instant getDateDepot() { return dateDepot; }
    public Instant getDateLimiteReponse() { return dateLimiteReponse; }
    public String getReponse() { return reponse; }
    public BigDecimal getNouvelleNote() { return nouvelleNote; }
    public Instant getDateDecision() { return dateDecision; }
}
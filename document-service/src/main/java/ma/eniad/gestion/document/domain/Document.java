package ma.eniad.gestion.document.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/** Métadonnées d'un document. Le fichier lui-même n'est pas en base : il est désigné par cleStockage. */
@Entity
@Table(name = "document")
public class Document {

    // Attribué au moment de l'enregistrement : null tant que le document n'est pas sauvegardé.
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private TypeDocument type;

    @Column(name = "annee_universitaire", nullable = false, length = 9)
    private String anneeUniversitaire;

    @Column(name = "pv_id")
    private Long pvId;

    @Column(name = "etudiant_numero", length = 20)
    private String etudiantNumero;

    @Column(nullable = false)
    private int version;

    @Column(name = "nom_fichier", nullable = false)
    private String nomFichier;

    @Column(name = "type_mime", nullable = false, length = 100)
    private String typeMime;

    @Column(name = "taille_octets", nullable = false)
    private long tailleOctets;

    @Column(nullable = false, length = 64)
    private String sha256;

    @Column(name = "cle_stockage", nullable = false, length = 500)
    private String cleStockage;

    @Column(name = "date_generation", nullable = false)
    private Instant dateGeneration;

    @Column(name = "genere_par", nullable = false, length = 100)
    private String generePar;

    @Column(nullable = false)
    private boolean archive;

    protected Document() {
        // requis par JPA
    }

    public Document(TypeDocument type, String anneeUniversitaire, Long pvId, String etudiantNumero,
                    int version, String nomFichier, String typeMime, long tailleOctets,
                    String sha256, String cleStockage, Instant dateGeneration, String generePar) {
        this.type = type;
        this.anneeUniversitaire = anneeUniversitaire;
        this.pvId = pvId;
        this.etudiantNumero = etudiantNumero;
        this.version = version;
        this.nomFichier = nomFichier;
        this.typeMime = typeMime;
        this.tailleOctets = tailleOctets;
        this.sha256 = sha256;
        this.cleStockage = cleStockage;
        this.dateGeneration = dateGeneration;
        this.generePar = generePar;
        this.archive = false;
    }

    public UUID getId() { return id; }
    public TypeDocument getType() { return type; }
    public String getAnneeUniversitaire() { return anneeUniversitaire; }
    public Long getPvId() { return pvId; }
    public String getEtudiantNumero() { return etudiantNumero; }
    public int getVersion() { return version; }
    public String getNomFichier() { return nomFichier; }
    public String getTypeMime() { return typeMime; }
    public long getTailleOctets() { return tailleOctets; }
    public String getSha256() { return sha256; }
    public String getCleStockage() { return cleStockage; }
    public Instant getDateGeneration() { return dateGeneration; }
    public String getGenerePar() { return generePar; }
    public boolean isArchive() { return archive; }
}

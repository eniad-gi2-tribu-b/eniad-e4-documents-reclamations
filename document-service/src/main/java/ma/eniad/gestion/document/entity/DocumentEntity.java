package ma.eniad.gestion.document.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "document")
public class DocumentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String type;

    @Column(name = "type_mime", nullable = false)
    private String typeMime;

    @Column(name = "pv_id")
    private Long pvId;

    @Column(name = "nom_fichier")
    private String nomFichier;

    @Column(name = "cle_stockage", nullable = false)
    private String cleStockage;

    @Column(name = "taille_octets", nullable = false)
    private Long tailleOctets;

    @Column(name = "sha256", nullable = false)
    private String sha256;

    @Column(name = "genere_par")
    private String generePar;

    @Column(name = "annee_universitaire", nullable = false)
    private String anneeUniversitaire;

    @Column(name = "version", nullable = false)
    private Integer version;

    @Column(name = "date_generation", nullable = false)
    private Instant dateGeneration;

    @Column(nullable = false)
    private boolean archive = false;

    public DocumentEntity() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getTypeMime() { return typeMime; }
    public void setTypeMime(String typeMime) { this.typeMime = typeMime; }

    public Long getPvId() { return pvId; }
    public void setPvId(Long pvId) { this.pvId = pvId; }

    public String getNomFichier() { return nomFichier; }
    public void setNomFichier(String nomFichier) { this.nomFichier = nomFichier; }

    public String getCleStockage() { return cleStockage; }
    public void setCleStockage(String cleStockage) { this.cleStockage = cleStockage; }

    public Long getTailleOctets() { return tailleOctets; }
    public void setTailleOctets(Long tailleOctets) { this.tailleOctets = tailleOctets; }

    public String getSha256() { return sha256; }
    public void setSha256(String sha256) { this.sha256 = sha256; }

    public String getGenerePar() { return generePar; }
    public void setGenerePar(String generePar) { this.generePar = generePar; }

    public String getAnneeUniversitaire() { return anneeUniversitaire; }
    public void setAnneeUniversitaire(String anneeUniversitaire) { this.anneeUniversitaire = anneeUniversitaire; }

    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }

    public Instant getDateGeneration() { return dateGeneration; }
    public void setDateGeneration(Instant dateGeneration) { this.dateGeneration = dateGeneration; }

    public boolean isArchive() { return archive; }
    public void setArchive(boolean archive) { this.archive = archive; }
}
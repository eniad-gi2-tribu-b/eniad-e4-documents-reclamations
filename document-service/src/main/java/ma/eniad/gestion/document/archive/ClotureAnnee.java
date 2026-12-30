package ma.eniad.gestion.document.archive;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.time.Instant;
import org.springframework.data.domain.Persistable;

@Entity
@Table(name = "cloture_annee")
public class ClotureAnnee implements Persistable<String> {

    @Id
    @Column(name = "annee_universitaire", nullable = false, length = 9)
    private String anneeUniversitaire;

    @Column(name = "date_cloture", nullable = false)
    private Instant dateCloture;

    @Column(name = "cloturee_par", nullable = false, length = 100)
    private String clotureePar;

    @Column(name = "nombre_documents", nullable = false)
    private int nombreDocuments;

    // L'identifiant est fourni par nous : sans ce drapeau, save() écraserait une clôture existante.
    @Transient
    private boolean nouvelle = true;

    protected ClotureAnnee() {
    }

    public ClotureAnnee(String anneeUniversitaire, String clotureePar, int nombreDocuments) {
        this.anneeUniversitaire = anneeUniversitaire;
        this.clotureePar = clotureePar;
        this.nombreDocuments = nombreDocuments;
        this.dateCloture = Instant.now();
    }

    @PostLoad
    @PostPersist
    void marquerEnregistree() {
        this.nouvelle = false;
    }

    @Override
    public String getId() { return anneeUniversitaire; }

    @Override
    public boolean isNew() { return nouvelle; }

    public String getAnneeUniversitaire() { return anneeUniversitaire; }
    public Instant getDateCloture() { return dateCloture; }
    public String getClotureePar() { return clotureePar; }
    public int getNombreDocuments() { return nombreDocuments; }
}

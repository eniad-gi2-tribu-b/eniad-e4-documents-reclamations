package ma.eniad.gestion.reclamation.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;


@Entity
@Table(name = "fenetre_reclamation")
public class FenetreReclamation {

   
    public static final String STATUT_PV_PROVISOIRE = "PROVISOIRE";

    @Id
    @Column(name = "pv_id")
    private Long pvId;

    @Column(name = "annee_universitaire", nullable = false, length = 9)
    private String anneeUniversitaire;

    @Column(name = "semestre_code", nullable = false, length = 10)
    private String semestreCode;

    @Column(name = "date_ouverture", nullable = false)
    private Instant dateOuverture;

    @Column(name = "date_limite", nullable = false)
    private Instant dateLimite;

    @Column(name = "statut_pv", nullable = false, length = 20)
    private String statutPv;

    @Column(name = "date_dernier_evenement", nullable = false)
    private Instant dateDernierEvenement;

    protected FenetreReclamation() {
        // requis par JPA
    }

    public FenetreReclamation(Long pvId, String anneeUniversitaire, String semestreCode,
                              Instant dateOuverture, Instant dateLimite, String statutPv) {
        this.pvId = pvId;
        this.anneeUniversitaire = anneeUniversitaire;
        this.semestreCode = semestreCode;
        this.dateOuverture = dateOuverture;
        this.dateLimite = dateLimite;
        this.statutPv = statutPv;
        this.dateDernierEvenement = dateOuverture;
    }


    public boolean estOuverteA(Instant maintenant) {
        return STATUT_PV_PROVISOIRE.equals(statutPv)
                && !maintenant.isBefore(dateOuverture)
                && maintenant.isBefore(dateLimite);
    }

    public boolean appliquerEvenement(Instant dateEvenement, String nouveauStatutPv) {
        if (!dateEvenement.isAfter(dateDernierEvenement)) {
            return false;
        }

        this.dateDernierEvenement = dateEvenement;
        this.statutPv = nouveauStatutPv;

        return true;
    }

    
    public void mettreAJour(Instant nouvelleDateLimite, String nouveauStatutPv) {
        this.dateLimite = nouvelleDateLimite;
        this.statutPv = nouveauStatutPv;
    }

    public Long getPvId() { return pvId; }
    public String getAnneeUniversitaire() { return anneeUniversitaire; }
    public String getSemestreCode() { return semestreCode; }
    public Instant getDateOuverture() { return dateOuverture; }
    public Instant getDateLimite() { return dateLimite; }
    public String getStatutPv() { return statutPv; }
    public Instant getDateDernierEvenement() {
        return dateDernierEvenement;
    }
}
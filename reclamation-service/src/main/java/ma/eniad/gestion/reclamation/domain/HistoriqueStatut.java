package ma.eniad.gestion.reclamation.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;


@Entity
@Table(name = "historique_statut")
public class HistoriqueStatut {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reclamation_id", nullable = false)
    private Long reclamationId;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "ancien_statut", length = 20)
    private Statut ancienStatut;

    @Enumerated(EnumType.STRING)
    @Column(name = "nouveau_statut", nullable = false, length = 20)
    private Statut nouveauStatut;

    @Column(nullable = false, length = 100)
    private String auteur;

    @Column(name = "date_changement", nullable = false)
    private Instant date;

    protected HistoriqueStatut() {
       
    }

    public HistoriqueStatut(Long reclamationId, Statut ancienStatut, Statut nouveauStatut,
                            String auteur, Instant date) {
        this.reclamationId = reclamationId;
        this.ancienStatut = ancienStatut;
        this.nouveauStatut = nouveauStatut;
        this.auteur = auteur;
        this.date = date;
    }

    public Long getId() { return id; }
    public Long getReclamationId() { return reclamationId; }
    public Statut getAncienStatut() { return ancienStatut; }
    public Statut getNouveauStatut() { return nouveauStatut; }
    public String getAuteur() { return auteur; }
    public Instant getDate() { return date; }
}
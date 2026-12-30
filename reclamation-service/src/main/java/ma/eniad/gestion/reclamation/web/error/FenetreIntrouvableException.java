package ma.eniad.gestion.reclamation.web.error;

import org.springframework.http.HttpStatus;

// 404 - aucune fenêtre de réclamation pour ce PV 
public class FenetreIntrouvableException extends ReclamationException {

    public static final String CODE = "FENETRE_INTROUVABLE";

    public FenetreIntrouvableException(Long pvId) {
        super(HttpStatus.NOT_FOUND, CODE, "Fenêtre de réclamation introuvable",
                "Aucune fenêtre de réclamation n'existe pour le PV " + pvId + ".");
    }
}
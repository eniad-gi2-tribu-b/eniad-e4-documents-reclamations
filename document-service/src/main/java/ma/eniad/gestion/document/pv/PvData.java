package ma.eniad.gestion.document.pv;

import java.time.LocalDate;
import java.util.List;

/**
 * Données d'un PV de délibération, telles que document-service en a besoin.
 * Indépendant du JSON de notes-service (voir client.DeliberationReponse).
 * Seuls pvId, statut et anneeUniversitaire sont toujours présents ; les listes peuvent être vides.
 */
public record PvData(Long pvId, String numeroPv, StatutPv statut, String anneeUniversitaire, String filiere,
                     String semestre, String objet, String session, LocalDate dateEdition,
                     List<ElementPv> elements, List<LignePv> lignes, List<DecisionJury> decisions) {

    public PvData {
        elements = List.copyOf(elements);
        lignes = List.copyOf(lignes);
        decisions = List.copyOf(decisions);
    }
}

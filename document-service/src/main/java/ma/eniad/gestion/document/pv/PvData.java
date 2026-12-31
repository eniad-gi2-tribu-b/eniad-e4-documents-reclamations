package ma.eniad.gestion.document.pv;

import java.time.LocalDate;
import java.util.List;

/**
 * Données d'un PV de délibération, telles que document-service en a besoin.
 * Indépendant du JSON de notes-service (voir client.DeliberationReponse).
 */
public record PvData(Long pvId, StatutPv statut, String anneeUniversitaire, String filiere, String semestre,
                     String session, LocalDate dateDeliberation, List<String> jury, List<LignePv> lignes) {

    public PvData {
        jury = List.copyOf(jury);
        lignes = List.copyOf(lignes);
    }
}

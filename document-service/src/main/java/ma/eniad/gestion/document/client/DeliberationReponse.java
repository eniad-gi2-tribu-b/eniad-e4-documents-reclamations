package ma.eniad.gestion.document.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import ma.eniad.gestion.document.pv.DecisionJury;
import ma.eniad.gestion.document.pv.ElementPv;
import ma.eniad.gestion.document.pv.LignePv;
import ma.eniad.gestion.document.pv.NoteElement;
import ma.eniad.gestion.document.pv.PvData;
import ma.eniad.gestion.document.pv.StatutPv;
import ma.eniad.gestion.document.web.error.NotesServiceIndisponibleException;
import ma.eniad.gestion.document.web.error.PvNonPublieException;

/**
 * JSON de GET /api/pv/{id}/deliberation, au format confirmé par l'équipe de notes-service
 * (exemple : src/test/resources/notes-service/deliberation-exemple.json).
 * Les champs dont le PV n'a pas besoin (divergences, synthese...) sont ignorés.
 * Si le JSON change, seule cette classe est à modifier.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
record DeliberationReponse(String statut, String numeroPv, String anneeUniversitaire, String filiereCode,
                           String semestre, String objetElp, Integer session, List<Element> elements,
                           List<Ligne> lignes, List<Decision> decisions) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Element(String code, String libelle) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Ligne(String numero, String nom, String prenom, BigDecimal moyenne, String resultat, String mention,
                 List<Note> notes) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Note(String elementCode, BigDecimal valeur, String resultat, BigDecimal pointsJury) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Decision(String numero, String elementCode, String decision, BigDecimal pointsJury, String motif) {
    }

    /**
     * Des champs peuvent être vides, sauf le statut, l'année (obligatoire dans la table document) et la
     * liste des étudiants : sans eux, on refuse plutôt que de produire un PV faux.
     */
    PvData versPvData(Long pvId, LocalDate dateEdition) {
        StatutPv statutPv = versStatut(pvId);
        if (anneeUniversitaire == null || !anneeUniversitaire.matches("\\d{4}-\\d{4}")) {
            throw NotesServiceIndisponibleException.champInexploitable(pvId, "anneeUniversitaire");
        }
        if (lignes == null) {
            throw NotesServiceIndisponibleException.champInexploitable(pvId, "lignes");
        }
        return new PvData(pvId, numeroPv, statutPv, anneeUniversitaire, filiereCode, semestre, objetElp,
                session == null ? null : session.toString(), dateEdition,
                convertir(elements, e -> new ElementPv(e.code(), e.libelle())),
                convertir(lignes, l -> new LignePv(l.numero(), l.nom(), l.prenom(), l.moyenne(), l.resultat(),
                        l.mention(), convertir(l.notes(), n -> new NoteElement(n.elementCode(), n.valeur(),
                                n.resultat(), n.pointsJury())))),
                convertir(decisions, d -> new DecisionJury(d.numero(), d.elementCode(), d.decision(),
                        d.pointsJury(), d.motif())));
    }

    private StatutPv versStatut(Long pvId) {
        return switch (statut == null ? "" : statut) {
            case "PUBLIE" -> StatutPv.PROVISOIRE;
            case "DEFINITIF" -> StatutPv.DEFINITIF;
            case "IMPORTE", "VERIFIE", "DELIBERE" -> throw new PvNonPublieException(pvId, statut);
            default -> throw NotesServiceIndisponibleException.champInexploitable(pvId, "statut");
        };
    }

    private static <S, C> List<C> convertir(List<S> liste, Function<S, C> conversion) {
        return liste == null ? List.of() : liste.stream().filter(Objects::nonNull).map(conversion).toList();
    }
}

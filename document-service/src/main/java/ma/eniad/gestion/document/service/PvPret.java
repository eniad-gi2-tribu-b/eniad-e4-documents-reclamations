package ma.eniad.gestion.document.service;

import ma.eniad.gestion.document.domain.Document;

/** Un PV généré : le PDF à stocker, et le Document à enregistrer ensuite (pas encore en base). */
public record PvPret(byte[] contenu, Document document) {
}

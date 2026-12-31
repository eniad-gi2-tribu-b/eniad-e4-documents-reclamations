package ma.eniad.gestion.document.client;

import ma.eniad.gestion.document.pv.PvData;

/** Lecture des PV de délibération dans notes-service. */
public interface NotesClient {

    /**
     * @throws ma.eniad.gestion.document.web.error.PvNonPublieException si le PV n'est ni publié ni définitif (409)
     * @throws ma.eniad.gestion.document.web.error.JetonRefuseException si notes-service refuse le jeton (401)
     * @throws ma.eniad.gestion.document.web.error.AccesRefuseException si l'utilisateur n'a pas le bon rôle (403)
     * @throws ma.eniad.gestion.document.web.error.PvIntrouvableException si le PV n'existe pas (404)
     * @throws ma.eniad.gestion.document.web.error.NotesServiceIndisponibleException si notes-service
     *         est en panne ou répond de façon inexploitable (503)
     */
    PvData deliberation(Long pvId);
}

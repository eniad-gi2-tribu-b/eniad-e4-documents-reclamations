CREATE TABLE reclamation (
    id                      BIGSERIAL PRIMARY KEY,
    etudiant_numero         VARCHAR(20)   NOT NULL,
    pv_id                   BIGINT        NOT NULL,
    element_code            VARCHAR(20)   NOT NULL,
    note_contestee          NUMERIC(4,2)  NOT NULL,
    motif                   VARCHAR(2000) NOT NULL,
    piece_jointe_document_id UUID,
    statut                  VARCHAR(20)   NOT NULL,
    enseignant_matricule    VARCHAR(50)   NOT NULL,
    date_depot              TIMESTAMP WITH TIME ZONE NOT NULL,
    date_limite_reponse     TIMESTAMP WITH TIME ZONE NOT NULL,
    reponse                 VARCHAR(2000),
    nouvelle_note           NUMERIC(4,2),
    date_decision           TIMESTAMP WITH TIME ZONE,
    CONSTRAINT uq_reclamation_etudiant_pv_element UNIQUE (etudiant_numero, pv_id, element_code)
);

CREATE TABLE historique_statut (
    id                BIGSERIAL PRIMARY KEY,
    reclamation_id    BIGINT       NOT NULL REFERENCES reclamation(id),
    ancien_statut     VARCHAR(20),
    nouveau_statut    VARCHAR(20)  NOT NULL,
    auteur            VARCHAR(100) NOT NULL,
    date_changement   TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE fenetre_reclamation (
    pv_id               BIGINT PRIMARY KEY,
    annee_universitaire VARCHAR(9)  NOT NULL,
    semestre_code       VARCHAR(10) NOT NULL,
    date_ouverture      TIMESTAMP WITH TIME ZONE NOT NULL,
    date_limite         TIMESTAMP WITH TIME ZONE NOT NULL,
    statut_pv           VARCHAR(20) NOT NULL
);
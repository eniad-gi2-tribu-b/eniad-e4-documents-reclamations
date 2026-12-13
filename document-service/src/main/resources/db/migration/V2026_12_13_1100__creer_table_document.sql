CREATE TABLE document (
    id                  UUID PRIMARY KEY,
    type                VARCHAR(40)  NOT NULL,
    annee_universitaire VARCHAR(9)   NOT NULL,
    pv_id               BIGINT,
    etudiant_numero     VARCHAR(20),
    version             INTEGER      NOT NULL,
    nom_fichier         VARCHAR(255) NOT NULL,
    type_mime           VARCHAR(100) NOT NULL,
    taille_octets       BIGINT       NOT NULL,
    sha256              VARCHAR(64)  NOT NULL,
    cle_stockage        VARCHAR(500) NOT NULL,
    date_generation     TIMESTAMP WITH TIME ZONE NOT NULL,
    genere_par          VARCHAR(100) NOT NULL,
    archive             BOOLEAN      NOT NULL DEFAULT FALSE
);
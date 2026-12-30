CREATE TABLE cloture_annee (
    annee_universitaire VARCHAR(9)   PRIMARY KEY,
    date_cloture        TIMESTAMP WITH TIME ZONE NOT NULL,
    cloturee_par        VARCHAR(100) NOT NULL,
    nombre_documents    INTEGER      NOT NULL
);

CREATE INDEX idx_document_annee ON document (annee_universitaire);

ALTER TABLE fenetre_reclamation
ADD COLUMN date_dernier_evenement TIMESTAMP WITH TIME ZONE;

UPDATE fenetre_reclamation
SET date_dernier_evenement = date_ouverture;

ALTER TABLE fenetre_reclamation
ALTER COLUMN date_dernier_evenement SET NOT NULL;
-- Deux générations simultanées du même PV ne peuvent pas obtenir le même numéro de version.
-- Limité aux PV : les autres types (pièces jointes, relevés...) ne suivent pas cette règle.
CREATE UNIQUE INDEX uk_document_pv_version
    ON document (type, pv_id, version)
    WHERE type IN ('PV_PROVISOIRE', 'PV_DEFINITIF');

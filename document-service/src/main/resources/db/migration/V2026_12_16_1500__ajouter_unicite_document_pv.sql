ALTER TABLE document
    ADD CONSTRAINT uk_document_type_pv_version UNIQUE (type, pv_id, version);

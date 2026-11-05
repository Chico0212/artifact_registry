--liquibase formatted sql

--changeset francisco.neto:03-evolui-artifact
-- type: linhas legadas recebem 'unknown'; o default é removido em seguida para novos inserts exigirem o valor.
-- sha256 e size_bytes: nulos para legado. Fazer backfill pelo storage e depois um changeset novo com SET NOT NULL.
-- deprecated_at / deleted_at: nulo = estado normal. Mantêm quem e quando (auditoria).
ALTER TABLE artifact
    ADD COLUMN type          VARCHAR(100) NOT NULL DEFAULT 'unknown',
    ADD COLUMN sha256        CHAR(64),
    ADD COLUMN size_bytes    BIGINT,
    ADD COLUMN deprecated_at TIMESTAMPTZ,
    ADD COLUMN deprecated_by VARCHAR(100),
    ADD COLUMN deleted_at    TIMESTAMPTZ,
    ADD COLUMN deleted_by    VARCHAR(100);

ALTER TABLE artifact ALTER COLUMN type DROP DEFAULT;

CREATE INDEX ix_artifact_type ON artifact (type);
--rollback DROP INDEX ix_artifact_type;
--rollback ALTER TABLE artifact DROP COLUMN type, DROP COLUMN sha256, DROP COLUMN size_bytes, DROP COLUMN deprecated_at, DROP COLUMN deprecated_by, DROP COLUMN deleted_at, DROP COLUMN deleted_by;

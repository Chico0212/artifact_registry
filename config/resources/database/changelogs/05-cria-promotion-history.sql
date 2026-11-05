--liquibase formatted sql

--changeset francisco.neto:05-cria-promotion-history
-- Sem FK para artifact, de propósito: remover uma versão sensível não pode apagar a auditoria.
-- old_version é nula na primeira promoção do canal.
-- operation: UPLOAD | PROMOTE | ROLLBACK
CREATE TABLE promotion_history (
    id          BIGSERIAL    NOT NULL,
    artifact_id VARCHAR(100) NOT NULL,
    channel     VARCHAR(20)  NOT NULL,
    old_version VARCHAR(50),
    new_version VARCHAR(50)  NOT NULL,
    operation   VARCHAR(20)  NOT NULL,
    actor       VARCHAR(100) NOT NULL,
    reason      VARCHAR(500),
    changed_at  TIMESTAMPTZ  NOT NULL,
    CONSTRAINT pk_promotion_history PRIMARY KEY (id)
);

CREATE INDEX ix_promotion_history_lookup
    ON promotion_history (artifact_id, channel, changed_at DESC);

-- Linha-base para o que já estava promovido antes desta migração.
INSERT INTO promotion_history (artifact_id, channel, old_version, new_version, operation, actor, reason, changed_at)
SELECT artifact_id, channel, NULL, version, 'UPLOAD', 'migracao', 'Carga inicial a partir de stable_version', last_modified_date
FROM channel_version;
--rollback DROP TABLE promotion_history;

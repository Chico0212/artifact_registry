--liquibase formatted sql

--changeset francisco.neto:04-cria-channel-version
-- Cada artefato aponta para no máximo uma versão por canal.
-- channel guarda o nome do enum (NIGHTLY | BETA | STABLE). Sem CHECK de propósito:
-- novo canal = nova linha no enum, sem migração.
CREATE TABLE channel_version (
    artifact_id        VARCHAR(100) NOT NULL,
    channel            VARCHAR(20)  NOT NULL,
    version            VARCHAR(50)  NOT NULL,
    last_modified_date TIMESTAMPTZ  NOT NULL,
    CONSTRAINT pk_channel_version PRIMARY KEY (artifact_id, channel),
    CONSTRAINT fk_channel_version_artifact FOREIGN KEY (artifact_id, version)
        REFERENCES artifact (id, version)
);

-- Usado para saber se alguma versão está apontada por um canal (bloqueio de remoção).
CREATE INDEX ix_channel_version_artifact_version ON channel_version (artifact_id, version);

INSERT INTO channel_version (artifact_id, channel, version, last_modified_date)
SELECT artifact_id, 'STABLE', version, last_modified_date
FROM stable_version;

DROP TABLE stable_version;
--rollback CREATE TABLE stable_version (artifact_id VARCHAR(100) NOT NULL, version VARCHAR(50) NOT NULL, last_modified_date TIMESTAMPTZ NOT NULL, CONSTRAINT pk_stable_version PRIMARY KEY (artifact_id), CONSTRAINT fk_stable_version_artifact FOREIGN KEY (artifact_id, version) REFERENCES artifact (id, version));
--rollback INSERT INTO stable_version (artifact_id, version, last_modified_date) SELECT artifact_id, version, last_modified_date FROM channel_version WHERE channel = 'STABLE';
--rollback DROP TABLE channel_version;

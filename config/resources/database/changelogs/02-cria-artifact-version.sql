--liquibase formatted sql

--changeset francisco.neto:02-cria-artifact-version
CREATE TABLE artifact_version (
    artifact_id        VARCHAR(100) NOT NULL,
    version            VARCHAR(50)  NOT NULL,
    object_key         VARCHAR(500) NOT NULL,
    artifact_timestamp TIMESTAMPTZ  NOT NULL,
    CONSTRAINT pk_artifact_version PRIMARY KEY (artifact_id, version),
    CONSTRAINT fk_artifact_version_artifact FOREIGN KEY (artifact_id)
        REFERENCES artifact (id)
);
--rollback DROP TABLE artifact_version;
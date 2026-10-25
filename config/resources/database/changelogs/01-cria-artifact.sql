--liquibase formatted sql

--changeset francisco.neto:01-cria-artifact
CREATE TABLE artifact (
    id                 VARCHAR(100) NOT NULL,
    version            VARCHAR(50)  NOT NULL,
    extension          VARCHAR(20),
    object_key         VARCHAR(500) NOT NULL,
    artifact_timestamp TIMESTAMPTZ  NOT NULL,
    CONSTRAINT pk_artifact PRIMARY KEY (id, version)
);
--rollback DROP TABLE artifact;
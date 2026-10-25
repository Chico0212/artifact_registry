--liquibase formatted sql

--changeset francisco.neto:03-cria-stable-version
CREATE TABLE stable_version (
    artifact_id        VARCHAR(100) NOT NULL,
    version            VARCHAR(50)  NOT NULL,
    last_modified_date TIMESTAMPTZ  NOT NULL,
    CONSTRAINT pk_stable_version PRIMARY KEY (artifact_id),
    CONSTRAINT fk_stable_version_version FOREIGN KEY (artifact_id, version)
        REFERENCES artifact_version (artifact_id, version)
);
--rollback DROP TABLE stable_version;
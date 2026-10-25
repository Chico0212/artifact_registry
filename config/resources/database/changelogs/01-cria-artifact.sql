--liquibase formatted sql

--changeset francisco.neto:01-cria-artifact
CREATE TABLE artifact (
    id        VARCHAR(100) NOT NULL,
    extension VARCHAR(20),
    CONSTRAINT pk_artifact PRIMARY KEY (id)
);
--rollback DROP TABLE artifact;

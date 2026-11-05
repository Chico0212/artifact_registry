--liquibase formatted sql

--changeset francisco.neto:06-cria-outbox-event
-- OPCIONAL: só inclua no changelog se a decisão D1 (outbox) for "agora".
-- O evento é gravado na mesma transação da promoção; um publicador envia ao Kafka e marca published_at.
-- id (sequencial) define a ordem de publicação; event_id é o eventId do payload (idempotência do consumidor).
-- aggregate_id é a chave da mensagem Kafka (artifactId). type e channel viram headers.
CREATE TABLE outbox_event (
    id           BIGSERIAL    NOT NULL,
    event_id     UUID         NOT NULL,
    aggregate_id VARCHAR(100) NOT NULL,
    type         VARCHAR(100) NOT NULL,
    channel      VARCHAR(20)  NOT NULL,
    payload      JSONB        NOT NULL,
    created_at   TIMESTAMPTZ  NOT NULL,
    published_at TIMESTAMPTZ,
    CONSTRAINT pk_outbox_event PRIMARY KEY (id),
    CONSTRAINT uq_outbox_event_event_id UNIQUE (event_id)
);

CREATE INDEX ix_outbox_event_pending ON outbox_event (id) WHERE published_at IS NULL;
--rollback DROP TABLE outbox_event;

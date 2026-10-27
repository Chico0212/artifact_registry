```mermaid
---
config:
  layout: dagre
  look: neo
  theme: base
---
erDiagram
    ARTIFACT {
        string ID PK
        string VERSION PK
        string TYPE "livre, definido pelo cliente"
        string EXTENSION
        string OBJECT_KEY
        timestamp ARTIFACT_TIMESTAMP
        string SHA256 "calculado pelo registry"
        bigint SIZE_BYTES
        timestamp DEPRECATED_AT "nulo = nao deprecada"
        string DEPRECATED_BY
        timestamp DELETED_AT "nulo = nao removida (tombstone)"
        string DELETED_BY
    }

    CHANNEL_VERSION {
        string ARTIFACT_ID PK, FK
        string CHANNEL PK "NIGHTLY | BETA | STABLE"
        string VERSION FK
        timestamp LAST_MODIFIED_DATE
    }

    PROMOTION_HISTORY {
        bigint ID PK
        string ARTIFACT_ID "sem FK"
        string CHANNEL
        string OLD_VERSION "nulo na primeira promocao"
        string NEW_VERSION
        string OPERATION "UPLOAD | PROMOTE | ROLLBACK"
        string ACTOR
        string REASON
        timestamp CHANGED_AT
    }

    OUTBOX_EVENT {
        bigint ID PK
        uuid EVENT_ID UK
        string AGGREGATE_ID "artifactId, chave Kafka"
        string TYPE "header Kafka"
        string CHANNEL "header Kafka"
        jsonb PAYLOAD
        timestamp CREATED_AT
        timestamp PUBLISHED_AT "nulo = pendente"
    }

    ARTIFACT ||--o{ CHANNEL_VERSION : "e apontada por"
    ARTIFACT ||..o{ PROMOTION_HISTORY : "auditada em (sem FK)"
    PROMOTION_HISTORY ||..o| OUTBOX_EVENT : "gera (opcional)"
```
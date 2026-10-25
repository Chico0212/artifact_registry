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
        string EXTENSION
    }

    ARTIFACT_VERSION {
        string ARTIFACT_ID PK, FK
        string VERSION PK
        string OBJECT_KEY
        timestamp ARTIFACT_TIMESTAMP
    }

    STABLE_VERSION {
        string ARTIFACT_ID PK, FK
        string VERSION FK
        timestamp LAST_MODIFIED_DATE
    }

    ARTIFACT ||--o{ ARTIFACT_VERSION : "possui"
    ARTIFACT_VERSION |o--|| STABLE_VERSION : "é a estável de"
```
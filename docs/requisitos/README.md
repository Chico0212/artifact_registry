# Artifact Registry — Requisitos

Sistema de gerenciamento de artefatos de propósito geral, **on-premises**. O cliente sobe artefatos (jar, plugin do 4DFe, imagem etc.) e integra via API. O sistema é agnóstico ao tipo de artefato e ao consumidor.

> Este documento substitui a versão anterior. O termo "plugin" do README antigo passa a ser **artefato**.

## Glossário

| Termo | Definição |
|---|---|
| **Artefato** | Item identificado por um `id` definido pelo cliente (ex.: `plugin-nfe`). |
| **Versão** | Publicação imutável de um artefato, identificada por `id + version`. Ambos são gerados pelo cliente. |
| **Tipo (`type`)** | String livre do cliente que classifica o artefato (jar, plugin, imagem...). Não faz parte da identidade e não tem lista fechada. |
| **Canal** | Ponteiro móvel que aponta para exatamente uma versão de um artefato. Canais fixos: `NIGHTLY`, `BETA`, `STABLE`. Analogia: tag `latest` do Docker. |
| **Promoção** | Apontar um canal para uma versão existente. Upload, promoção manual e rollback são promoções. |
| **Rollback** | Promoção de um canal para a versão que ele apontava antes. |
| **Tombstone** | Registro mantido após a remoção de uma versão (conteúdo apagado, metadados preservados). |

## Requisitos funcionais

### Versionamento e upload

- **RF01** — Armazenar o conteúdo no object storage e os metadados no banco SQL.
- **RF02** — Versões são **imutáveis**. Subir `id + version` já existente (inclusive removida) gera erro (`DuplicateArtifactException`) e **nunca** altera nem apaga o conteúdo existente.
- **RF03** — `id` e `version` são gerados pelo cliente e validados na borda, sem sanitização silenciosa:
    - `id`: `^[A-Za-z0-9][A-Za-z0-9._-]{0,99}$`
    - `version`: `^[A-Za-z0-9][A-Za-z0-9._+-]{0,49}$` (permite `1.4.0-rc1`, `1.4.0+build7`)
    - `extension`: `^[A-Za-z0-9]+(\.[A-Za-z0-9]+)*$`, máximo 20 caracteres (permite `tar.gz`)
    - `type`: obrigatório, não vazio, máximo 100 caracteres
- **RF04** — O conteúdo não pode ser vazio. Não há validação do conteúdo em si.
- **RF05** — O registry calcula o **SHA-256** e o tamanho durante o upload. O cliente pode enviar um SHA-256 esperado; se divergir, o upload é recusado.
- **RF06** — `type` é persistido e imutável, como o resto da versão.

### Canais e promoção

- **RF07** — Canais fixos (`NIGHTLY`, `BETA`, `STABLE`), representados por enum no código. Cada artefato tem no máximo uma versão por canal. Canais além desses são resolvidos com qualificadores na string da versão.
- **RF08** — **Todo upload promove a versão para um canal**. O padrão é `STABLE`.
- **RF09** — Qualquer versão existente pode ser promovida para qualquer canal. **Não há ordem obrigatória** (ex.: beta antes de stable).
- **RF10** — Uma promoção só é aceita se a versão existe, não foi removida e o conteúdo está no storage.
- **RF11** — Promover uma versão `deprecated` exige confirmação explícita.
- **RF12** — Promoções concorrentes no mesmo canal usam controle otimista (a promoção informa a versão atual esperada; se mudou, falha com conflito).
- **RF13** — Promover a versão que o canal já aponta é uma operação idempotente: não gera histórico nem notificação.

### Rollback

- **RF14** — O rollback é **por canal**: voltar o `STABLE` não altera o `BETA`.
- **RF15** — O rollback "para a anterior" usa o **histórico de promoções** do canal (`old_version` da última entrada), nunca a ordenação das strings de versão.
- **RF16** — Voltar para uma versão específica é uma promoção comum (RF09).
- **RF17** — Se a versão anterior não existe, foi removida ou não há anterior, o rollback falha com erro explícito.

### Download e consulta

- **RF18** — O download aceita `versão` **ou** `canal`, nunca os dois. Sem nenhum dos dois, usa o canal `STABLE`.
- **RF19** — O download devolve o SHA-256 junto do conteúdo, para o consumidor verificar a integridade.
- **RF20** — A API expõe metadados e conteúdo: listar artefatos (paginado, filtro por `type`), listar versões, versão atual por canal e histórico de promoções.
- **RF21** — Versões removidas não podem ser baixadas nem promovidas.

### Ciclo de vida

- **RF22** — Uma versão pode ser marcada como `deprecated`. É puramente informativo: aparece nos metadados e na interface, não bloqueia download.
- **RF23** — Uma versão pode ser **removida** (ex.: conteúdo sensível versionado por engano). O conteúdo é apagado e o registro permanece como tombstone, então o mesmo `id + version` não pode ser reutilizado.
- **RF24** — A remoção é bloqueada se algum canal aponta para a versão. Para removê-la, primeiro promova outra.
- **RF25** — A remoção de um artefato inteiro (todas as versões) está **fora do escopo**.
- **RF26** — Não há update de versão. O CRUD completo do README antigo foi descartado, pois versões são imutáveis.
- **RF27** — Por padrão, todas as versões são guardadas para sempre. A retenção é configurável por instalação (foco no `NIGHTLY`), pois cada cliente arca com o próprio storage.

### Auditoria

- **RF28** — Toda promoção grava no histórico: artefato, canal, versão anterior, versão nova, operação (`UPLOAD`, `PROMOTE`, `ROLLBACK`), ator, motivo e data.
- **RF29** — Deprecação e remoção registram quem e quando.
- **RF30** — O histórico **não tem FK** para o artefato, para que a remoção de uma versão sensível não apague a auditoria.

### Notificação

- **RF31** — Cada promoção publica um evento no Kafka, para integrações que querem atualizar sozinhas sem polling.
- **RF32** — Um único tópico, `artifact-updated`. Chave da mensagem: `artifactId` (preserva a ordem por artefato). Headers: `type` e `channel`. O filtro por tipo e canal fica no consumidor. Cada sistema usa o seu próprio consumer group.
- **RF33** — Payload:

```json
{
  "eventId": "uuid",
  "artifactId": "plugin-nfe",
  "type": "plugin",
  "channel": "STABLE",
  "newVersion": "2.1.0",
  "oldVersion": "2.0.3",
  "operation": "UPLOAD | PROMOTE | ROLLBACK",
  "occurredAt": "2026-10-27T14:00:00Z"
}
```

- **RF34** — Entrega **ao menos uma vez**. Consumidores devem ser idempotentes por `eventId`.
- **RF35** — Falha na notificação **não pode falhar** a operação já persistida.

### Interface

- **RF36** — Interface gráfica para listar artefatos, ver versões por canal, histórico e status `deprecated`, subir artefatos, promover e fazer rollback.

## Requisitos não funcionais

- **RNF01 — Disponibilidade 24/7**, pois há clientes cloud com SLA 24/7. Serviço sem estado, múltiplas instâncias, healthcheck, réplica do banco e redundância do object storage. Meta numérica e tempos de recuperação: **a definir**.
- **RNF02 — API bem documentada** (OpenAPI), versionada (`/v1`), com erros padronizados, pois terá integração externa.
- **RNF03 — Acessível** para integrações externas (site de produtos, 4DFe).
- **RNF04 — Interface limpa.**
- **RNF05 — Autenticação e autorização**: a definir. Direção: um realm por cliente (OIDC, ex.: Keycloak). O `actor` já faz parte dos use cases e da auditoria.
- **RNF06 — Consistência**: nenhuma operação de upload deixa registro sem conteúdo, conteúdo órfão ou canal apontando para conteúdo inexistente. Falhas intermediárias são compensadas.
- **RNF07 — Integridade**: SHA-256 calculado pelo registry, nunca confiado ao cliente.
- **RNF08 — Segurança de entrada**: nomes que viram chave de storage são validados por regex e rejeitados, nunca sanitizados.
- **RNF09 — Escalabilidade de download**: sem carregar o artefato inteiro em memória (streaming) e com limite de tamanho configurável.
- **RNF10 — Observabilidade**: logs estruturados, métricas de erro e latência, e métrica de eventos pendentes de publicação.
- **RNF11 — On-premises**: configuração por instalação (retenção, limites, brokers, storage).

## Fora de escopo (por ora)

- Validação do conteúdo dos artefatos.
- Update de versões publicadas e configuração para sobrescrita de versão.
- Remoção de artefato inteiro.
- Canais customizados (use qualificadores na versão).
- Ordem obrigatória de promoção entre canais.
- Cache (a interface `CacheService` foi removida).

## Decisões em aberto

| # | Decisão | Recomendação |
|---|---|---|
| D1 | Outbox para notificações, agora ou depois | Agora, se a notificação for crítica para o 4DFe. Enquanto não, `try/catch` com log |
| D2 | Canal explícito na API HTTP de upload | Exigir explícito na API e manter `STABLE` só como padrão do use case |
| D3 | Semântica de rollback repetido | `old_version` da última entrada. Dois rollbacks seguidos alternam entre duas versões |
| D4 | Ids com `/` já existem em produção? | Se sim, a regex do `id` precisa aceitar e a chave de storage muda |
| D5 | Meta numérica de disponibilidade, RTO e RPO | Definir antes de projetar a infraestrutura |
| D6 | Modelo de autenticação e papéis | Definir antes de expor a API |
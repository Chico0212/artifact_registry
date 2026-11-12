# Plano de ação

Ordenado do **mais grave e simples** para o **menos grave e complexo**. Cada item é pequeno o bastante para um PR. Os itens 1 a 5 são correções rápidas sobre o código atual. Do 6 em diante o trabalho segue o modelo novo (canais, histórico, auditoria).

## Visão geral

| # | Item                                                       | Gravidade | Esforço | Status |
|---|------------------------------------------------------------|---|---|--------|
| 1 | Destravar a build (`type`, `promote`, teste)               | Bloqueante | Mínimo | Feito  |
| 2 | Impedir que upload duplicado destrua a versão existente    | Crítica | Baixo | Feito  |
| 3 | Validar `id`, `version`, `extension` e corrigir a chave de storage | Alta (segurança) | Baixo | Feito  |
| 4 | Falha de notificação não pode falhar o upload              | Média | Mínimo | Feito  |
| 5 | Pequenas correções no download                             | Baixa | Mínimo | Feito  |
| 6 | Migração do banco (changesets 03 a 05)                     | Habilitadora | Médio |        |
| 7 | Domínio e portas novos (canais, histórico, eventos)        | Habilitadora | Médio |        |
| 8 | SHA-256 e tamanho no upload                                | Média | Baixo |        |
| 9 | `PromoteVersionUseCase` e rollback por canal               | Alta | Médio |        |
| 10 | Reescrever o `UploadArtifactUseCase` com compensação       | Alta | Médio-alto |        |
| 11 | Download por versão ou canal, com integridade              | Média | Médio |        |
| 12 | Deprecar e remover versão (tombstone)                      | Média | Médio |        |
| 13 | Consultas: listagem, versões, histórico                    | Média | Médio |        |
| 14 | Notificação Kafka com o novo evento                        | Alta | Médio |        |
| 15 | Outbox (decisão D1)                                        | Alta se D1 = agora | Alto |        |
| 16 | Streaming e limite de tamanho                              | Média | Alto |        |
| 17 | API HTTP e OpenAPI                                         | Alta | Alto |        |
| 18 | Autenticação e autorização                                 | Alta | Alto |        |
| 19 | Retenção configurável                                      | Baixa | Médio-alto |        |
| 20 | Disponibilidade 24/7 e observabilidade                     | Alta | Alto |        |
| 21 | Interface gráfica                                          | Média | Alto |        |

---

## 1. Destravar a build

**Por quê:** `Artifact` exige `type` sem default e o `buildArtifact` do teste não o passa, então o módulo de testes não compila. Nada abaixo é verificável antes disso.

**Passos**
1. `Artifact.kt`: remover o campo `promote` (o canal substitui). Manter `type`.
2. `UploadArtifactUseCaseTest.buildArtifact`: passar `type = "plugin"`.
3. Remover o comentário "este assert falha com a ordem atual". Com `put` primeiro, o storage que falha lança antes de qualquer `add`, então ele passa.
4. Rodar a suíte inteira.

**Pronto quando:** a build compila e os três testes existentes passam.

---

## 2. Impedir sobrescrita no upload

**Por quê:** hoje o `put` roda antes do `add`. Subir um `id + version` que já existe sobrescreve o conteúdo (mesma chave), o `add` falha pela PK e o `catch` chama `resourceService.delete`, **apagando a versão original**. Quebra a imutabilidade e não tem volta.

**Passos**
1. No início do `upload`, antes de qualquer `put`: `artifactRepository.find(id, version)?.let { throw DuplicateArtifactException(...) }`. O `find` deve devolver também versões removidas (tombstone), para que não possam ser reutilizadas.
2. No adapter de `ArtifactRepository.add`, traduzir violação de unicidade (race entre dois uploads) para `DuplicateArtifactException`.
3. No `catch` do upload: se a exceção for `DuplicateArtifactException`, relançar **sem** chamar `resourceService.delete`.

**Testes**
- Subir a mesma versão duas vezes lança `DuplicateArtifactException`.
- Depois da segunda tentativa, o conteúdo no storage continua sendo o da primeira (`assertArrayEquals`).
- Nenhuma notificação extra e nenhuma promoção extra.

---

## 3. Validar nomes e corrigir a chave de storage

**Por quê:** `objectStorageKey()` usa `id.replace("/", "")`, então `a/b` e `ab` colidem no mesmo prefixo. `version` e `extension` entram na chave sem validação (path traversal com `../`). E `extension.replace(".", "")` transforma `tar.gz` em `targz`.

**Passos**
1. Validar no `init` de `Artifact` (ou em value objects `ArtifactId`, `ArtifactVersion`) com as regex do README (RF03). Criar `InvalidArtifactException` com a mensagem do campo inválido.
2. `objectStorageKey()` passa a ser `"$id/$version/$id$ext"`, sem `replace`. A chave é segura porque as regex já proíbem `/` e `..`.
3. `extension`: remover o ponto inicial se vier (`.jar` → `jar`) e validar pela regex. Não remover pontos internos.
4. **Antes de fazer deploy**, conferir no banco se existem ids com `/` ou extensões com ponto interno (decisão D4). Se existirem, a chave de storage dos objetos antigos muda e é preciso migrar ou manter a chave antiga (por exemplo, guardando `object_key` e usando a coluna, que já existe, em vez de recalcular).

**Testes (tabela de inválidos):** `""`, `"a/b"`, `"../x"`, `".x"`, id com 101 caracteres, version com espaço, extension `"j/ar"`, `type` em branco. E os válidos: `1.4.0-rc1`, `1.4.0+build7`, `tar.gz`.

---

## 4. Falha de notificação não falha o upload

**Por quê:** `notify` roda no fim do upload. Se o Kafka estiver fora, o `upload` lança exceção com tudo já persistido, e o cliente tenta de novo e recebe "duplicado".

**Passos**
1. Envolver `notificationService.notify(...)` em `try/catch`, com log de erro contendo `artifactId` e versão.
2. É uma solução provisória. O item 15 resolve de forma definitiva.

**Teste:** `NotificationService` que lança exceção, e o upload retorna normalmente com tudo persistido.

---

## 5. Pequenas correções no download

**Passos**
1. A mensagem de `ArtifactNotFoundException` usa `$artifactVersion` (nulo no caso da estável, sai "na versão null"). Usar a versão já resolvida.
2. `fileName = artifact.id` perde a extensão. Criar `Artifact.fileName()` = `id + ".ext"`.
3. Trocar o `var version` por uma expressão (`val version = artifactVersion ?: ...`).
4. Corrigir typos: "econtrada" (rollback) e o nome `DuplicateStableVersionExecption` (será removida no item 7).

**Testes:** mensagem de erro com a versão resolvida, `fileName` com extensão, download sem versão informada e sem estável gera `StableVersionNotFoundException`.

---

## 6. Migração do banco

**Entrega:** `03-evolui-artifact.sql`, `04-cria-channel-version.sql`, `05-cria-promotion-history.sql` (e `06-cria-outbox-event.sql` só se D1 = agora).

**Passos**

> Validar se versionaremos o filename do artefato no banco pra deixar mais consistente ainda a solução

1. Adicionar os changesets ao changelog master, **depois** dos dois existentes. Nunca editar um changeset já aplicado (o Liquibase acusa checksum diferente).
2. Testar em dois cenários com Testcontainers (Postgres): banco vazio e banco com dados do esquema antigo (`stable_version` populada).
3. Conferir que a linha-base em `promotion_history` foi criada e que `stable_version` sumiu.
4. Testar o `--rollback` de cada changeset.
5. **Backfill** de `sha256` e `size_bytes` das versões legadas: job único que lê cada objeto do storage, calcula e atualiza. Depois, um changeset novo (`07`) com `ALTER COLUMN ... SET NOT NULL`.

**Pronto quando:** migração e rollback passam nos dois cenários e o backfill roda em ambiente de teste.

---

## 7. Domínio e portas

**Por quê:** é a base dos itens 8 a 14. Fazer tudo de uma vez evita meio-termo difícil de manter.

**Passos**
1. **Domínio:** `enum Channel { NIGHTLY, BETA, STABLE }`, `enum PromotionOperation { UPLOAD, PROMOTE, ROLLBACK }`, `ChannelVersion(artifactId, channel, version, lastModified)` (substitui `StableVersion`), `PromotionRecord`, `ArtifactPromotedEvent` (campos do RF33). `Artifact` ganha `sha256`, `sizeBytes`, `deprecatedAt`, `deletedAt` (preenchidos pelo registry, não pelo construtor do cliente: considere separar `ArtifactMetadata` ou usar `copy`).
2. **Portas:**
    - `ChannelRepository`: `findCurrent(artifactId, channel)`, `findAllByArtifact(artifactId)`, `promote(artifactId, channel, newVersion, expectedCurrentVersion: String?)` (lança `ConcurrentPromotionException` se o esperado não bate), `isVersionInUse(artifactId, version)`.
    - `PromotionHistoryRepository`: `append(record)`, `findLast(artifactId, channel)`, `findByArtifact(artifactId, channel?, page)`.
    - `ArtifactRepository`: acrescentar `markDeprecated`, `markDeleted`, e garantir que `find` devolve versões removidas com o estado.
    - `TransactionRunner` (porta simples: `fun <T> run(block: () -> T): T`) para os itens 9 e 15.
3. **Limpeza:** remover `CacheService`, `StableVersionRepository`, `DuplicateStableVersionExecption`. Avaliar `ArtifactContentNotFound`: ela passa a ser usada nos itens 9 e 11.
4. **Exceções novas:** `InvalidArtifactException`, `ConcurrentPromotionException`, `ArtifactDeletedException`, `ArtifactInUseException`, `DeprecatedVersionException`, `NoPreviousVersionException`, `ChecksumMismatchException`.
5. **Mocks de teste:** trocar `MockStableVersionRepository` por `MockChannelRepository` e criar `MockPromotionHistoryRepository`.

**Pronto quando:** o código compila com o modelo novo e os testes antigos foram adaptados (os use cases do item 9 em diante ainda usam as portas novas só nos mocks).

---

## 8. SHA-256 e tamanho

**Passos**
1. Calcular `MessageDigest.getInstance("SHA-256")` sobre o conteúdo no `upload`; guardar `sha256` (hex minúsculo, 64 caracteres) e `sizeBytes`.
2. Parâmetro opcional `expectedSha256`. Se informado e diferente, lançar `ChecksumMismatchException` **antes** de qualquer escrita.
3. Quando o item 16 introduzir streaming, o hash passa a ser calculado durante a leitura (`DigestInputStream`).

**Testes:** hash correto persistido, hash esperado divergente recusa sem efeitos colaterais, hash esperado igual aceita.

---

## 9. `PromoteVersionUseCase` e rollback por canal

**Por quê:** `RollbackArtifactUseCase` e a promoção do upload são a mesma operação. Unificar remove duplicação e dá um único lugar para validar, auditar e notificar.

**`PromoteVersionUseCase`** com comando `(artifactId, version, channel, actor, reason?, operation = PROMOTE, confirmDeprecated = false)`:
1. Buscar o artefato. Não existe: `ArtifactNotFoundException`. Removido: `ArtifactDeletedException`.
2. `resourceService.exists(artifact)`. Falso: `ArtifactContentNotFound`.
3. Deprecated sem `confirmDeprecated`: `DeprecatedVersionException`.
4. `current = channelRepository.findCurrent(...)`. Se `current?.version == version`, retornar sem fazer nada (RF13).
5. Dentro de uma transação: `channelRepository.promote(..., expectedCurrentVersion = current?.version)` + `historyRepository.append(...)` (+ evento no outbox, item 15).
6. Montar e devolver o `ArtifactPromotedEvent` (a notificação é enviada fora da transação, item 14).

**`RollbackChannelUseCase`** `(artifactId, channel, actor, reason?)`:
1. `historyRepository.findLast(artifactId, channel)`. Sem entrada ou `old_version` nula: `NoPreviousVersionException`.
2. Chamar `PromoteVersionUseCase` com `version = old_version` e `operation = ROLLBACK`. As validações do passo anterior cobrem versão removida ou sem conteúdo (RF17).
3. **Decisão D3:** dois rollbacks seguidos alternam entre duas versões (a última entrada vira `old = 3, new = 2`, e o segundo rollback volta para 3). Para ir mais fundo, promova uma versão explícita. Documente isso na API.

**Testes:** promover versão existente, inexistente, removida, sem conteúdo, deprecated com e sem confirmação, conflito de concorrência (dois `promote` com o mesmo `expected`), idempotência, histórico gravado com ator e motivo, rollback sem anterior, rollback para versão removida, rollback afeta só o canal pedido.

---

## 10. Reescrever o `UploadArtifactUseCase`

**Entrada:** `UploadArtifactCommand(artifact, content, channel = STABLE, actor, reason?, expectedSha256?)`.

**Ordem e justificativa**
1. Validar (conteúdo não vazio, checksum esperado, duplicidade). Nada foi escrito ainda.
2. **`artifactRepository.add`**: reserva a PK. Dois uploads concorrentes: um falha com `DuplicateArtifactException` sem tocar no storage do outro.
3. **`resourceService.put`.**
4. **`PromoteVersionUseCase`** (`operation = UPLOAD`).

Essa ordem garante que nenhum canal aponta para conteúdo inexistente. A janela "registro sem conteúdo" (entre 2 e 3) é inofensiva, pois nenhum canal aponta para a versão ainda. Se preferir fechá-la, adicione uma coluna de status (`UPLOADING`/`READY`).

**Compensação**
- Falha no `put`: apagar o registro (`artifactRepository.delete`).
- Falha na promoção: apagar o conteúdo e o registro.
- Se a própria compensação falhar, registrar em log e anexar à exceção original com `addSuppressed`. Nunca mascarar o erro original.

**Testes (um por etapa, com dublês que falham):** falha no `add` (duplicada), falha no `put`, falha na promoção; em cada caso, assert do estado final: banco, storage, canais e histórico. Mais: compensação que também falha preserva a exceção original, canal padrão é `STABLE`, canal `BETA` não mexe no `STABLE`, histórico com operação `UPLOAD` e ator.

---

## 11. Download por versão ou canal

**Passos**
1. Entrada: `sealed interface VersionSelector { ByVersion(version), ByChannel(channel) }`. O padrão é `ByChannel(STABLE)`. A exclusividade versão/canal é garantida pelo tipo.
2. Versão removida: `ArtifactDeletedException`. Sem conteúdo: `ArtifactContentNotFound`.
3. Versão `deprecated` continua baixando (RF22). O resultado informa o status.
4. `DownloadableFile` ganha `sha256`, `fileName` com extensão e `deprecated`. Hoje ele tem `equals`/`hashCode` manuais por causa do `ByteArray`; ao migrar para streaming (item 16), a classe deixa de precisar disso.
5. Opcional, configurável: verificar o hash do conteúdo lido contra `artifact.sha256` antes de entregar (custo de CPU, pega corrupção no storage).

**Testes:** por versão, por canal, padrão `STABLE`, canal sem versão, removida, deprecada.

---

## 12. Deprecar e remover versão

**`DeprecateVersionUseCase`** `(artifactId, version, actor, reason?)`: marca `deprecated_at`/`deprecated_by`; idempotente.

**`DeleteVersionUseCase`** `(artifactId, version, actor, reason)`:
1. Se `channelRepository.isVersionInUse(...)`: `ArtifactInUseException` (RF24). O caminho para um vazamento de dado sensível é promover/fazer rollback para outra versão e depois remover. Não crie `force` sem necessidade real.
2. **Primeiro** marcar o tombstone no banco (`deleted_at`, `deleted_by`): a partir daí ninguém baixa nem promove.
3. **Depois** apagar o conteúdo. Se falhar, registrar em log de erro com alerta: o conteúdo sensível continua no storage e precisa de nova tentativa. Considere um job de reconciliação (tombstone sem conteúdo apagado).
4. Registrar no log de auditoria com ator e motivo.

**Testes:** remover versão fora de canal, bloqueio quando em canal, remover duas vezes (idempotente), subir de novo a versão removida (`DuplicateArtifactException`), download e promoção de removida falham, histórico permanece.

---

## 13. Consultas

**Passos**
1. Listagem de artefatos paginada, com filtro por `type` (há índice em `artifact(type)` no changeset 03). Hoje `findAll()` devolve tudo, o que não escala.
2. Versões de um artefato (removidas ocultas por padrão), com `deprecated`, `sha256`, tamanho e canais que apontam para cada uma.
3. Versão atual por canal.
4. Histórico de promoções por artefato e canal, paginado.

**Testes:** paginação estável, filtros, removidas ocultas, histórico em ordem.

---

## 14. Notificação Kafka com o novo evento

**Passos**
1. `NotificationService.notify(event: ArtifactPromotedEvent)`.
2. Adapter Kafka: tópico `artifact-updated`, **chave = `artifactId`**, headers `type` e `channel`, payload JSON do RF33 com `schemaVersion`.
3. Produtor com `acks=all` e `enable.idempotence=true`.
4. Documentar para os consumidores: consumer group por sistema, filtro por header, idempotência por `eventId`, entrega ao menos uma vez.
5. Separação por canal em tópicos distintos fica como evolução (só se houver necessidade de ACL por canal). Tópico por `type` está descartado, pois o tipo é livre.

**Testes:** Testcontainers com Kafka: chave, headers e payload corretos; duas promoções do mesmo artefato chegam em ordem.

---

## 15. Outbox (se D1 = agora)

**Por quê:** hoje, se a aplicação cair entre o commit e o envio ao Kafka, o evento se perde e o 4DFe nunca atualiza.

**Passos**
1. Incluir o changeset `06-cria-outbox-event.sql`.
2. `PromoteVersionUseCase` grava a linha em `outbox_event` **na mesma transação** da promoção e do histórico. O envio direto do item 14 sai do use case.
3. Publicador em segundo plano: lê pendentes em ordem de `id`, publica no Kafka, marca `published_at`. Retry com backoff.
4. **Ordem com várias instâncias:** `FOR UPDATE SKIP LOCKED` pode quebrar a ordem por artefato. Use um único publicador por vez (`pg_try_advisory_lock`) ou particione por `aggregate_id`.
5. Métrica e alerta para quantidade e idade dos eventos pendentes. Rotina de limpeza dos publicados antigos.
6. Remover o `try/catch` provisório do item 4.

**Testes:** Kafka indisponível, depois volta, e o evento é entregue; queda do publicador no meio; duas instâncias sem duplicar nem desordenar.

---

## 16. Streaming e limite de tamanho

**Por quê:** `ByteArray` carrega o artefato inteiro em memória no upload e no download. Com imagens ou jars grandes e várias requisições, esgota o heap. Muda a interface do `ResourceService`, por isso fica depois do núcleo estável.

**Passos**
1. `ResourceService.put(artifact, input: InputStream, size)` e `get(artifact): InputStream`.
2. SHA-256 calculado durante a leitura (`DigestInputStream`), sem segunda passada.
3. Limite máximo configurável (`registry.max-artifact-size`); acima dele, recusar antes de gravar.
4. `DownloadableFile` com `InputStream`.
5. Teste de memória com arquivo maior que o heap configurado.

---

## 17. API HTTP e OpenAPI

**Passos**
1. Endpoints sob `/v1`: upload (multipart), download (por versão ou canal), listagens, versões, histórico, promover, rollback, deprecar, remover.
2. Mapeamento de erros: 400 (`InvalidArtifactException`, canal inválido, versão e canal juntos), 404, 409 (duplicada, conflito de promoção, versão em uso), 410 (removida), 422 (checksum divergente). Corpo de erro padronizado.
3. **Decisão D2:** canal obrigatório no upload HTTP, `STABLE` só como padrão do use case.
4. Download devolve `X-Checksum-SHA256` e `ETag`. Download por versão: `Cache-Control: immutable`. Por canal: curto ou `no-cache`.
5. Especificação OpenAPI completa, com exemplos, descrevendo imutabilidade e o comportamento do rollback repetido.

---

## 18. Autenticação e autorização

**Passos**
1. Provedor OIDC (ex.: Keycloak), um realm por cliente.
2. Papéis sugeridos: `reader` (baixar e consultar), `publisher` (upload), `promoter` (promover e rollback), `admin` (deprecar e remover).
3. `actor` vem do token (`sub` ou `preferred_username`). Até lá, vem de um parâmetro obrigatório, para a auditoria já estar completa.
4. Testes de autorização por endpoint e por papel.

Depende de D6.

---

## 19. Retenção configurável

**Passos**
1. Configuração por instalação, desligada por padrão (guardar tudo): por exemplo `retention.nightly.keep-last=N`.
2. Job periódico que lista versões que não estão em nenhum canal e excedem a política, e as remove pelo mesmo caminho do `DeleteVersionUseCase` (tombstone e auditoria com ator `retention-job`).
3. Modo `dry-run` que só loga o que seria removido.
4. Cuidado: "anterior" para rollback vem do histórico. Versão removida pela retenção deixa de ser alvo de rollback (RF17 já trata).

---

## 20. Disponibilidade 24/7 e observabilidade

**Passos**
1. Definir meta numérica, RTO e RPO (D5).
2. Serviço sem estado, mínimo de 2 instâncias, readiness e liveness separados (readiness depende de banco e storage), shutdown gracioso.
3. Postgres com réplica e failover. Object storage com redundância (ex.: erasure coding no MinIO, ou S3).
4. Backup e **teste de restauração** do banco e do storage.
5. Logs estruturados com `artifactId`, versão, ator e correlation id. Métricas de erro e latência por endpoint, eventos pendentes no outbox, falhas de compensação.
6. Alertas e runbook: storage fora, Kafka fora, outbox acumulando, tombstone sem conteúdo apagado.

---

## 21. Interface gráfica

Só depois da API estável (item 17).

**Telas:** lista de artefatos com filtro por tipo; detalhe com versões, canal atual de cada uma e selo `deprecated`; histórico de promoções; upload; promover e rollback com confirmação e campo de motivo; remoção com confirmação explícita. Interface limpa (RNF04).

---

## Decisões que bloqueiam itens

| Decisão | Bloqueia |
|---|---|
| D1 — outbox agora ou depois | 4 (provisório), 14, 15 |
| D2 — canal explícito na API | 17 |
| D3 — rollback repetido | 9, 17 |
| D4 — ids com `/` já em uso | 3 |
| D5 — meta de disponibilidade | 20 |
| D6 — autenticação e papéis | 17, 18 |

## Definição de pronto (para cada item)

- Testes unitários cobrindo sucesso e cada falha, com asserts de **estado final** (banco, storage, canais, histórico, notificações), não só da exceção.
- Mensagens de erro com a versão realmente usada.
- Documentação atualizada (README/OpenAPI) quando o comportamento público muda.
- Nenhum changeset já aplicado foi editado.
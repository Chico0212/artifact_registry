# Propósito do projeto

Este documento tem como objetivo esclarecer o propósito e o funcionamento do versionador de artefatos.

> Observação: "artefato" é todo objeto de liberação, como releases do 4DFe, plugins, arquivos de impressão (.jasper), entre outros. Em resumo, é tudo o que o cliente precisa para o funcionamento completo do produto.

## Problema

Atualmente, não há controle sobre as versões dos artefatos disponibilizados, especialmente dos plugins. Embora seja possível recuperá-las via Git, a busca é trabalhosa, pois exige verificar commit a commit, ou buscar através issues de atualização. Consequentemente, o rollback de versões é quase sempre custoso.

Outro ponto relevante é a forma de disponibilização: o upload é feito no Bitrix e o link de download é publicado no site de produtos. Essa abordagem é limitada, pois, além de criar dependência do Bitrix, não permite a disponibilização de metadados, como data e versão.

## Solução cogitada

Internamente, foi levantada a possibilidade de uma liberação semelhante a das releases do 4me, em que é executado o comando rsync, copiando, dessa forma, os artefatos para um servidor de arquivos. No entanto, essa abordagem criaria um acoplamento entre os artefatos e o repositório do site.

Cogitando uma adoção parcial, na qual o upload seria realizado de forma descentralizada, com cada projeto enviando seus próprios artefatos, teríamos o desacoplamento entre os arquivos e o site de produtos, mas, ainda assim, perderíamos os metadados e a facilidade no controle de versões.

## Solução adotada

Visando solucionar a falta de controle de versões e a dependência de terceiros no processo de liberação, foi criado o "Synchro Artifact Registry": um repositório gerenciador de versões de artefatos de liberação.

Como gerenciador fornece upload, rollback e distribuição por canais, "STABLE", "BETA" e "NIGHTLY", notificando, via eventos, a cada atualização de artefatos. Já, como repositório, disponibiliza o download do objeto, usando um link imutável baseado no seu id, e listagem completa de versões, artefatos e metadados.

Fundamentalmente, o projeto é:

1. **Standalone:** o serviço não está acoplado a nenhum projeto, apenas é conectado a eles. Por exemplo, um site de produtos pode ser alimentado automaticamente com os metadados corretos.
2. **Agnóstico:** como não há acoplamento direto com o consumidor, qualquer artefato pode ser versionado, desde plugins da NFSe e releases até apresentações, imagens ou vídeos.
3. **API-first:** todas as funcionalidades são controladas via API.
4. **ACID:** 
   * **_Atômico:_** Toda transação é única e deve ser completada sem erros, ocorrendo erros, o processo é cancelado.
   * **_Consistênte:_** Os dados para os usuários deve ser sempre o mais atual possível.
   * **_Isolado:_** Cada transação aguarda a anterior ser finalizada, afim, de evitar interferências e inconsistÊncias nos dados.
   * **_Durabilidade:_** Após a finalização das transações o sistema deve se manter consistênte, mesmo com falhas subsequentes.

## Funcionamento

Para explicar o funcionamento, listei, a seguir, alguns possíveis casos de uso que resolveriam problemas reais, ou melhorariam os processos atuais da ES6/ES7.

### Site de produtos

Imagine que o time da ES6/ES7 decida renovar o site de produtos do 4DFe, com o objetivo de apresentar uma nova proposta para a Synchro: um site dinâmico, mais detalhado e atualizado automaticamente.

1. O site implementa as telas de upload de artefatos: uma para as releases e outra para os plugins.
2. O consumidor monta uma requisição HTTP POST para o endpoint "/api/artifacts" com o seguinte corpo:
   ```json
   {
    "id": "String", // identificador único do artefato
    "version": "String", // versão no formato de preferência do usuário
    "file": "MultipartFile",
    "channel": "String", // STABLE, BETA ou NIGHTLY
    "dateTime": "OffsetDateTime" // data do build do objeto
   }
   ```
3. O registry armazena o objeto no object storage e guarda os metadados, incluindo a chave do objeto para download futuro, no banco de dados relacional. Em seguida, retorna ao usuário:
   ```json
   {
    "id": "String",
    "dateTime": "LocalDateTime",
    "downloadUrl": "String", // <url do servidor>/api/artifacts/download/<id do artefato>
    "version": "String"
   }
   ```
4. Na tela de listagem, os desenvolvedores implementam uma tabela com as colunas ID, Versão e Download. Para obter os dados, basta realizar um GET em "/api/artifacts", cuja resposta é:
   ```json
   [ // lista de artefatos
    {
    "id": "String",
    "dateTime": "LocalDateTime",
    "downloadUrl": "String", // <url do servidor>/api/artifacts/download/<id do artefato>
    "version": "String"
   }, ...
   ]
   ```
5. Para baixar um artefato, basta realizar um GET em "/api/artifacts/download/<id do artefato>". Por exemplo, "/api/artifacts/download/synchro4DFe_NFe_FULL_26.11.1" baixaria o módulo full do serviço de NFe do Synchro4DFe.

### Pipelines CI/CD

Outra aplicação possível é a integração via CI/CD.

Para reduzir o trabalho manual, o time decide implementar uma pipeline que, a cada evento de MR, envia um POST do plugin modificado, exatamente como descrito no caso de uso anterior.

### Atualização automática de artefato

Por fim, uma aplicação igualmente interessante é o uso das notificações para atualizar artefatos automaticamente.

Suponha que o site e a pipeline acima estejam em pleno funcionamento e que o time da ES6/ES7 decida utilizar as notificações do registry para implementar a atualização automática dos plugins da NFSe:

1. Quando o plugin é promovido para um canal (por upload, promoção manual ou rollback), o registry publica um evento no tópico "artifact-updated", com o seguinte payload:
   ```json
   {
    "eventId": "String", // UUID, utilizado pelo consumidor para garantir a idempotência
    "artifactId": "String",
    "type": "String",
    "channel": "String", // STABLE, BETA ou NIGHTLY
    "newVersion": "String",
    "oldVersion": "String",
    "operation": "String", // UPLOAD, PROMOTE ou ROLLBACK
    "occurredAt": "OffsetDateTime"
   }
   ```
   > A chave da mensagem é o `artifactId`, o que preserva a ordem dos eventos por artefato. Os campos `type` e `channel` também são enviados nos headers, e o filtro fica a cargo do consumidor. A entrega é "ao menos uma vez", portanto os consumidores devem ser idempotentes por `eventId`.
2. O 4DFe, utilizando o seu próprio consumer group, ao receber a notificação de um plugin e de um canal de seu interesse, baixa o binário e o atualiza no banco de dados e no cache.
   > Essa integração não exigiria modificações na DDL, pois o download direto seria suficiente. O esforço se resumiria a implementar o "GET" no plugin service.
3. Preocupados com possíveis problemas o time implementou um botão de rollback que faz o download pelo link, mas dessa vez informando a versão desejada da seguinte forma: GET /api/artifacts/download/<id do artefato>/<versão correta>.
4. O registry aponta o canal para a versão anterior, registra a operação no histórico e publica um novo evento com `operation` igual a `ROLLBACK`. O 4DFe, ao consumir esse evento, atualiza o plugin da mesma forma que no passo 2, sem a necessidade de um tratamento específico.

Esses casos de uso são apenas alguns exemplos de aplicações que resolveriam gargalos reais do time da ES6/ES7.

# Questionamentos

## Modelo de versionamento

1. O que identifica uma versão? É um número de build (o README fala em pluginID | build), semver, ou um valor livre? Quem gera: o cliente ou o registry? 
   * O readme está desatualizado, cosidere plugin = artefato.
   * uma versão é identificada pela junção do id com a versão do artefato.
   * Quem gera ambas é o cliente, se o cliente manda versão conflitantes o sistema deve dar erro.
2. Subir a mesma versão duas vezes deve ser erro (imutabilidade) ou sobrescrita? Versões publicadas devem ser imutáveis? 
    * As versões devem ser imutáveis, então se subir um artefato com mesma versão duas vezes deve causar erro.
    * Entretanto, talvez seja interessante pensar na possibilidade de configurar isso.
3. O upload deve promover a versão automaticamente, ou promoção deve ser um passo explícito (por exemplo, versão candidata → estável)? 
    * Inicialmente, pensei em todo novo artefato é versão estável, mas penso que em alguns cenários, isso pode não ser válido, então remodelei o domínio para ter um valor booleano "promote" com valor padrão "true".
4. Existe o conceito de canais (estável, beta, nightly) ou só uma versão estável por artefato?
    * Não, mas penso que talvez fosse interessante.
    * Poderia criar uma tabela para cada canal, ou talvez apenas uma coluna nova na tabela de Stable version, remodelando, entretanto essa última abordagem eu não gosto pois podemos ter casos de duas versões beta do mesmo objeto.

## Rollback

1. Rollback deve voltar para a versão anterior à estável atual, ou o usuário escolhe qualquer versão? O README diz “última versão”, o código permite qualquer uma. 
    * A ideia é que volte a anterior, mas atualmente, pode colocar qualquer uma, o caso de usso atual é válido ainda para cenários onde precisa-se retornar a versões mais anteriores que a última.
    * Acho interessante uma tabela de histórico de versões (anexarei um diagrama com uma versão inicial dessa tabela.)
2. Versões “ruins” devem poder ser marcadas como bloqueadas/revogadas para não serem promovidas de novo? 
   * Não pensei nisso, mas é uma ideia boa termos flags como "blocked" para versões com erros, "vulnerable" para versões que vulneráveis, "depracated" para versões com recursos defazados.
3. Quem é notificado em um rollback, e o que a notificação precisa conter (artefato, versão anterior, versão nova, motivo)?
   * Essa notificação avisa que um artefato foi atualizado, servirá para integração de sistemas que queiram fazer atualizações automáticas, evitando pooling na minha API.
   * Atualmente, a única coisa que a notificação envia é o id do artefato. (anexarei as ddls e as entidades de domínio.)

## CRUD e ciclo de vida

1. README pede CRUD completo, mas há só add e delete no repositório. Existe “update” de metadados? O conteúdo de uma versão pode mudar? 
    * Realmente, CRUD completo não faz sentido nesse contexto, tendo em vista que as versões são imutáveis.
2. Deletar uma versão que é a estável atual deve ser bloqueado? E deletar um artefato inteiro, com todas as versões?
   * Acho interessantes ter esse tipo de funcionalidade, pois, imagine que acidentalmente, um artefato contendo informações sensíveis foi versionado, seria interessante possibilitar a remoção daquela versão.
   * Mas deletar todas as versões acho que não faça sentido. No entanto, entendo que quem integrará o sistema terá mais conhecimento do próprio contexto e necessidades.
3. Há política de retenção (guardar as últimas N versões, ou tudo para sempre)? Isso afeta custo de storage.
   * Eu pensei em guardar tudo pra sempre, mas poderíamos criar uma configuração pra isso, pois, como a ideia é que seja uma aplicação on premisses, cada cliente vai arcar com seus próprios custos.

## Integração e API

1. Quais são os consumidores reais (site de produtos, 4DFe) e o que cada um precisa? Só download da estável, ou listagem, histórico, metadados?
    * Cada um terá sua necessidade, a ideia é que o sistema seja agnóstico ao cliente, então a API deve disponilizar os metadados e os conteúdos.
2. Como será a autenticação e autorização? Quem pode subir, promover e fazer rollback versus só baixar?
   * Isso ainda não foi pensado, pois não tenho conhecimento de implementação de autenticação ainda.
   * Como será on-premisses, cada cliente poderá ter um realm, por exemplo.
3. Downloads precisam de verificação de integridade (hash/checksum), já que o 4DFe provavelmente executa o que baixa?
   * Provavelmente sim.
4. Há limite de tamanho de artefato, e tipos de arquivo permitidos (o Artifact tem extension)? Haverá validação do conteúdo?
   * Não penso em validar o conteúdo ainda, pois isso é muito complexo pro momento atual do produto.

## Não funcionais

1. “Disponibilidade em horário comercial” tem uma meta numérica? E quanto tempo de recuperação você aceita?
   * Sinceramente, acho que tem que ter disponibilidade 24/7 pois temos clientes cloud com SLA 24/7.
2. O CacheService existe na interface mas nenhum caso de uso o usa. O que deve ser cacheado (a versão estável?) e como invalidar no rollback? 
   * Eu criei a interface mas não vi necessidade de uso ainda, poderia até ser removido.
3. Precisa de auditoria (quem subiu, promoveu ou reverteu e quando)? Hoje só há lastModified.
   * É importantíssimo ter isso.
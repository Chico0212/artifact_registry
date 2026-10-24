# Requisitos

Requisitos do registry dos plugins

## Requisitos funcionais

1. Deve armazenar as informações e o conteúdo do plugin.
2. Deve ter um banco de objetos para o conteúdo e um SQL para os dados.
3. Deve possibilitar o crud completo de um plugin
4. Deve armazenar todas as versões de um plugin
5. Deve possibilitar o rollback da última versão
   1. Poderíamos ter uma tabela indicando qual a versão LTS de um plugin.
   2. pluginID | build
6. Deve ter interface gráfica pro usuário

## Requisitoa não funcionais

1. Disponibilidade em horário comercial.
2. A interface deve ser limpa.
3. A API bem documentada, uma vez que terá integração externa.
4. Deve ser acessível para integrações externas como o site de produtos e o 4DFe.
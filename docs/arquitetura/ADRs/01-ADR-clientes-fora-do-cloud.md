# Clientes 4DFe fora do ambiente cloud compartilhado 

Os clientes em ambientes dedicados ou on-premisses terão a saída de atualizar via tela do 4DFe.

Como o registry é a fonte da verdade, ele não será atualizado via 4DFe, mas quando o plugin for atualizado no 4DFe o cliente irá receber uma notificação em tela dizendo, "essa não é uma versão oficial" ou "essa versão está desatualizada".

Os clientes poderão desabilitar a atualização automática de plugins em abientes dedicados para que o plugin não seja atualizado sem seu consentimento.

A tabela NFSePlugins do 4DFe se maneterá a mesma por uma questão de retrocompatibilidade.

Sempre que o cliente for atulizar manualmente, o 4DFe deve validar no registry a versão.

Em situações de conflito, ou seja, o cliente ou cloud atualizou manualmente, e o registry notificou, o 4DFe deve preferir a versão do cliente. Como ele vai saber disso? Poderíamos guardar o horário da interação e o horário da notificação.

Para possibilitar que os ambientes geral e dedicados possam se comunicar com o registry, ele deve ser deploiado num cluster externo com IP fixo.

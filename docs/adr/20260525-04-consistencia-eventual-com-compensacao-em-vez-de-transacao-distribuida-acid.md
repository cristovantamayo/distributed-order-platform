# ADR-004: Consistência eventual com compensação em vez de transação distribuída ACID.

- Status: [accepted] <!-- optional -->
- Deciders: [Cristovan Tamayo] <!-- optional -->

## Context and Problem Statement

A solução está evoluindo para uma arquitetura de serviços distribuídos executando em Kubernetes. Diferentes módulos de negócio possuem suas próprias bases de dados para garantir o desacoplamento físico e operacional. No entanto, existem fluxos de negócio que cruzam a fronteira de múltiplos microsserviços e exigem garantias de integridade de dados (por exemplo, a criação de um pedido que depende da reserva de estoque e da autorização de pagamento).

O uso de transações distribuídas tradicionais com garantias ACID (como o protocolo Two-Phase Commit - 2PC) em ambientes de nuvem introduz forte acoplamento temporal, problemas severos de latência e pontos únicos de falha, limitando a escalabilidade do sistema. Precisamos de uma abordagem que garanta a integridade dos dados a longo prazo sem comprometer a alta disponibilidade e a autonomia dos serviços.

## Decision Drivers <!-- optional -->

- **Escalabilidade e Disponibilidade**: O sistema deve permanecer responsivo mesmo se um dos serviços envolvidos estiver temporariamente instável ou lento.
- **Autonomia dos Serviços**: Cada microsserviço deve ser dono de seus dados e evoluir de forma independente, sem travar recursos de outras bases.
- **Resiliência a Falhas de Rede**: A estratégia deve mitigar falhas parciais intrínsecas a ambientes distribuídos como o Kubernetes.

## Considered Options

- **Consistência Eventual com Transações de Compensação (Padrão Saga)**: Os serviços executam transações locais sequenciais. Se uma etapa falhar, transações de compensação (estornos) são disparadas de forma assíncrona para reverter o estado anterior.
- **Transações Distribuídas ACID (Two-Phase Commit - 2PC)**: Um coordenador central garante que todos os bancos de dados confirmem (commit) ou rejeitem (rollback) a transação global de forma atômica e simultânea.
## Decision Outcome

### Chosen Option: Option 1 (Consistência Eventual com Transações de Compensação).

Optamos por essa abordagem porque ela prioriza a escalabilidade e a disponibilidade global do sistema (alinhada ao Teorema CAP), aceitando que os dados fiquem temporariamente inconsistentes durante o processamento do fluxo. O risco de falhas será tratado no nível da aplicação por meio de mecanismos de compensação e resiliência assíncrona

## Pros and Cons of the Options <!-- optional -->

### [Opção 1]

### Consistência Eventual com Transações de Compensação (Saga Pattern)

- Pro: Alta escalabilidade, pois não retém travas (locks) de longa duração em múltiplos bancos de dados.
- Pro: Isolamento temporal, permitindo que etapas do fluxo sejam concluídas mesmo se o serviço seguinte estiver fora do ar temporariamente (as mensagens aguardam na fila).
- Pro: Resiliência, facilitando o desenho de fluxos de contorno e tratativas de erro amigáveis para o usuário.
- Con: Complexidade no design, exigindo que os desenvolvedores criem explicitamente a lógica de reversão (rollback de negócio) para cada etapa de sucesso.
- Con: Leitura de dados sujos (Dirty Reads), onde o usuário ou outros serviços podem visualizar um estado intermediário antes de o fluxo completo ser concluído.

### [Opção 2]

### Transações Distribuídas ACID (2PC)

- Pro: Simplicidade conceitual, mantendo o modelo mental de transações relacionais clássicas onde tudo falha ou tudo funciona.
- Pro: Consistência imediata, eliminando estados intermediários ou a necessidade de criar códigos de estorno na aplicação.
- Con: Gargalo de performance, uma vez que o sistema inteiro opera na velocidade do nó mais lento da rede devido aos locks síncronos.
- Con: Ponto único de falha, pois se o coordenador da transação falhar durante o processo, recursos do banco de dados podem ficar travados indefinidamente.
- Con: Baixa aderência a nuvem, visto que a maioria dos bancos de dados modernos de microsserviços e ferramentas de mensageria não suportam XA/2PC de forma nativa e eficiente.
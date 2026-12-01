# ADR-006: UUID do recurso gerado na Aplicação

- Status: [draft | proposed | rejected | accepted | deprecated | … | superseded by [xxx](yyyymmdd-xxx.md)] <!-- optional -->
- Deciders: [list everyone involved in the decision] <!-- optional -->
- Date: [YYYY-MM-DD when the decision was last updated] <!-- optional. To customize the ordering without relying on Git creation dates and filenames -->
- Tags: [space and/or comma separated list of tags] <!-- optional -->

Technical Story: [description | ticket/issue URL] <!-- optional -->

## Context and Problem Statement

A geração do identificador único (UUID) deve ocorrer na camada de aplicação, antes da persistência, para desacoplar o ciclo de vida da entidade do estado do banco de dados. Isso elimina gargalos de sincronização síncrona na infraestrutura, viabiliza arquiteturas orientadas a eventos seguras e permite que a aplicação conheça a identidade do recurso imediatamente, otimizando o fluxo de escrita e idempotência.

## Decision Drivers <!-- optional -->

- **Idempotência e Resiliência da Camada de Persistência**: A arquitetura deve permitir o reenvio de requisições de criação (retries) em caso de falhas de rede, utilizando o identificador gerado para evitar a duplicação acidental de registros no banco de dados 
- **Desempenho e Escalabilidade do Banco de Dados**: O mecanismo de geração de chaves primárias não pode introduzir travas (locks) globais ou gargalos de sincronização síncrona na infraestrutura, garantindo alta vazão (throughput) em cenários de escrita concorrente.

## Considered Options

- Chave de idempotência no Header da Requisição
- BloqueioSaga Pattern
- Bloqueio pessimista.
- … <!-- numbers of options can vary -->

## Decision Outcome

Chosen option: "[option 1]", because [justification. e.g., only option, which meets k.o. criterion decision driver | which resolves force force | … | comes out best (see below)].

### Positive Consequences <!-- optional -->

- [e.g., improvement of quality attribute satisfaction, follow-up decisions required, …]
- …

### Negative Consequences <!-- optional -->

- [e.g., compromising quality attribute, follow-up decisions required, …]
- …

## Pros and Cons of the Options <!-- optional -->

### [option 1]

[example | description | pointer to more information | …] <!-- optional -->

- Good, because [argument a]
- Good, because [argument b]
- Bad, because [argument c]
- … <!-- numbers of pros and cons can vary -->

### [option 2]

[example | description | pointer to more information | …] <!-- optional -->

- Good, because [argument a]
- Good, because [argument b]
- Bad, because [argument c]
- … <!-- numbers of pros and cons can vary -->

### [option 3]

[example | description | pointer to more information | …] <!-- optional -->

- Good, because [argument a]
- Good, because [argument b]
- Bad, because [argument c]
- … <!-- numbers of pros and cons can vary -->

## Links <!-- optional -->

- [Link type](link to adr) <!-- example: Refined by [xxx](yyyymmdd-xxx.md) -->
- … <!-- numbers of links can vary -->

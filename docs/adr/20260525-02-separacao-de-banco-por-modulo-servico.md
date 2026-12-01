# ADR-002: Separação de Banco por módulo (serviço)


## Context and Problem Statement

<!-- Não obstante a ARD 01 ter definido um estrutura inicialmente monolitica, cada modulo nasce com sua independencia em relação ao seu banco de dados.-->
Embora a ADR-01 defina inicialmente uma estrutura monolítica modular, cada módulo deve manter independência de persistência para reduzir acoplamento e facilitar futura distribuição dos serviços.

## Decision Drivers <!-- optional -->

<!-- O Motivado dessa Decisão Arquiteral visa estabelecer o comportamento de um sistema independente, realizado a gestão de sua conexão com seu banco de dados. -->
Estabelecer isolamento de persistência entre domínios, permitindo independência evolutiva e operacional dos serviços.

## Considered Options

- [Opção 1] Banco de dados independente por domínio.
- [Opção 2] Base de Dados único com forte relacionamento entre os domínios.

## Decision Outcome

<!-- Opção escolhida: "[option 1]", porque [Fácil trasição do modulo para uma arquitetura distribuída e replicável]. -->
A opção 1 foi escolhida por permitir isolamento evolutivo dos domínios, reduzir acoplamento de persistência e facilitar futura distribuição dos módulos em serviços independentes.

### Positive Consequences <!-- optional -->
- Permite evolução independente dos domínios.
- Reduz impacto cruzado entre mudanças de persistência.
- Facilita separação futura em microsserviços.
- Possibilita times especializados por domínio

### Negative Consequences <!-- optional -->
- Aumenta complexidade operacional e de infraestrutura.
- Logs espalhados.


## Pros and Cons of the Options <!-- optional -->

### [option 1]

- Pros: Viabiliza migração para micro-serviço distribuido
- Pros: Promove ambiente favorável a evolução
- Pros: Escopo reduzido, rápido onboard.
- Pros: Viabiliza escalabilidade, maior throughput.
- Cons: Maior complexidade em manter consistência de dados
- Cons: Maior demanda de infraestrutura.
- Cons: Complexidade no rasteiro de dados em bancos apartados.

### [option 2]

- Pros: Fácil evolução do desenvolvimento inicial
- Pros: Demanda mínima de infraestrutura
- Pros: Facilidade em manter consistencia de dados
- Cons: Manutenção complexa de de tabelas de dominios formente acoplados
- Cons: Escalabilidade menos flexível quando comparada à separação por domínio.


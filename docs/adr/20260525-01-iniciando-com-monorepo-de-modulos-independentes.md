# ADR-001: Monorepo Multi-Módulos para Evolução Gradual da Arquitetura

## Status:
Aprovado

## Context and Problem Statement

A solução possuirá múltiplos módulos de negócio com responsabilidades independentes e evolução futura orientada a serviços distribuídos executando em Kubernetes.

Entretanto, iniciar o desenvolvimento com múltiplos repositórios, pipelines independentes e infraestrutura distribuída desde o início aumentaria significativamente a complexidade operacional e reduziria a velocidade inicial de entrega.

É necessária uma abordagem que permita evolução arquitetural gradual sem comprometer o desacoplamento futuro dos módulos.

## Decision Drivers <!-- optional -->

- **Velocidade de Entrega (Time-to-Market)**: A abordagem deve priorizar a simplicidade na fase inicial, evitando fricções com múltiplos repositórios e pipelines complexos que possam atrasar as primeiras entregas de valor.
- **Complexidade Operacional**: O overhead gerado pela infraestrutura distribuída (orquestração de builds, versionamento de pacotes internos e múltiplos deploys) deve ser minimizado no início do projeto.
- **Desacoplamento e Independencia Futura**: A arquitetura inicial não pode criar acoplamentos rígidos, versionamento de pacotes internos e multiplos Deploys) deve ser minimizado no inivio o projeto.
- **Evolução Gradual**: A arquitetura de versionamento e empacotamento deve permitir que os módulos comecem acoplados de forma lógica e evoluam para serviços independentes executando em Kubernetes somente quando a maturidade do negócio justificar.

## Considered Options

- [Opção 1]: Iniciar Monorepo Modular e evolução para microserviços em kubernetes
- [Opção 2]: Iniciar Polyrepo, custo operacional com pipelines Ci/CD e comunicação de Rede.

## Decision Outcome

Escolha pela" [opção 1]", porque da tração iniciaç ao desenvolvomento da lógica do negócio sem a complexidades operacionais e migrqação para microserviços facilitada.


### Positive Consequences <!-- optional -->

- Reduz a complexidade operacional no inicio do projeto; 
- Automenta a velocidade de Entrega (time-to-Market)

### Negative Consequences <!-- optional -->

- Risco de Acoplamento entre móodulos, falta de isollamento físico.
- Uso de tecnologia unica para todos os módulos.

## Pros and Cons of the Options <!-- optional -->

### [Opção 1]

### Monorepo inical (Modular Monolith)

- Pro: Velocidade máxima de entrega devido à ausência de fricção com infraestrutura distribuída no início.
- Pro: Refatoração simplificada de contratos e APIs internas entre os módulos de negócio.
- Pro: Pipeline único e simples, reduzindo o custo operacional e o tempo de configuração de CI/CD.
- Pro: Gerenciamento centralizado de dependências, garantindo que todo o projeto use as mesmas versões de bibliotecas.
- Con: Risco de acoplamento invisível através de importações diretas de código entre módulos na memória.
- Con: Crescimento do tempo de build (CI) caso não sejam utilizadas ferramentas de build incremental.
- Con: Falta de isolamento físico, mascarando problemas de latência e falhas de rede que ocorrerão no futuro.

### [Opção 2]

- Pro: Isolamento total garantido, impedindo qualquer tipo de acoplamento de código ou memória entre os módulos.
- Pro: Independência de deploy real para cada time e módulo desde o início do desenvolvimento.
- Pro: Liberdade tecnológica, permitindo que cada serviço adote bancos de dados ou linguagens diferentes se necessário.
- Con: Alta complexidade operacional prematura, desviando o foco do time da entrega de valor de negócio para a sustentação de infraestrutura.
- Con: Overhead de gerenciamento, exigindo a manutenção de múltiplos repositórios, pipelines e versionamento de contratos (APIs).
- Con: Ambiente local complexo, tornando difícil para um desenvolvedor rodar a aplicação completa em sua máquina para testes.

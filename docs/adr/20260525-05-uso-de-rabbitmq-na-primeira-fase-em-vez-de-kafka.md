# Uso de RabbitMQ na primeira fase em vez de Kafka

- Status: [accepted]




Technical Story: [description | ticket/issue URL] <!-- optional -->

## Context and Problem Statement

RabbitMQ foi escolhido por reduzir complexidade operacional e acelerar a implementação dos fluxos distribuídos, ao custo de menor capacidade nativa para streaming de eventos em larga escala quando comparado ao Kafka.

## Decision Drivers

- Menor complexidade operacional em comparação ao Kafka.
- Redução da complexidade de infraestrutura para a fase inicial da solução.
- Aceleração da implementação dos fluxos orientados a eventos.
- Menor custo operacional e de manutenção.

## Considered Options

- RabbitMQ: menor complexidade operacional e boa aderência a filas, roteamento e mensageria assíncrona tradicional.
- Kafka: maior capacidade para streaming, retenção e replay de eventos, porém com maior custo operacional e infraestrutura mais complexa. 

## Decision Outcome

Escolhida a "option 1", porque atende bem filas, roteamentos e mensageria assincrona e é mais simples para a fase inicial do projeto.

### Positive Consequences <!-- optional -->

- Simples para a implementação inicial de filas, rotas e manegaeria
- Permite focar na regra de negório no inicio do desenvolvimento
- menor complecidade operacional e de infraestrutura.

### Negative Consequences <!-- optional -->

- não promove retenção e replay de eventos

## Pros and Cons of the Options <!-- optional -->

### [option 1]

#### RabbitMQ:

- Simples adoração e configuraçao
- menor demanda por operacional e infraestrutura
- bom throughput de dados
- focado em mensageria.

### [option 2]

### Kafka:

- maior complexidade operacional e de infraestrutura
- mensagera com retenção e replay de eventos
- suporta high-throughout de dados 


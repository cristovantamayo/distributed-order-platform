# Idempotência via chave persistida

- Status: accepted
- Deciders: Cristovan Tamayo


Technical Story: [description | ticket/issue URL] <!-- optional -->

## Context and Problem Statement

A idempotência é uma garantia da camada de transporte e protocolo, não do modelo de domínio ou da persistência do recurso. Defenderemos a idempotência através de uma Chave de Idempotência (Idempotency Key) enviada pelo cliente no cabeçalho da requisição (padrão IETF). Isso desacopla a segurança contra duplicidade da forma como o banco de dados gera chaves primárias, blindando o sistema contra falhas de infraestrutura e cliques duplos do usuário.

## Decision Drivers <!-- optional -->

- **Resiliência a Falhas de Rede**: O sistema deve ser capaz de lidar com retentativas (retries) automáticas vindas de clientes ou de brokers de mensageria após falhas de conexão ou timeouts, sem gerar efeitos colaterais duplicados.
- **Consistência de Dados e Integridade de Estado**: Operações idênticas executadas mais de uma vez não podem corromper o estado do negócio, duplicar transações financeiras ou criar múltiplos recursos indesejados no banco de dados.

## Considered Options

- [Opção 1]: Chave de Idempotência
- [option 2]: Validação Baseada em Unique Constraints
- [option 3]: Travas Otimistas e Verificação de Estado Interno
- … <!-- numbers of options can vary -->

## Decision Outcome

### Chosen Option: Option 1 (Chave de Idempotência)

Optamos por esta abordagem porque ela isola completamente o mecanismo de resiliência e rede das regras de negócio e da modelagem do banco de dados (atendendo ao pilar de Desacoplamento de Modelo de Dados).Diferente das outras opções, esta estratégia blinda o sistema contra condições de corrida em cenários de alta concorrência e permite proteger qualquer tipo de mutação de estado (como cancelamentos e pagamentos), e não apenas a criação de novos registros.

## Pros and Cons of the Options <!-- optional -->

### [Opção 1]

#### Chave de Idempotência

- Pro: Desacoplamento total entre o ciclo de vida da requisição e o modelo de dados/persistência do banco de dados.
- Pro: Interceptação precoce, bloqueando requisições duplicadas
- Pro: Prevenção contra condições de corrida (Race Conditions) de forma nativa através do controle de estado (ex: bloqueando um segundo clique enquanto o primeiro ainda processa).
- Pro: Retorno idêntico da resposta original, permitindo devolver o mesmo payload salvo no cache caso a operação já tenha sido concluída.
- Con: Introduz nova infraestrutura, exigindo a gerência e manutenção de um banco em memória (como Redis, quando aplicado) com políticas de expiração de chaves (TTL).

### [option 2]

###  Validação Baseada em Unique Constraints

- Pro: Simplicidade inicial, dispensando a necessidade de componentes adicionais de infraestrutura ou caches na borda.
- Pro: Garantia matemática de unicidade no nível mais baixo do sistema (camada de persistência).
- Con: Acoplamento rígido, obrigando as chaves de negócio ou IDs de tabelas a assumirem a responsabilidade de gerenciar falhas de rede do protocolo de transporte.
- Con: Falta de proteção para transições de estado, não funcionando de forma eficiente para operações mutáveis que não geram novas linhas (como cancelar-pedido).
- Con: Sobrecarga no banco de dados, uma vez que a requisição duplicada precisa trafegar por toda a aplicação e disparar uma exceção de banco de dados para ser barrada.

### [option 3]

### Verificação de Estado Interno

- Pro: Foco no estado do negócio, ideal para fluxos de processamento baseados em máquinas de estado bem definidas.
- Pro: Dispensa cabeçalhos específicos, não exigindo que o cliente envie chaves artificiais de controle na requisição.
- Con: Vulnerável a condições de corrida, pois se duas requisições idênticas chegarem ao mesmo milissegundo, ambas podem passar pelo SELECT antes que o primeiro UPDATE aconteça (exigindo locks pessimistas pesados para mitigar).
- Con: Iof / Custo de rede duplicado, forçando o sistema a fazer sempre uma leitura (SELECT) antes de cada escrita (UPDATE/INSERT).
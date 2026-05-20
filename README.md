# N2/3 - Implementacao em Java para RabbitMQ

Projeto Java com RabbitMQ usando `Headers Exchange` chamado `Cardapio` e quatro filas:

- `MCDonnalds`
- `BurguerKing`
- `Komiketo`
- `Buldogs`

## Pre-requisitos

- Java 17 ou superior
- Maven 3.9 ou superior
- Docker e Docker Compose

## Estrutura da solucao

- `docker-compose.yml`: sobe o RabbitMQ com painel web
- `src/main/java/br/com/karol/rabbitmq/RabbitMqConfig.java`: conexao, exchange, filas e bindings
- `src/main/java/br/com/karol/rabbitmq/CardapioPublisher.java`: publica as 4 mensagens
- `src/main/java/br/com/karol/rabbitmq/CardapioConsumer.java`: consome e exibe as mensagens das filas
- `src/main/java/br/com/karol/rabbitmq/CardapioValidation.java`: consome e valida se cada fila recebeu o esperado

## Como subir o RabbitMQ

No diretorio do projeto, execute:

```bash
docker compose up -d
```

Para verificar os containers:

```bash
docker compose ps
```

## Painel do RabbitMQ

- URL: `http://localhost:15672`
- Usuario: `guest`
- Senha: `guest`

## Variaveis de ambiente opcionais

Se quiser alterar a conexao, a aplicacao aceita:

- `RABBITMQ_HOST` (padrao: `localhost`)
- `RABBITMQ_PORT` (padrao: `5672`)
- `RABBITMQ_USER` (padrao: `guest`)
- `RABBITMQ_PASSWORD` (padrao: `guest`)
- `RABBITMQ_VHOST` (padrao: `/`)

Exemplo no PowerShell:

```powershell
$env:RABBITMQ_HOST="localhost"
$env:RABBITMQ_PORT="5672"
```

## Como compilar o projeto

```bash
mvn clean package
```

## Como executar o publisher

```bash
mvn exec:java -Dexec.mainClass=br.com.karol.rabbitmq.CardapioPublisher
```

Esse comando:

- cria o exchange `Cardapio`
- cria as quatro filas
- cria os bindings por headers
- limpa as filas para manter o teste deterministico
- envia as quatro mensagens

## Como executar o consumer

Depois de publicar, execute:

```bash
mvn exec:java -Dexec.mainClass=br.com.karol.rabbitmq.CardapioConsumer
```

Esse comando consome as mensagens das quatro filas e mostra no console o que cada fila recebeu.

## Como validar o recebimento

Depois de publicar, execute:

```bash
mvn exec:java -Dexec.mainClass=br.com.karol.rabbitmq.CardapioValidation
```

Essa validacao:

- le as mensagens de cada fila
- mostra no console o que chegou
- compara com o resultado esperado
- falha com erro se alguma fila receber mensagem indevida ou deixar de receber

## Resultado esperado por fila

- `MCDonnalds`: recebe apenas `Mensagem 1`
- `BurguerKing`: recebe `Mensagem 2` e `Mensagem 4`
- `Komiketo`: recebe `Mensagem 2` e `Mensagem 4`
- `Buldogs`: recebe `Mensagem 1`, `Mensagem 3` e `Mensagem 4`

## Como verificar no painel do RabbitMQ

1. Suba o RabbitMQ com `docker compose up -d`
2. Execute o publisher
3. Acesse `http://localhost:15672`
4. Abra a aba `Exchanges` e confirme o exchange `Cardapio`
5. Abra a aba `Queues and Streams` e confirme as filas:
   - `MCDonnalds`
   - `BurguerKing`
   - `Komiketo`
   - `Buldogs`
6. Clique em cada fila para ver a quantidade de mensagens prontas

Antes da validacao por consumo, a contagem esperada e:

- `MCDonnalds`: `1`
- `BurguerKing`: `2`
- `Komiketo`: `2`
- `Buldogs`: `3`

## Comandos principais

```bash
docker compose up -d
mvn clean package
mvn exec:java -Dexec.mainClass=br.com.karol.rabbitmq.CardapioPublisher
mvn exec:java -Dexec.mainClass=br.com.karol.rabbitmq.CardapioConsumer
mvn exec:java -Dexec.mainClass=br.com.karol.rabbitmq.CardapioValidation
docker compose down
```

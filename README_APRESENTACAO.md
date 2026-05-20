# Apresentacao da Atividade N2/3 - RabbitMQ com Java

## Objetivo da atividade

Implementar uma aplicacao Java que se comunica com o RabbitMQ usando:

- 4 filas
- 1 exchange do tipo `Headers`
- 1 publisher com 4 mensagens roteadas por headers

## O que e RabbitMQ

RabbitMQ e um broker de mensagens. Ele recebe mensagens de uma aplicacao produtora e distribui essas mensagens para filas, permitindo comunicacao assincrona entre sistemas.

## O que sao filas

Filas sao estruturas onde as mensagens ficam armazenadas ate serem consumidas. Cada sistema consumidor pode ler as mensagens da sua propria fila.

## O que e exchange

Exchange e o componente do RabbitMQ responsavel por receber a mensagem do publisher e decidir para quais filas ela deve ser encaminhada.

## O que e Headers Exchange

O `Headers Exchange` roteia mensagens usando cabecalhos (`headers`) definidos na propria mensagem. Em vez de usar routing key, ele compara os headers enviados com os headers configurados nos bindings das filas.

## Diferenca entre `#`, `*` e Headers Exchange

O enunciado cita os coringas `#` e `*`, mas esses coringas pertencem ao `Topic Exchange`.

- `*`: representa exatamente uma palavra
- `#`: representa zero ou mais palavras

Como a atividade exige explicitamente um `Headers Exchange` chamado `Cardapio`, a implementacao foi feita corretamente com `headers` nos bindings e nas mensagens. Assim, a solucao prioriza o tipo de exchange pedido no enunciado.

## Filas criadas

- `MCDonnalds`
- `BurguerKing`
- `Komiketo`
- `Buldogs`

## Exchange criada

- `Cardapio`
- Tipo: `headers`

## Logica de roteamento adotada

Cada fila foi associada a um header proprio:

- `MCDonnalds` -> `mcdonnalds=true`
- `BurguerKing` -> `burguerKing=true`
- `Komiketo` -> `komiketo=true`
- `Buldogs` -> `buldogs=true`

Quando o publisher envia uma mensagem, ele informa nos headers quais destinos devem recebela.

## Como cada mensagem e roteada

### Mensagem 1

Headers enviados:

- `mcdonnalds=true`
- `buldogs=true`

Recebem:

- `MCDonnalds`
- `Buldogs`

### Mensagem 2

Headers enviados:

- `burguerKing=true`
- `komiketo=true`

Recebem:

- `BurguerKing`
- `Komiketo`

### Mensagem 3

Headers enviados:

- `buldogs=true`

Recebe:

- `Buldogs`

### Mensagem 4

Headers enviados:

- `burguerKing=true`
- `komiketo=true`
- `buldogs=true`

Recebem:

- `BurguerKing`
- `Komiketo`
- `Buldogs`

## Tabela de roteamento

| Mensagem | Filas que recebem |
| --- | --- |
| Mensagem 1 | MCDonnalds, Buldogs |
| Mensagem 2 | BurguerKing, Komiketo |
| Mensagem 3 | Buldogs |
| Mensagem 4 | BurguerKing, Komiketo, Buldogs |

## Fluxo da aplicacao

Fluxo simples:

`Publisher -> Exchange Cardapio -> Filas`

1. O publisher envia a mensagem para o exchange `Cardapio`
2. O exchange analisa os headers da mensagem
3. O exchange compara esses headers com os bindings das filas
4. Cada fila que combinar com os headers recebe a mensagem

## Conclusao

A atividade foi implementada em Java com a biblioteca oficial do RabbitMQ, usando um `Headers Exchange` chamado `Cardapio`, quatro filas e um publisher com quatro mensagens roteadas conforme as regras do enunciado. A solucao tambem inclui validacao automatica e instrucoes de execucao local com Docker.

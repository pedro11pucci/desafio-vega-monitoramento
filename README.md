# Vega - Monitoramento de Estoque

API REST e frontend estático para controlar ingredientes armazenados, consultar disponibilidade e registrar movimentações de entrada e saída.

## Arquitetura

O código Java está em `src/main/java/vega/desafio/desafio`, organizado por responsabilidade:

- `controllers`: endpoints REST para ingredientes, armazéns e movimentações.
- `services`: regras de negócio, validações, saldo, capacidade e conversão para DTOs.
- `repositories`: acesso aos dados com Spring Data JPA.
- `entities`: entidades persistidas (`Ingredient`, `Stock`, `StockItem` e `Movement`).
- `dtos`: contratos de entrada e saída da API.
- `enums`: tipos de ingrediente e operação.
- `exceptions`: exceções de domínio e respostas de erro centralizadas.
- `config`: inicialização dos armazéns e configuração CORS do frontend local.

O saldo por ingrediente em cada armazém fica em `StockItem`. `Movement` mantém o histórico de cada entrada e saída. A aplicação inicia cinco armazéns, identificados como `C1` a `C5`.

### Tipos e capacidades

| Tipo | Capacidade máxima |
| --- | ---: |
| `DRY` | 600 |
| `LIQUID` | 500 |
| `REFRIGERATED` | 400 |

Um armazém não pode misturar tipos. Depois que um armazém `DRY` fica vazio, ele precisa aguardar 24 horas antes de receber um tipo diferente.

## Como executar

Pré-requisitos: JDK 21

Na raiz do projeto:

```bash
./mvnw spring-boot:run
```

A API fica disponível em `http://localhost:8080`.

Para executar os testes:

```bash
./mvnw test
```

O teste de contexto Spring usa um H2 em memória para não conflitar com o banco em arquivo.

### Frontend

Com a API em execução, abra `frontend.html` diretamente no navegador. É um HTML estático, que faz requisições para a API e atualiza a página com JavaScript.

## Endpoints

Todos os endpoints retornam e recebem JSON quando aplicável. Os valores de tipo são os nomes do enum: `DRY`, `LIQUID` e `REFRIGERATED`.

### Ingredientes

#### `POST /ingredients`

Registra a entrada de um ingrediente em um armazém. Cria o ingrediente, atualiza o saldo, define o tipo do armazém quando necessário e registra uma movimentação `INPUT`.

Exemplo de corpo:

```json
{
  "name": "Farinha de trigo",
  "type": "DRY",
  "quantity": 125.5,
  "stockId": 1,
  "responsible": "Ana Souza"
}
```

Retorna `201 Created` e os dados da movimentação criada. Nome, responsável, tipo e quantidade positiva e finita são obrigatórios. O serviço também valida o armazém, a compatibilidade do tipo, o período de espera do `DRY` e a capacidade.

#### `GET /ingredients/volume`

Retorna o total líquido armazenado por tipo, somando entradas e subtraindo saídas.

Exemplo:

```json
[
  { "type": "SECO", "totalQuantity": 125.5 },
  { "type": "LIQUIDO", "totalQuantity": 0.0 },
  { "type": "REFRIGERADO", "totalQuantity": 0.0 }
]
```

#### `GET /ingredients/{id}`

Busca um ingrediente pelo ID e retorna seu saldo total em todos os armazéns.

Exemplo: `GET /ingredients/1`

### Armazéns

#### `GET /stocks`

Lista os armazéns com seus IDs, nomes, tipos e data da última troca de tipo.

#### `GET /stocks/available?quantidade={valor}&tipo={tipo}`

Lista armazéns que podem receber a quantidade solicitada sem ultrapassar a capacidade e respeitando o tipo atual e as regras de troca.

Exemplo: `GET /stocks/available?quantidade=50.5&tipo=DRY`

#### `GET /stocks/available_for_sale?tipo={tipo}`

Lista armazéns com volume maior que zero e inclui `availableQuantity`. O filtro `tipo` é opcional.

Exemplos:

- `GET /stocks/available_for_sale`
- `GET /stocks/available_for_sale?tipo=LIQUID`

Se nenhum armazém estiver disponível, retorna `404 Not Found` com a mensagem `Nenhum armazém disponível para venda`.

#### `POST /stocks/{id}/output?quantity={valor}`

Remove do armazém a quantidade solicitada e atualiza os saldos dos ingredientes. A retirada é feita em FIFO, pela ordem de criação dos itens armazenados; se necessário, pode consumir mais de um ingrediente. Cada ingrediente afetado gera uma movimentação `OUTPUT`.

Exemplo de chamada:

```http
POST /stocks/1/output?quantity=10.5
```

Retorna `201 Created` com a lista das movimentações criadas. O campo `responsible` é preenchido como `SALE`.

Exemplo de resposta:

```json
[
  {
    "id": 14,
    "ingredientId": 3,
    "ingredientName": "Farinha de trigo",
    "stockId": 1,
    "stockName": "C1",
    "operationType": "OUTPUT",
    "quantity": 10.5,
    "ingredientType": "DRY",
    "responsible": "SALE",
    "occurredAt": "2026-11-26T14:30:00"
  }
]
```

Quantidade inválida, armazém inexistente ou saldo insuficiente retornam erro `400 Bad Request`.

### Movimentações

#### `GET /movements`

Lista todas as movimentações de entrada e saída, com ingrediente, armazém, tipo de operação, quantidade, responsável e data/hora.

A ordenação é opcional:

- `GET /movements?sortBy=date&order=desc`
- `GET /movements?sortBy=stock&order=asc`

`sortBy` aceita `date` ou `stock`; `order` aceita `asc` ou `desc` e assume `asc` quando omitido junto com `sortBy`. Valores inválidos retornam `400 Bad Request`.

## Erros

As exceções tratadas pelo `GlobalExceptionHandler` retornam JSON com `timestamp`, `status` e `error`. Em geral, validações e parâmetros inválidos retornam `400`; a ausência de armazéns disponíveis para venda retorna `404`.

## Escolhas

- Separação da aplicação por camadas ao invés de domínios
- Utilizar DTOs para entrada e saída de dados
- Utilizar a entidade StockItem para persistir a quantidade dos ingredientes para separar essa responsabilidade e evitar cálculos difíceis com relacionamentos indiretos
- Ingredientes são retirados por ordem de entrada de acordo com a quantidade removida
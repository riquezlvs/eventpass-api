# EventPass

API REST desenvolvida com Spring Boot para cadastro de eventos, gerenciamento de lotes de ingressos, realização de reservas e consulta de métricas de disponibilidade e faturamento potencial.

> **Nota:** Os dados da aplicação são mantidos em memória (`EventoService` e `ReservaService`), sem persistência em banco de dados.

## Tecnologias

- **Java 21**
- **Spring Boot 4.2.0**
- **Spring Web MVC** (`spring-boot-starter-webmvc`)
- **Bean Validation** (`spring-boot-starter-validation`)
- **JUnit 5 & Mockito** (testes unitários e de camada web com `@WebMvcTest`)
- **Maven Wrapper** (`./mvnw` / `mvnw.cmd`)

## Estrutura do Projeto

```text
src/main/java/com/riquezlvs/eventpass
├── controller
│   ├── EventoController.java
│   ├── ReservaController.java
│   └── exception
│       └── GlobalExceptionHandler.java
├── domain
│   ├── Evento.java
│   ├── Lote.java
│   ├── Pedido.java
│   └── exception
│       ├── EventoEncerradoException.java
│       ├── EventoNaoEncontradoException.java
│       ├── LoteEsgotadoException.java
│       ├── LoteNaoEncontradoException.java
│       └── RegraDeNegocioException.java
├── dto
│   ├── ApiErrorResponse.java
│   ├── CampoInvalido.java
│   ├── CriarEventoRequest.java
│   ├── CriarLoteRequest.java
│   ├── EventoResponse.java
│   ├── LoteResponse.java
│   ├── MetricasEventoResponse.java
│   ├── PedidoResponse.java
│   └── ReservaRequest.java
└── service
    ├── EventoService.java
    ├── ReservaService.java
    └── validacao
        ├── ValidadorEstoqueDisponivel.java
        ├── ValidadorEventoAberto.java
        ├── ValidadorLimiteIngressos.java
        └── ValidadorReserva.java
```

## Regras de Negócio

- **Eventos:** o cadastro exige `nome`, `cidade` e `dataHora` futura. A listagem retorna apenas eventos futuros ordenados por data/hora, com filtro opcional por `cidade` (case-insensitive).
- **Lotes:** só podem ser adicionados a eventos que ainda não foram encerrados (`dataHora` no futuro).
- **Reservas:** antes de efetivar o pedido e baixar o estoque do lote, a reserva passa pelos validadores (`ValidadorReserva`):
  - `ValidadorEventoAberto`: impede reservas em eventos já encerrados (`422`).
  - `ValidadorLimiteIngressos`: limita cada reserva a no máximo **3 ingressos** (`422`).
  - `ValidadorEstoqueDisponivel`: garante que há quantidade disponível suficiente no lote (`409`).
- **Métricas:** calcula o total de ingressos disponíveis e o faturamento potencial somando `preço × quantidadeDisponivel` de todos os lotes do evento.

## Endpoints

Base URL padrão: `http://localhost:8080`

| Método | Rota | Descrição | Status de Sucesso |
| :--- | :--- | :--- | :--- |
| `POST` | `/eventos` | Cadastra um novo evento | `201 Created` |
| `GET` | `/eventos` | Lista eventos futuros (query param opcional `cidade`) | `200 OK` |
| `GET` | `/eventos/{id}` | Busca um evento por ID | `200 OK` |
| `GET` | `/eventos/{id}/metricas` | Retorna ingressos disponíveis e faturamento potencial | `200 OK` |
| `POST` | `/eventos/{id}/lotes` | Adiciona um lote de ingressos ao evento | `201 Created` |
| `POST` | `/reservas` | Realiza a reserva de ingressos em um lote | `201 Created` |

Exemplos prontos de requisições podem ser encontrados em [src/test/http.http](src/test/http.http).

### Tratamento de Erros

As exceções são tratadas centralmente pelo `GlobalExceptionHandler` retornando `ApiErrorResponse`:

- `400 Bad Request`: erro de validação nos campos da requisição (`campos` detalha cada campo inválido).
- `404 Not Found`: evento ou lote não encontrado.
- `409 Conflict`: estoque insuficiente no lote.
- `422 Unprocessable Content`: evento encerrado ou regra de negócio violada (ex.: limite de ingressos por reserva).

## Como Executar

### Pré-requisitos

- JDK 21+ configurado na variável de ambiente `JAVA_HOME`.

### Subir a aplicação

```bash
# Linux / macOS
./mvnw spring-boot:run

# Windows (PowerShell / CMD)
.\mvnw.cmd spring-boot:run
```

### Executar os testes

```bash
# Linux / macOS
./mvnw test

# Windows (PowerShell / CMD)
.\mvnw.cmd test
```

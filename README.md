# API de transações

![CI](https://github.com/gabrielmartins7/projeto-1-api-transacoes/actions/workflows/ci.yml/badge.svg)

API REST que recebe transações e devolve estatísticas (quantidade, soma, média, mínimo e máximo) das transações dos últimos 60 segundos. Tudo fica em memória, sem banco de dados.

Projeto de estudo, inspirado no desafio público de backend do Itaú.

**Stack:** Java 25, Spring Boot 4, Maven, JUnit, springdoc-openapi, Micrometer, Docker e GitHub Actions.

## Endpoints

| Método | Caminho | Resposta |
|---|---|---|
| `POST` | `/transacao` | `201` aceita, `422` regra violada, `400` JSON inválido |
| `DELETE` | `/transacao` | `200` e apaga todas as transações |
| `GET` | `/estatistica` | `200` com as estatísticas da janela |

### POST /transacao

```json
{
  "valor": 123.45,
  "dataHora": "2026-12-21T10:00:00-03:00"
}
```

A API responde **sem corpo**:

- **201:** a transação foi guardada.
- **422:** um campo está faltando, o `valor` é negativo ou a `dataHora` está no futuro.
- **400:** o corpo não é um JSON válido, ou um campo veio com o tipo errado (por exemplo `"valor": "abc"`).

### GET /estatistica

```json
{ "count": 3, "sum": 60.5, "avg": 20.166666666666668, "min": 10.0, "max": 30.5 }
```

Sem transações na janela, todos os campos vêm com `0`.

### Exemplos com curl

No PowerShell, use `curl.exe`, porque o `curl` sozinho é outro comando.

```bash
curl -i -X POST localhost:8080/transacao -H "Content-Type: application/json" \
     -d '{"valor": 10.5, "dataHora": "2026-12-21T10:00:00-03:00"}'
curl localhost:8080/estatistica
curl -i -X DELETE localhost:8080/transacao
```

## Como rodar

### Com Docker

Não precisa de Java na máquina.

```bash
docker build -t transacoes .
docker run --rm -p 8080:8080 transacoes
```

### Com Maven

Precisa do **JDK 25** no `JAVA_HOME`. Com outra versão, o build para no início com uma mensagem do `maven-enforcer-plugin`.

```bash
./mvnw spring-boot:run        # Linux/macOS
.\mvnw.cmd spring-boot:run    # Windows
```

### Depois de subir

| Endereço | O que é |
|---|---|
| http://localhost:8080/swagger-ui.html | Documentação interativa (Swagger UI) |
| http://localhost:8080/v3/api-docs | Especificação OpenAPI em JSON |
| http://localhost:8080/actuator/health | Saúde da aplicação |
| http://localhost:8080/actuator/metrics | Métricas (veja a lista abaixo) |

## Configuração

Os valores ficam no `application.properties` e podem ser trocados por variável de ambiente, sem gerar a imagem de novo.

| Propriedade | Variável de ambiente | Padrão | O que faz |
|---|---|---|---|
| `estatistica.janela` | `ESTATISTICA_JANELA` | `60s` | Período que entra no `GET /estatistica` |
| `estatistica.limpeza` | `ESTATISTICA_LIMPEZA` | `10s` | Intervalo da limpeza das transações antigas |
| `server.port` | `SERVER_PORT` | `8080` | Porta HTTP |

```bash
docker run --rm -p 8080:8080 -e ESTATISTICA_JANELA=120s transacoes
```

## Métricas

Além das métricas automáticas do Spring (`http.server.requests`, `jvm.*`), a API publica:

| Métrica | Tipo | O que mede |
|---|---|---|
| `transacoes.recebidas` | Counter | Transações aceitas desde a subida |
| `transacoes.guardadas` | Gauge | Transações em memória agora |
| `transacoes.estatistica.tempo` | Timer | Tempo de cada cálculo de estatística |

Exemplo: http://localhost:8080/actuator/metrics/transacoes.recebidas

## Testes

```bash
./mvnw verify
```

São 26 testes:

- **Unidade do service:** janela de tempo com relógio fixo, limites de 59, 60 e 61 segundos, limpeza e concorrência com 8 threads.
- **Unidade do DTO:** estatística vazia devolve zeros.
- **Integração com MockMvc:** todos os status HTTP, o fluxo completo, health, métricas e a documentação OpenAPI.

## Decisões técnicas

- **`ConcurrentLinkedQueue`:** várias requisições escrevem e leem ao mesmo tempo sem `synchronized`.
- **`Clock` injetado como bean:** os testes usam um relógio parado, então a regra dos 60 segundos é testada sem `sleep` e sem resultado aleatório.
- **Limpeza agendada (`@Scheduled`):** as transações que saíram da janela são removidas da memória, para a fila não crescer para sempre.
- **`@ConfigurationProperties` com record:** a configuração é tipada (`Duration`), com valor padrão no código.
- **Erros sem corpo:** o `@RestControllerAdvice` converte erro de validação em `422` e JSON ilegível em `400`, e registra o motivo no log.
- **Imagem multi-stage:** compila com JDK e roda só com JRE, com usuário sem privilégios.

## Esteira (CI)

Todo pull request para a `main` roda o workflow [`.github/workflows/ci.yml`](.github/workflows/ci.yml):

1. **testes:** `./mvnw -B verify` com Java 25.
2. **imagem:** `docker build` do `Dockerfile`. Só roda se os testes passarem.

A `main` é protegida por um ruleset. Não aceita push direto, e o merge só é liberado com os dois checks verdes.

## Estrutura

```
src/main/java/io/github/gabrielmartins7/transacoes
├── config/       EstatisticaProperties, RelogioConfig, OpenApiConfig
├── controller/   TransacaoController, EstatisticaController, TratadorDeErros
├── dto/          TransacaoRequest, EstatisticaResponse
├── model/        Transacao
└── service/      TransacaoService
```

# Gatling + Scala + VS Code + Jenkins + Grafana

Este projeto foi evoluido de um starter simples para uma base mais completa de performance testing com:

- **Gatling**
- **Scala**
- **Maven Wrapper**
- **VS Code**
- **Jenkins**
- **Docker**
- **Grafana + Prometheus**

O objetivo deste README e servir como material de onboarding para QAs que estao comecando em:

- Gatling
- testes de performance em API
- execucao por linha de comando
- observabilidade com Grafana
- automacao com Jenkins

## 1. O que existe neste projeto

Esta base ja vem organizada para cobrir o que normalmente precisamos em uma suite de performance:

- simulacoes Gatling
- cenarios reutilizaveis
- requests separados
- feeders com massa de teste
- parametros de runtime
- pipeline Jenkins
- observabilidade com Prometheus e Grafana

Em linguagem simples:

- **Gatling** gera a carga
- **Scala** organiza a logica do teste
- **Jenkins** automatiza a execucao
- **Prometheus** coleta metricas da aplicacao
- **Grafana** mostra essas metricas em dashboard
- **HTML do Gatling** continua sendo o relatorio oficial do teste

## 2. Estrutura principal

Arquivos e pastas importantes:

- `src/test/scala/perf/config/RuntimeConfig.scala`
  - centraliza parametros como usuarios, duracao, pauses e base URL
- `src/test/scala/perf/core/BaseSimulation.scala`
  - padroniza protocolo HTTP, assertions globais e logs de inicio/fim
- `src/test/scala/perf/feeders/DemoFeeders.scala`
  - concentra feeders CSV, JSON e dados dinamicos
- `src/test/scala/perf/requests/EcommRequests.scala`
  - requests reutilizaveis da API
- `src/test/scala/perf/scenarios/EcommApiScenarios.scala`
  - cenarios reutilizaveis
- `src/test/scala/perf/simulations/EcommSmokeSimulation.scala`
  - smoke test
- `src/test/scala/perf/simulations/EcommApiRegressionSimulation.scala`
  - simulacao principal de regressao
- `src/test/resources/data`
  - massa de teste
- `Jenkinsfile`
  - pipeline parametrizada
- `docker-compose.observability.yml`
  - sobe Prometheus + Grafana

## 3. Pre-requisitos

### Obrigatorio

- Java JDK
- VS Code

### Recomendado

- Docker Desktop
- Git

### Validacao rapida

No PowerShell:

```powershell
java --version
javac --version
code --version
```

Se quiser usar observabilidade local:

```powershell
docker --version
docker compose version
```

## 4. Como abrir o projeto

### No VS Code

1. `File > Open Folder`
2. selecione:

```text
C:\Users\Pedro\Documents\QA\GATLIN+SCALA+AWS+JHENKINS+DOCKER
```

### Pelo terminal

```powershell
code .
```

## 5. Como pensar este projeto

Para iniciantes, a melhor forma de entender a base e esta:

1. **Request**
   - uma chamada HTTP individual
2. **Scenario**
   - um fluxo com uma ou mais chamadas
3. **Simulation**
   - a classe que executa o scenario com um perfil de carga
4. **Runtime parameters**
   - valores passados na hora da execucao
5. **Observability**
   - o que acontece dentro da aplicacao durante o teste

## 6. Primeiro exemplo de cada feature

Esta secao foi feita para voce mostrar aos QAs como cada parte nasce.

## 6.1 Primeiro request

Arquivo:

- `src/test/scala/perf/requests/EcommRequests.scala`

Exemplo de request:

```scala
def listProducts =
  http("List Products")
    .get("/api/products")
    .check(status.is(200))
```

O que isso ensina:

- `http("...")` da um nome legivel para o relatorio
- `.get("/api/products")` define o endpoint
- `.check(status.is(200))` valida o status esperado

## 6.2 Primeiro scenario

Arquivo:

- `src/test/scala/perf/scenarios/EcommApiScenarios.scala`

Exemplo de scenario:

```scala
val smokeCatalogHealth =
  scenario("Smoke - Catalog Health")
    .exec(EcommRequests.listProducts)
```

O que isso ensina:

- `scenario("...")` representa um fluxo
- `.exec(...)` executa o request
- um scenario pode ter 1 request ou varios

## 6.3 Primeiro scenario com mais de um passo

Exemplo mais realista:

```scala
val browseCatalog =
  scenario("Regression - Browse Catalog")
    .exec(EcommRequests.createSession)
    .pause(1)
    .exec(EcommRequests.listProducts)
    .pause(1)
    .exec(EcommRequests.getProductDetails)
```

O que isso ensina:

- um usuario virtual faz uma sequencia de acoes
- `pause` ajuda a simular comportamento mais realista
- isso fica mais proximo de uma navegacao de API real

## 6.4 Primeira simulation

Arquivo:

- `src/test/scala/perf/simulations/EcommSmokeSimulation.scala`

Exemplo:

```scala
class EcommSmokeSimulation extends BaseSimulation {
  setUp(
    EcommApiScenarios.smokeCatalogHealth.inject(atOnceUsers(1))
  ).protocols(httpProtocol)
}
```

O que isso ensina:

- `extends BaseSimulation` reaproveita config comum
- `setUp(...)` define o que sera executado
- `inject(atOnceUsers(1))` injeta 1 usuario de uma vez

## 6.5 Primeiro feeder

Arquivo:

- `src/test/scala/perf/feeders/DemoFeeders.scala`

Exemplo CSV:

```scala
val productIds = csv("data/productIds.csv").circular
```

Uso no scenario:

```scala
scenario("Product Matrix")
  .feed(DemoFeeders.productIds)
  .exec(EcommRequests.getProductDetails)
```

O que isso ensina:

- `feed(...)` injeta dados dinamicos
- CSV ajuda a evitar hardcode
- `circular` reaproveita os dados continuamente

## 6.6 Primeiro runtime parameter

Arquivo:

- `src/test/scala/perf/config/RuntimeConfig.scala`

Exemplo conceitual:

```scala
val users: Int = Integer.getInteger("vu", 1)
```

O que isso ensina:

- o parametro `vu` vem da linha de comando
- se nada for passado, o default sera `1`

Execucao:

```powershell
.\mvnw.cmd gatling:test "-Dgatling.simulationClass=perf.simulations.EcommSmokeSimulation" "-Dvu=5"
```

## 6.7 Primeiro check de body

Exemplo:

```scala
.check(jsonPath("$.id").exists)
```

O que isso ensina:

- nao basta validar so o status
- tambem queremos validar que a resposta tem a estrutura esperada

## 6.8 Primeira extracao de valor

Exemplo:

```scala
.check(jsonPath("$.id").saveAs("productId"))
```

Uso depois:

```scala
.get("/api/products/#{productId}")
```

O que isso ensina:

- podemos capturar valores dinamicos
- isso permite encadear requests

## 7. Simulacoes prontas da base

## 7.1 `perf.simulations.EcommSmokeSimulation`

Objetivo:

- validar rapidamente se os endpoints principais estao operacionais
- servir como smoke test local e em CI

Fluxo:

1. listar produtos
2. consultar detalhes
3. recriar sessao

Quando usar:

- antes de uma regressao maior
- depois de deploy
- como validacao rapida do ambiente

Execucao:

```powershell
.\mvnw.cmd gatling:test "-Dgatling.simulationClass=perf.simulations.EcommSmokeSimulation" "-Dvu=1"
```

## 7.2 `perf.simulations.EcommApiRegressionSimulation`

Objetivo:

- rodar varios cenarios em uma mesma suite
- suportar regressao de performance API

Perfis principais:

- ramp-up
- steady state
- throttle opcional

Execucao:

```powershell
.\mvnw.cmd gatling:test "-Dgatling.simulationClass=perf.simulations.EcommApiRegressionSimulation" "-Dvu=5" "-DrampUsers=20" "-DtoUsers=20" "-Dduration=60" "-DsteadyState=180"
```

## 8. Como executar no VS Code

Tasks disponiveis:

- `Gatling: Run Simulation`
- `Gatling: Run Smoke`
- `Gatling: Open Latest Report`
- `Gatling: Start Recorder`
- `Observability: Start Grafana Stack`
- `Observability: Stop Grafana Stack`

Arquivo:

- `.vscode/tasks.json`

## 9. Como rodar e ver se a observabilidade esta funcionando

Esta e a parte mais importante para iniciantes.

## 9.1 Suba a stack

Se sua aplicacao expoe metricas, por exemplo em `/actuator/prometheus`:

```powershell
$env:APP_METRICS_JOB="catalog-api"
$env:APP_METRICS_TARGET="host.docker.internal:8080"
$env:APP_METRICS_PATH="/actuator/prometheus"
docker compose -f docker-compose.observability.yml up -d
```

Ou use os valores do exemplo:

- `APP_METRICS_JOB`
- `APP_METRICS_TARGET`
- `APP_METRICS_PATH`

Arquivo de apoio:

- `.env.observability.example`

## 9.2 Veja se os containers subiram

```powershell
docker compose -f docker-compose.observability.yml ps
```

Voce deve ver:

- `perf-prometheus`
- `perf-grafana`

## 9.3 Abra no navegador

- Prometheus: `http://localhost:9090`
- Grafana: `http://localhost:3000`

Credenciais padrao do Grafana:

- user: `admin`
- password: `admin`

## 9.4 Veja se o Prometheus esta coletando a aplicacao

No Prometheus:

1. abra `Status`
2. abra `Targets`

O job que voce configurou deve aparecer como:

- `UP` = funcionando
- `DOWN` = algo esta errado

Se estiver `DOWN`, normalmente e:

- porta errada
- host errado
- path errado
- a aplicacao nao esta expondo metricas

## 9.5 Rode o Gatling

Smoke:

```powershell
.\mvnw.cmd gatling:test "-Dgatling.simulationClass=perf.simulations.EcommSmokeSimulation" "-Dvu=1"
```

Regression:

```powershell
.\mvnw.cmd gatling:test "-Dgatling.simulationClass=perf.simulations.EcommApiRegressionSimulation" "-Dvu=5" "-DrampUsers=20" "-DtoUsers=20" "-Dduration=60" "-DsteadyState=180"
```

## 9.6 Como saber se esta tudo funcionando

Voce valida em 3 lugares:

1. **Terminal**
   - o Gatling precisa terminar com sucesso
2. **HTML do Gatling**
   - fica em `target\gatling`
3. **Grafana**
   - os graficos devem se mover durante o teste

## 9.7 Logs uteis

Para ver logs da stack:

```powershell
docker compose -f docker-compose.observability.yml logs -f
```

Para derrubar tudo:

```powershell
docker compose -f docker-compose.observability.yml down
```

## 10. Dashboard do Grafana

O dashboard `Performance Overview` ja vem provisionado com:

- Application Request Rate
- HTTP Error Rate %
- HTTP 5xx Rate
- Application p95 Latency
- Application p99 Latency
- JVM Heap Usage %
- JVM Threads Live
- Process CPU %
- Process Uptime

O que isso ajuda a responder:

- a app sustentou o volume?
- os erros aumentaram?
- a latencia piorou?
- heap e threads cresceram demais?
- houve sinais de saturacao?

## 11. Jenkins

O pipeline suporta parametros para:

- `ENABLE_OBSERVABILITY`
- `SIMULATION_CLASS`
- `VU`
- `RAMP_USERS`
- `TO_USERS`
- `DURATION`
- `STEADY_STATE`
- `THROTTLE_RPS`
- `BASE_URL`
- `ENVIRONMENT`
- `APP_METRICS_JOB`
- `APP_METRICS_TARGET`
- `APP_METRICS_PATH`

Fluxo:

1. checkout do codigo
2. sobe observabilidade opcionalmente
3. executa o Gatling
4. arquiva `target/gatling`
5. arquiva `target/observability`

Exemplo de uso no Jenkins:

- `ENABLE_OBSERVABILITY = true`
- `SIMULATION_CLASS = perf.simulations.EcommApiRegressionSimulation`
- `APP_METRICS_JOB = catalog-api`
- `APP_METRICS_TARGET = host.docker.internal:8080`
- `APP_METRICS_PATH = /actuator/prometheus`

## 12. Como analisar um teste

## Gatling

Olhe primeiro:

- `OK`
- `KO`
- `p95`
- `p99`
- `throughput`

## Grafana

Olhe depois:

- request rate
- error rate
- 5xx
- heap
- threads
- process CPU

## Juntos

Pense assim:

- Gatling mostra **o que aconteceu do lado do cliente**
- Grafana mostra **o que aconteceu dentro da aplicacao**

## 13. Exemplo de estudo real

Temos um template separado para estudo em um cenario mais proximo de SaaS/enterprise:

- `REAL-WORLD-STUDY-TEMPLATE.md`

Esse arquivo mostra:

- cenario de negocio
- smoke
- regression
- event readiness
- exemplo de leitura do dashboard
- exemplo de pass/fail
- template de analise pos-teste
- como falar disso em entrevista

## 14. Documentacao complementar

Leia tambem:

- `SCALA-NO-PROJETO.md`
- `PERFORMANCE-FRAMEWORK.md`
- `GRAFANA-OBSERVABILITY.md`
- `REAL-WORLD-STUDY-TEMPLATE.md`

## 15. Resumo final para iniciantes

Se voce quiser lembrar so do essencial:

1. o HTML do Gatling continua sendo o report oficial
2. Grafana e Prometheus entram como observabilidade
3. request -> scenario -> simulation e a sequencia mental correta
4. primeiro suba a observabilidade, depois valide `Targets` no Prometheus
5. depois rode o Gatling e veja terminal + HTML + dashboard
6. se quiser automacao, use o Jenkins com `ENABLE_OBSERVABILITY=true`

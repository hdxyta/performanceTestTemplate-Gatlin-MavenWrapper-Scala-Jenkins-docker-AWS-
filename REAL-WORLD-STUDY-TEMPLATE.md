# Real-World Performance Study Template

## Objetivo

Este documento foi criado para transformar a base atual em um **template de estudo realista**, mais proximo do que voce encontraria em um ambiente SaaS, marketplace, media platform ou produto digital de alta escala.

Ele nao usa um produto real de terceiros, mas sim um exemplo inspirado em ambientes "enterprise cloud" que costumam aparecer em empresas com stack parecida com:

- Gatling + Scala
- Jenkins
- Docker
- AWS
- Grafana + Prometheus

Se quiser, voce pode pensar nesse estudo como um caso de uma empresa "tipo Sauce Labs, Datadog, streaming platform ou e-commerce SaaS", mas adaptado para o escopo da vaga.

## 1. Cenario de negocio

### Nome do sistema

`Acme Streaming Commerce Platform`

### Contexto

A empresa opera uma plataforma digital com picos de acesso em campanhas, lancamentos e eventos de alto trafego.

Os fluxos mais sensiveis para performance sao:

- autenticacao
- busca/catalogo
- detalhe de produto ou conteudo
- checkout ou inicio de sessao premium
- APIs de suporte que alimentam front-end e apps

### Objetivo da suite de performance

Garantir que mudancas recentes:

- nao degradem performance
- nao aumentem erro sob carga
- nao reduzam throughput
- nao comprometam readiness para high-traffic events

## 2. Fluxo tecnico do estudo

### Ferramentas

- **Gatling** para gerar carga
- **Scala** para estruturar os testes
- **Jenkins** para execucao automatizada
- **Docker** para padronizar runtime e observabilidade
- **Prometheus** para coletar metricas da aplicacao
- **Grafana** para correlacionar o comportamento da aplicacao com o teste

### Arquitetura mental

1. Jenkins inicia a execucao
2. Opcionalmente sobe a stack de observabilidade
3. Gatling executa a simulacao
4. A aplicacao exposta em `/actuator/prometheus` ou equivalente e coletada pelo Prometheus
5. Grafana mostra as metricas ao longo do teste
6. O HTML do Gatling continua sendo o report oficial de pass/fail

## 3. Exemplo de ambiente realista

### Ambiente alvo

- `BASE_URL=https://api.acme-streaming.internal`
- `APP_METRICS_TARGET=host.docker.internal:8080`
- `APP_METRICS_PATH=/actuator/prometheus`

### Servico sob teste

`catalog-api`

### Endpoint de metricas

`http://host.docker.internal:8080/actuator/prometheus`

### Parametros de observabilidade

```powershell
$env:APP_METRICS_JOB="catalog-api"
$env:APP_METRICS_TARGET="host.docker.internal:8080"
$env:APP_METRICS_PATH="/actuator/prometheus"
docker compose -f docker-compose.observability.yml up -d
```

## 4. Exemplo de estudo por tipo de teste

## 4.1 Smoke performance check

### Objetivo

Validar rapidamente que:

- a API responde
- os checks passam
- o endpoint nao esta quebrado
- o ambiente esta apto para um teste maior

### Exemplo de execucao

```powershell
.\mvnw.cmd gatling:test "-Dgatling.simulationClass=perf.simulations.EcommSmokeSimulation" "-Dvu=1" "-DbaseUrl=https://api.acme-streaming.internal" "-Denvironment=smoke"
```

### O que observar

- `OK` e `KO`
- status code
- tempo medio inicial
- falha de autenticacao ou payload invalido

## 4.2 Regression performance test

### Objetivo

Comparar a versao atual com um baseline anterior para confirmar que a release nao degradou performance.

### Exemplo de execucao

```powershell
.\mvnw.cmd gatling:test "-Dgatling.simulationClass=perf.simulations.EcommApiRegressionSimulation" "-Dvu=5" "-DrampUsers=20" "-DtoUsers=20" "-Dduration=60" "-DsteadyState=180" "-DbaseUrl=https://api.acme-streaming.internal" "-Denvironment=regression"
```

### O que observar

- p95 e p99
- throughput
- erro %
- 5xx
- comparacao com release anterior

## 4.3 High-traffic event readiness

### Objetivo

Simular uma situacao proxima de evento, lancamento ou campanha.

### Exemplo de execucao

```powershell
.\mvnw.cmd gatling:test "-Dgatling.simulationClass=perf.simulations.EcommApiRegressionSimulation" "-Dvu=20" "-DrampUsers=100" "-DtoUsers=100" "-Dduration=300" "-DsteadyState=600" "-DthrottleRps=250" "-DbaseUrl=https://api.acme-streaming.internal" "-Denvironment=event-readiness"
```

### O que observar

- estabilidade durante o plateau
- degradacao progressiva
- erros em burst
- saturacao de CPU, heap, threads
- gargalo em dependencia externa

## 5. Exemplo de configuracao Jenkins

### Uso do pipeline

O pipeline atual suporta:

- `ENABLE_OBSERVABILITY=true`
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

### Exemplo de execucao Jenkins

#### Cenario

Rodar regressao do `catalog-api` com observabilidade ligada.

#### Parametros

- `ENABLE_OBSERVABILITY = true`
- `SIMULATION_CLASS = perf.simulations.EcommApiRegressionSimulation`
- `VU = 5`
- `RAMP_USERS = 20`
- `TO_USERS = 20`
- `DURATION = 60`
- `STEADY_STATE = 180`
- `THROTTLE_RPS = 0`
- `BASE_URL = https://api.acme-streaming.internal`
- `ENVIRONMENT = preprod`
- `APP_METRICS_JOB = catalog-api`
- `APP_METRICS_TARGET = host.docker.internal:8080`
- `APP_METRICS_PATH = /actuator/prometheus`

### Resultado esperado

- Jenkins sobe Prometheus + Grafana
- Gatling executa a simulacao
- HTML do Gatling fica em `target/gatling`
- logs da observabilidade ficam em `target/observability/docker-compose.log`

## 6. Exemplo de leitura do dashboard

### Painel: Application Request Rate

Pergunta:

- a aplicacao sustentou o volume esperado?

### Painel: HTTP Error Rate %

Pergunta:

- houve degradacao funcional sob carga?

### Painel: HTTP 5xx Rate

Pergunta:

- a aplicacao ou alguma dependencia interna comecou a falhar?

### Painel: p95 / p99

Pergunta:

- a latencia de cauda ficou aceitavel?

### Painel: JVM Heap Usage %

Pergunta:

- a memoria cresce de forma saudavel ou da sinais de pressao/leak?

### Painel: JVM Threads Live

Pergunta:

- ha comportamento anormal de concorrencia?

### Painel: Process CPU %

Pergunta:

- o processo esta se aproximando de saturacao?

### Painel: Process Uptime

Pergunta:

- houve restart inesperado ou instabilidade?

## 7. Exemplo de pass/fail realista

### Baseline esperado

- `Error Rate < 1%`
- `HTTP 5xx = 0` ou residual muito baixo e explicado
- `p95 < 800 ms`
- `p99 < 1500 ms`
- `throughput estavel durante steady state`
- sem crescimento anormal de heap

### Fail conditions

- erro acima do tolerado
- 5xx crescente durante steady state
- p95/p99 acima do baseline
- queda de throughput sem aumento planejado de throttle
- sinais de saturacao de CPU, heap ou threads

## 8. Template de analise apos execucao

Use este bloco depois de cada teste:

### Test Summary

- `Simulation:`  
- `Environment:`  
- `Execution Time:`  
- `Workload Profile:`  
- `Base URL:`  

### Result

- `Status: Pass / Fail / Needs Investigation`

### Gatling Findings

- `Total Requests:`  
- `KO:`  
- `p95:`  
- `p99:`  
- `Throughput:`  

### Observability Findings

- `CPU:`  
- `Heap:`  
- `Threads:`  
- `Error Rate:`  
- `5xx:`  

### Technical Risks

-  

### Engineering Follow-up

-  

## 9. Como falar disso em entrevista

### Explicacao curta

> I use Gatling as the execution engine, Jenkins as the orchestration layer, and Grafana plus Prometheus as the observability layer. The Gatling HTML report remains the official pass/fail evidence, while Grafana helps correlate latency, error rate, throughput, JVM health, and process behavior during the run.

### Explicacao consistente

> In a real-world setup, I separate the workload model from the application observability. Gatling tells me what happened from the client and transaction perspective, such as latency, throughput, and failures. Prometheus and Grafana tell me what was happening inside the application during that same window, such as request rate, 5xx behavior, heap growth, thread pressure, and CPU usage. Together, they make troubleshooting much faster and make regression analysis more actionable for engineering teams.

## 10. Como estudar com este template

### Etapa 1

Rode o smoke e confirme que tudo funciona.

### Etapa 2

Suba Grafana + Prometheus com um endpoint real ou mockado.

### Etapa 3

Rode a regressao com carga pequena.

### Etapa 4

Leia:

- Gatling HTML
- Grafana
- logs da aplicacao

### Etapa 5

Preencha o bloco `Test Summary` e `Technical Risks`.

### Etapa 6

Repita com um perfil de carga maior.

## 11. Adaptacao para estudo pessoal

Se voce quiser adaptar isso para um servico proprio, substitua:

- `BASE_URL`
- `APP_METRICS_TARGET`
- `APP_METRICS_PATH`
- nomes dos cenarios
- limites de pass/fail

## 12. Regra pratica final

- Gatling responde: **o teste passou ou nao passou**
- Grafana responde: **o que aconteceu dentro da aplicacao**
- Jenkins responde: **como tornar isso repetivel**
- o engenheiro de performance responde: **qual o risco tecnico e qual a recomendacao**

# Performance Framework

Este projeto foi evoluido para um formato mais proximo de um framework real de performance testing.

## Objetivos

- reduzir hardcode
- melhorar reuso
- permitir execucao local e via Jenkins
- separar cenarios, requests, feeders e configuracao
- deixar a simulacao mais facil de manter
- preparar observabilidade com Grafana + Prometheus

## Estrutura principal

- `src/test/scala/perf/config/RuntimeConfig.scala`
  - centraliza parametros de runtime
- `src/test/scala/perf/core/BaseSimulation.scala`
  - padroniza protocolo HTTP, logging e assertions
- `src/test/scala/perf/feeders/DemoFeeders.scala`
  - concentra massa de teste via CSV, JSON e geracao dinamica
- `src/test/scala/perf/requests/EcommRequests.scala`
  - requests reutilizaveis da API demo
- `src/test/scala/perf/scenarios/EcommApiScenarios.scala`
  - cenarios reutilizaveis
- `src/test/scala/perf/simulations`
  - simulacoes executaveis
- `src/test/resources/data`
  - arquivos de feeders
- `Jenkinsfile`
  - pipeline parametrizada
- `Dockerfile`
  - execucao padronizada em container
- `docker-compose.observability.yml`
  - stack local com Grafana + Prometheus

## Simulacoes disponiveis

- `perf.simulations.EcommSmokeSimulation`
- `perf.simulations.EcommApiRegressionSimulation`
- `example.BasicSimulation`
  - alias do fluxo principal, preservando o nome do starter original

## Parametros de runtime

Voce pode controlar a execucao por linha de comando:

```powershell
.\mvnw.cmd gatling:test -Dgatling.simulationClass=perf.simulations.EcommApiRegressionSimulation -Dvu=5 -DrampUsers=10 -DtoUsers=10 -Dduration=30 -DsteadyState=30 -DthrottleRps=0 -DbaseUrl=https://api-ecomm.gatling.io -Denvironment=local
```

## Perfis de uso

### Smoke

```powershell
.\mvnw.cmd gatling:test -Dgatling.simulationClass=perf.simulations.EcommSmokeSimulation -Dvu=1
```

### Regression

```powershell
.\mvnw.cmd gatling:test -Dgatling.simulationClass=perf.simulations.EcommApiRegressionSimulation -Dvu=5 -DrampUsers=15 -DtoUsers=15 -Dduration=30 -DsteadyState=60
```

## Boas praticas aplicadas

- requests com nomes legiveis
- assertions globais
- checks por request
- extracao de valores dinamicos
- feeders externos
- runtime parameters
- separacao de responsabilidades
- pipeline Jenkins parametrizada
- execucao por Docker
- base para observabilidade com Grafana + Prometheus

## O que ainda pode ser extendido

- autenticacao real via token
- payload templating mais complexo
- ambientes por arquivo
- thresholds especificos por endpoint
- integracao com Gatling Enterprise
- dashboards separados por servico

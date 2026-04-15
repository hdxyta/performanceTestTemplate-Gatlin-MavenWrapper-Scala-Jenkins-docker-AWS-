# QA Quickstart

Guia rapido para o time usar esta base no dia a dia.

## 1. Primeiro teste da vida

Rode este comando:

```powershell
.\mvnw.cmd gatling:test "-Dgatling.simulationClass=perf.simulations.FirstApiSmokeSimulation" "-Dvu=1"
```

O que esse teste faz:

- executa 1 usuario virtual
- chama `List Products`
- valida `status 200`

Se passar, a base esta funcionando.

## 2. Onde olhar o resultado

### Terminal

Voce quer ver:

- `BUILD SUCCESS`

### Relatorio HTML

Fica em:

```text
target\gatling
```

Abra com:

```powershell
ii .\target\gatling
```

## 3. Smoke test

Quando quiser um fluxo um pouco mais completo:

```powershell
.\mvnw.cmd gatling:test "-Dgatling.simulationClass=perf.simulations.EcommSmokeSimulation" "-Dvu=1"
```

## 4. Regression test

Quando quiser carga um pouco mais representativa:

```powershell
.\mvnw.cmd gatling:test "-Dgatling.simulationClass=perf.simulations.EcommApiRegressionSimulation" "-Dvu=5" "-DrampUsers=20" "-DtoUsers=20" "-Dduration=60" "-DsteadyState=180"
```

## 5. Task pronta no VS Code

Tasks disponiveis:

- `Gatling: Run First Test`
- `Gatling: Run Smoke`
- `Gatling: Run Simulation`
- `Gatling: Open Latest Report`

## 6. Observabilidade

Se sua aplicacao expuser metricas:

```powershell
$env:APP_METRICS_JOB="catalog-api"
$env:APP_METRICS_TARGET="host.docker.internal:8080"
$env:APP_METRICS_PATH="/actuator/prometheus"
docker compose -f docker-compose.observability.yml up -d
```

Depois confira:

```powershell
docker compose -f docker-compose.observability.yml ps
```

Abra:

- Prometheus: `http://localhost:9090`
- Grafana: `http://localhost:3000`

No Prometheus:

- `Status > Targets`
- o target deve ficar `UP`

## 7. Checkpoints rapidos

Antes de dizer que "esta funcionando", confirme:

- Java instalado
- comando do Gatling executou
- `BUILD SUCCESS`
- HTML gerado em `target/gatling`
- se observabilidade estiver ligada, target `UP` no Prometheus

## 8. Se der erro

Problemas comuns:

- Java nao instalado
- nome da simulacao errado
- Docker nao iniciado
- porta da app errada
- endpoint de metricas errado

## 9. Sequencia recomendada para iniciantes

1. rode `FirstApiSmokeSimulation`
2. abra o HTML
3. rode `EcommSmokeSimulation`
4. rode `EcommApiRegressionSimulation`
5. depois suba Grafana + Prometheus

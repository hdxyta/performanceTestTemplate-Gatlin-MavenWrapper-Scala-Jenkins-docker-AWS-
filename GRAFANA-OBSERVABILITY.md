# Grafana Observability

## Escolha recomendada

Para esta base gratuita, a opcao principal de observabilidade volta a ser:

- **Grafana**
- **Prometheus**

Motivos:

- sem custo de licenca
- stack muito conhecida no mercado
- boa para portfolio e entrevistas
- suficiente para correlacionar comportamento da aplicacao com a carga do Gatling

## Importante para este projeto

O **relatorio oficial do teste de carga** continua sendo o HTML do Gatling em `target/gatling`.

Grafana e Prometheus entram para:

- observar metricas da aplicacao
- observar metricas de infraestrutura
- correlacionar gargalos durante o teste

Ou seja:

- **Gatling** = evidencia oficial do teste
- **Grafana** = apoio visual e troubleshooting
- **Prometheus** = coleta de metricas

## Arquivos adicionados

- `docker-compose.observability.yml`
- `observability/prometheus/prometheus.yml`
- `observability/grafana/provisioning/datasources/prometheus.yml`
- `observability/grafana/provisioning/dashboards/dashboard.yml`
- `observability/grafana/dashboards/performance-overview.json`

## Como subir

```powershell
docker compose -f docker-compose.observability.yml up -d
```

Ou, apontando para um endpoint real da sua aplicacao:

```powershell
$env:APP_METRICS_JOB="checkout-api"
$env:APP_METRICS_TARGET="host.docker.internal:8080"
$env:APP_METRICS_PATH="/actuator/prometheus"
docker compose -f docker-compose.observability.yml up -d
```

Depois acesse:

- Prometheus: `http://localhost:9090`
- Grafana: `http://localhost:3000`

Credenciais padrao do Grafana:

- user: `admin`
- password: `admin`

## Como o endpoint real funciona nesta base

O `Prometheus` agora e parametrizado por variaveis de ambiente:

- `APP_METRICS_JOB`
- `APP_METRICS_TARGET`
- `APP_METRICS_PATH`

Defaults:

```yaml
APP_METRICS_JOB=app_metrics
APP_METRICS_TARGET=host.docker.internal:8080
APP_METRICS_PATH=/actuator/prometheus
```

## Dashboard adicionado

O dashboard `Performance Overview` inclui:

- Application Request Rate
- HTTP Error Rate %
- HTTP 5xx Rate
- Application p95 Latency
- Application p99 Latency
- JVM Heap Usage %
- JVM Threads Live
- Process CPU %
- Process Uptime

## Como usar junto com o Gatling

1. suba Grafana + Prometheus
2. aponte `APP_METRICS_TARGET` e `APP_METRICS_PATH` para a sua app
3. rode o teste Gatling
4. abra o HTML do Gatling para validar:
   - requests
   - percentis
   - throughput
   - falhas
5. abra o Grafana para correlacionar:
   - request rate da app
   - erro e 5xx
   - p95 e p99
   - heap, threads e CPU do processo

## Jenkins

O `Jenkinsfile` agora pode subir a stack de observabilidade antes da execucao e derrubar no final.

Parametros principais:

- `ENABLE_OBSERVABILITY`
- `APP_METRICS_JOB`
- `APP_METRICS_TARGET`
- `APP_METRICS_PATH`

Quando ligado, o pipeline:

1. sobe `Prometheus + Grafana`
2. executa a simulacao Gatling
3. coleta os logs da stack em `target/observability/docker-compose.log`
4. derruba a stack no `post`

## Regra pratica

- use **Gatling HTML** como relatorio oficial
- use **Grafana** para investigacao visual
- use **Prometheus** como coleta base de metricas

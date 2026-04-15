pipeline {
  agent any

  parameters {
    booleanParam(name: 'ENABLE_OBSERVABILITY', defaultValue: false, description: 'Start Prometheus + Grafana during the run')
    string(name: 'SIMULATION_CLASS', defaultValue: 'perf.simulations.EcommApiRegressionSimulation', description: 'Fully qualified Gatling simulation class')
    string(name: 'VU', defaultValue: '5', description: 'Immediate virtual users for smoke/open profiles')
    string(name: 'RAMP_USERS', defaultValue: '10', description: 'Users added during ramp profile')
    string(name: 'TO_USERS', defaultValue: '10', description: 'Target users per second / steady rate')
    string(name: 'DURATION', defaultValue: '30', description: 'Ramp duration in seconds')
    string(name: 'STEADY_STATE', defaultValue: '30', description: 'Steady-state duration in seconds')
    string(name: 'THROTTLE_RPS', defaultValue: '0', description: 'Optional throttle requests per second')
    string(name: 'BASE_URL', defaultValue: 'https://api-ecomm.gatling.io', description: 'Target base URL')
    string(name: 'ENVIRONMENT', defaultValue: 'jenkins', description: 'Execution environment label')
    string(name: 'APP_METRICS_JOB', defaultValue: 'app_metrics', description: 'Prometheus job name for the target application')
    string(name: 'APP_METRICS_TARGET', defaultValue: 'host.docker.internal:8080', description: 'Prometheus scrape target host:port')
    string(name: 'APP_METRICS_PATH', defaultValue: '/actuator/prometheus', description: 'Prometheus metrics path exposed by the application')
  }

  stages {
    stage('Checkout') {
      steps {
        checkout scm
      }
    }

    stage('Start Observability') {
      when {
        expression { params.ENABLE_OBSERVABILITY }
      }
      steps {
        script {
          withEnv([
            "APP_METRICS_JOB=${params.APP_METRICS_JOB}",
            "APP_METRICS_TARGET=${params.APP_METRICS_TARGET}",
            "APP_METRICS_PATH=${params.APP_METRICS_PATH}"
          ]) {
            if (isUnix()) {
              sh 'docker compose -f docker-compose.observability.yml up -d'
            } else {
              bat 'docker compose -f docker-compose.observability.yml up -d'
            }
          }
        }
      }
    }

    stage('Run Gatling') {
      steps {
        script {
          if (isUnix()) {
            sh """
              chmod +x mvnw
              ./mvnw gatling:test \
                -Dgatling.simulationClass=${params.SIMULATION_CLASS} \
                -Dvu=${params.VU} \
                -DrampUsers=${params.RAMP_USERS} \
                -DtoUsers=${params.TO_USERS} \
                -Dduration=${params.DURATION} \
                -DsteadyState=${params.STEADY_STATE} \
                -DthrottleRps=${params.THROTTLE_RPS} \
                -DbaseUrl=${params.BASE_URL} \
                -Denvironment=${params.ENVIRONMENT}
            """
          } else {
            bat """
              mvnw.cmd gatling:test ^
                -Dgatling.simulationClass=${params.SIMULATION_CLASS} ^
                -Dvu=${params.VU} ^
                -DrampUsers=${params.RAMP_USERS} ^
                -DtoUsers=${params.TO_USERS} ^
                -Dduration=${params.DURATION} ^
                -DsteadyState=${params.STEADY_STATE} ^
                -DthrottleRps=${params.THROTTLE_RPS} ^
                -DbaseUrl=${params.BASE_URL} ^
                -Denvironment=${params.ENVIRONMENT}
            """
          }
        }
      }
    }
  }

  post {
    always {
      script {
        if (params.ENABLE_OBSERVABILITY) {
          if (isUnix()) {
            sh '''
              mkdir -p target/observability
              docker compose -f docker-compose.observability.yml logs --no-color > target/observability/docker-compose.log || true
              docker compose -f docker-compose.observability.yml down || true
            '''
          } else {
            bat '''
              if not exist target\\observability mkdir target\\observability
              docker compose -f docker-compose.observability.yml logs --no-color > target\\observability\\docker-compose.log
              docker compose -f docker-compose.observability.yml down
            '''
          }
        }
      }
      archiveArtifacts artifacts: 'target/gatling/**/*, target/observability/**/*', fingerprint: true, allowEmptyArchive: true
    }
  }
}

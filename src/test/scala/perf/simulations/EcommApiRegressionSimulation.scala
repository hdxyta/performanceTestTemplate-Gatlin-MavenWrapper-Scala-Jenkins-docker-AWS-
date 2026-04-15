package perf.simulations

import io.gatling.core.controller.inject.open.OpenInjectionStep
import io.gatling.core.Predef._
import perf.config.RuntimeConfig
import perf.core.BaseSimulation
import perf.scenarios.EcommApiScenarios

class EcommApiRegressionSimulation extends BaseSimulation {

  private val regressionProfile: Seq[OpenInjectionStep] = Seq(
    rampUsers(RuntimeConfig.rampUsers).during(RuntimeConfig.duration),
    constantUsersPerSec(RuntimeConfig.toUsers).during(RuntimeConfig.steadyState)
  )

  private val smokeProfile: Seq[OpenInjectionStep] = Seq(
    atOnceUsers(RuntimeConfig.users)
  )

  if (RuntimeConfig.useThrottle) {
    setUp(
      EcommApiScenarios.smokeScenario.inject(smokeProfile),
      EcommApiScenarios.regressionScenario.inject(regressionProfile),
      EcommApiScenarios.productMatrixScenario.inject(smokeProfile)
    ).protocols(httpProtocol).assertions(defaultAssertions).throttle(
      reachRps(RuntimeConfig.throttleRps).in(10),
      holdFor(RuntimeConfig.steadyState)
    )
  } else {
    setUp(
      EcommApiScenarios.smokeScenario.inject(smokeProfile),
      EcommApiScenarios.regressionScenario.inject(regressionProfile),
      EcommApiScenarios.productMatrixScenario.inject(smokeProfile)
    ).protocols(httpProtocol).assertions(defaultAssertions)
  }
}

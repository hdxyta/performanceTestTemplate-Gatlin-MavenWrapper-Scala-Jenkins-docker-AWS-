package perf.simulations

import io.gatling.core.Predef._
import perf.config.RuntimeConfig
import perf.core.BaseSimulation
import perf.scenarios.EcommApiScenarios

class FirstApiSmokeSimulation extends BaseSimulation {

  setUp(
    EcommApiScenarios.firstApiScenario.inject(atOnceUsers(RuntimeConfig.users))
  ).protocols(httpProtocol).assertions(defaultAssertions)
}

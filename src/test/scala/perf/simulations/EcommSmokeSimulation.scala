package perf.simulations

import io.gatling.core.Predef._
import perf.config.RuntimeConfig
import perf.core.BaseSimulation
import perf.scenarios.EcommApiScenarios

class EcommSmokeSimulation extends BaseSimulation {

  setUp(
    EcommApiScenarios.smokeScenario.inject(atOnceUsers(RuntimeConfig.users))
  ).protocols(httpProtocol).assertions(defaultAssertions)
}

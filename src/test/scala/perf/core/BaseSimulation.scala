package perf.core

import io.gatling.core.Predef._
import io.gatling.http.Predef._
import perf.config.RuntimeConfig

trait BaseSimulation extends Simulation {

  protected val httpProtocol = http
    .baseUrl(RuntimeConfig.baseUrl)
    .acceptHeader("application/json")
    .contentTypeHeader("application/json")
    .userAgentHeader("Gatling Performance Framework")
    .disableWarmUp

  protected val defaultAssertions: Seq[Assertion] = Seq(
    global.failedRequests.percent.is(0.0),
    global.responseTime.percentile3.lt(3000),
    global.responseTime.percentile4.lt(5000)
  )

  before {
    println("====================================================")
    println(s"Simulation  : ${RuntimeConfig.simulationName}")
    println(s"Environment : ${RuntimeConfig.environment}")
    println(s"Base URL    : ${RuntimeConfig.baseUrl}")
    println(s"Users       : ${RuntimeConfig.users}")
    println(s"Ramp Users  : ${RuntimeConfig.rampUsers}")
    println(s"From Users  : ${RuntimeConfig.fromUsers}")
    println(s"To Users    : ${RuntimeConfig.toUsers}")
    println(s"Duration(s) : ${RuntimeConfig.durationSeconds}")
    println(s"Steady(s)   : ${RuntimeConfig.steadyStateSeconds}")
    println(s"ThrottleRPS : ${RuntimeConfig.throttleRps}")
    println("====================================================")
  }

  after {
    println("====================================================")
    println(s"Finished simulation: ${RuntimeConfig.simulationName}")
    println("====================================================")
  }
}

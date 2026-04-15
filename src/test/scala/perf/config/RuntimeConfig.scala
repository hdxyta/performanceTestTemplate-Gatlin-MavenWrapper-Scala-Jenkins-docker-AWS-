package perf.config

import scala.concurrent.duration._

object RuntimeConfig {

  private def getString(key: String, default: String): String =
    Option(System.getProperty(key)).filter(_.trim.nonEmpty).getOrElse(default)

  private def getInt(key: String, default: Int): Int =
    getString(key, default.toString).toInt

  private def getBoolean(key: String, default: Boolean): Boolean =
    getString(key, default.toString).toBoolean

  val baseUrl: String = getString("baseUrl", "https://api-ecomm.gatling.io")
  val simulationName: String = getString("simulationName", "Ecomm API Regression")
  val environment: String = getString("environment", "local")

  val users: Int = getInt("vu", 1)
  val rampUsers: Int = getInt("rampUsers", users)
  val fromUsers: Int = getInt("fromUsers", users)
  val toUsers: Int = getInt("toUsers", math.max(users, rampUsers))
  val durationSeconds: Int = getInt("duration", 30)
  val steadyStateSeconds: Int = getInt("steadyState", durationSeconds)
  val pauseMinMillis: Int = getInt("pauseMinMs", 500)
  val pauseMaxMillis: Int = getInt("pauseMaxMs", 1500)
  val repeatCount: Int = getInt("repeatCount", 3)
  val throttleRps: Int = getInt("throttleRps", 0)

  val useThrottle: Boolean = throttleRps > 0
  val debugLogging: Boolean = getBoolean("debugLogging", false)

  val pauseMin: FiniteDuration = pauseMinMillis.millis
  val pauseMax: FiniteDuration = pauseMaxMillis.millis
  val duration: FiniteDuration = durationSeconds.seconds
  val steadyState: FiniteDuration = steadyStateSeconds.seconds
}

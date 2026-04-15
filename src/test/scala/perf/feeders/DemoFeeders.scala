package perf.feeders

import com.github.javafaker.Faker
import io.gatling.core.Predef._

import java.util.Locale
import scala.jdk.CollectionConverters._

object DemoFeeders {

  private val faker = new Faker(Locale.ENGLISH)

  val productIds = csv("data/productIds.csv").circular

  val searchTerms = jsonFile("data/searchTerms.json").circular

  val generatedUsers: Iterator[Map[String, Any]] = Iterator.continually {
    Map(
      "virtualUserName" -> faker.name().username(),
      "traceId" -> java.util.UUID.randomUUID().toString
    )
  }

  val generatedHeaders: Iterator[Map[String, Any]] = Iterator.continually {
    Map(
      "xRequestId" -> java.util.UUID.randomUUID().toString,
      "xClient" -> "performance-suite"
    )
  }

  val categoryFeeder: Array[Map[String, Any]] = Array(
    Map("category" -> "all"),
    Map("category" -> "featured"),
    Map("category" -> "bags")
  )
}

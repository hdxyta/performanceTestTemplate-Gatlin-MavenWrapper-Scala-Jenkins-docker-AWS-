package perf.scenarios

import io.gatling.core.Predef._
import perf.feeders.DemoFeeders
import perf.requests.EcommRequests

object EcommApiScenarios {

  val firstApiScenario = scenario("First Test - List Products")
    .exec(EcommRequests.listProducts)

  val smokeScenario = scenario("Smoke - Catalog Health")
    .feed(DemoFeeders.productIds)
    .feed(DemoFeeders.generatedHeaders)
    .exec(EcommRequests.healthRegressionJourney)

  val regressionScenario = scenario("Regression - Browse Catalog")
    .feed(DemoFeeders.generatedUsers)
    .feed(DemoFeeders.generatedHeaders)
    .feed(DemoFeeders.productIds)
    .exec(EcommRequests.browseCatalogJourney)

  val productMatrixScenario = scenario("Regression - Product Matrix")
    .feed(DemoFeeders.generatedHeaders)
    .foreach(Seq("0", "1", "2", "3"), "productId") {
      exec(EcommRequests.getProductById)
    }
}

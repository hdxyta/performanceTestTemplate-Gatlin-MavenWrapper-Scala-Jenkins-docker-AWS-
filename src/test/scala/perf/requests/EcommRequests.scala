package perf.requests

import io.gatling.core.Predef._
import io.gatling.http.Predef._
import perf.config.RuntimeConfig

object EcommRequests {

  val createSession =
    exec(
      http("Create Session")
        .get("/session")
        .check(status.is(200))
        .check(jsonPath("$.sessionId").exists.saveAs("sessionId"))
    )

  val listProducts =
    exec(
      http("List Products")
        .get("/products")
        .check(status.is(200))
        .check(jsonPath("$.products[*].id").findAll.exists)
    )

  val getProductById =
    exec(
      http("Get Product Details")
        .get("/products/#{productId}")
        .check(status.is(200))
        .check(jsonPath("$.id").exists.saveAs("returnedProductId"))
        .check(jsonPath("$.name").exists.saveAs("productName"))
    )

  val verifySessionStillValid =
    exec(
      http("Recreate Session")
        .get("/session")
        .header("x-request-id", "#{xRequestId}")
        .check(status.is(200))
        .check(jsonPath("$.message").is("Session created"))
    )

  val browseCatalogJourney =
    createSession
      .pause(RuntimeConfig.pauseMin, RuntimeConfig.pauseMax)
      .exec(listProducts)
      .pause(RuntimeConfig.pauseMin, RuntimeConfig.pauseMax)
      .repeat(RuntimeConfig.repeatCount, "catalogLoop") {
        exec(getProductById)
          .pause(RuntimeConfig.pauseMin, RuntimeConfig.pauseMax)
      }

  val healthRegressionJourney =
    exec(listProducts)
      .pause(RuntimeConfig.pauseMin, RuntimeConfig.pauseMax)
      .exec(getProductById)
      .pause(RuntimeConfig.pauseMin, RuntimeConfig.pauseMax)
      .exec(verifySessionStillValid)
}

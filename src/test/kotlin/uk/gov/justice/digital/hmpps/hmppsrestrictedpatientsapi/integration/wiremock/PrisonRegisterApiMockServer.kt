package uk.gov.justice.digital.hmpps.hmppsrestrictedpatientsapi.integration.wiremock

import com.github.tomakehurst.wiremock.WireMockServer
import com.github.tomakehurst.wiremock.client.ResponseDefinitionBuilder
import com.github.tomakehurst.wiremock.client.WireMock.aResponse
import com.github.tomakehurst.wiremock.client.WireMock.get
import com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo
import com.github.tomakehurst.wiremock.client.WireMock.urlMatching

class PrisonRegisterApiMockServer : WireMockServer(8101) {
  fun stubHealth() {
    stubFor(get(urlEqualTo("/health/ping")).willReturn(json("""{ "status": "UP" }""")))
  }

  fun stubGetAgency(
    agencyId: String,
    agencyType: String,
    active: Boolean = true,
    description: String = "$agencyId description",
    longDescription: String = "$agencyId long description",
  ) {
    stubFor(
      get(urlEqualTo("/api/agencies/$agencyId")).willReturn(
        json(
          """
          {
            "agencyId": "$agencyId",
            "description": "$description",
            "longDescription": "$longDescription",
            "agencyType": "$agencyType",
            "active": $active,
            "addresses": [],
            "phones": [],
            "emails": []
          }
          """.trimIndent(),
        ),
      ),
    )
  }

  fun stubMoorlandAndHazelwood() {
    stubGetAgency(
      "MDI",
      "PRISON",
      description = "Moorland (HMP & YOI)",
      longDescription = "HMP & YOI Moorland Prison near Doncaster",
    )
    stubGetAgency("HAZLWD", "SECURE_HOSPITAL", description = "Hazelwood House", longDescription = "Hazelwood House")
  }

  fun stubGetAgencyNotFound(agencyId: String) {
    stubFor(
      get(urlEqualTo("/api/agencies/$agencyId"))
        .willReturn(json("""{ "status": 404, "developerMessage": "Agency $agencyId not found" }""", status = 404)),
    )
  }

  fun stubServerError() {
    stubFor(get(urlMatching("/api/.*")).willReturn(json("{}", status = 503)))
  }

  private fun json(body: String, status: Int = 200): ResponseDefinitionBuilder = aResponse()
    .withHeader("Content-Type", "application/json")
    .withStatus(status)
    .withBody(body)
}

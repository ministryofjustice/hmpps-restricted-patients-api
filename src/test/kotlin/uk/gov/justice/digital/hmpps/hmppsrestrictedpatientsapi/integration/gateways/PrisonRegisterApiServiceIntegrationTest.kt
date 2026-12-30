package uk.gov.justice.digital.hmpps.hmppsrestrictedpatientsapi.integration.gateways

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.web.reactive.function.client.WebClientResponseException
import uk.gov.justice.digital.hmpps.hmppsrestrictedpatientsapi.gateways.PrisonRegisterApiService
import uk.gov.justice.digital.hmpps.hmppsrestrictedpatientsapi.integration.wiremock.OAuthMockServer
import uk.gov.justice.digital.hmpps.hmppsrestrictedpatientsapi.integration.wiremock.PrisonRegisterApiMockServer
import uk.gov.justice.digital.hmpps.hmppsrestrictedpatientsapi.model.response.Agency
import uk.gov.justice.hmpps.test.kotlin.auth.WithMockAuthUser

@ActiveProfiles("test")
@SpringBootTest
@WithMockAuthUser
class PrisonRegisterApiServiceIntegrationTest {

  @Autowired
  private lateinit var prisonRegisterApiService: PrisonRegisterApiService

  @BeforeEach
  fun resetStubs() {
    prisonRegisterApiMockServer.resetAll()
  }

  @Nested
  inner class GetAgency {
    @ParameterizedTest
    @CsvSource("PRISON,INST", "HOSPITAL,HOSPITAL", "SECURE_HOSPITAL,HSHOSP", "COURT,COURT")
    fun `should return agency with the NOMIS type code`(registerType: String, expectedType: String) {
      prisonRegisterApiMockServer.stubGetAgency("ABCDEF", registerType)

      assertThat(prisonRegisterApiService.getAgency("ABCDEF")).isEqualTo(
        Agency(
          agencyId = "ABCDEF",
          description = "ABCDEF description",
          longDescription = "ABCDEF long description",
          agencyType = expectedType,
          active = true,
        ),
      )
    }

    @Test
    fun `should return an agency that is no longer active`() {
      prisonRegisterApiMockServer.stubGetAgency("HAZLWD", "SECURE_HOSPITAL", active = false)

      assertThat(prisonRegisterApiService.getAgency("HAZLWD")?.active).isFalse()
    }

    @Test
    fun `should return null if not found`() {
      prisonRegisterApiMockServer.stubGetAgencyNotFound("MDI")

      val agency = prisonRegisterApiService.getAgency("MDI")

      assertThat(agency).isNull()
    }

    @ParameterizedTest
    @ValueSource(strings = ["", "  ", "M", "TOOLONG"])
    fun `should return null without calling the register if the ID cannot be valid`(agencyId: String) {
      prisonRegisterApiMockServer.stubServerError()

      assertThat(prisonRegisterApiService.getAgency(agencyId)).isNull()
    }

    @Test
    fun `should throw exception if error`() {
      prisonRegisterApiMockServer.stubServerError()

      assertThrows<WebClientResponseException.ServiceUnavailable> {
        prisonRegisterApiService.getAgency("MDI")
      }
    }
  }

  companion object {
    @JvmField
    internal val prisonRegisterApiMockServer = PrisonRegisterApiMockServer()

    @JvmField
    internal val oAuthMockServer = OAuthMockServer()

    @BeforeAll
    @JvmStatic
    fun startMocks() {
      prisonRegisterApiMockServer.start()
      oAuthMockServer.start()
      oAuthMockServer.stubGrantToken()
    }

    @AfterAll
    @JvmStatic
    fun stopMocks() {
      prisonRegisterApiMockServer.stop()
      oAuthMockServer.stop()
    }
  }
}

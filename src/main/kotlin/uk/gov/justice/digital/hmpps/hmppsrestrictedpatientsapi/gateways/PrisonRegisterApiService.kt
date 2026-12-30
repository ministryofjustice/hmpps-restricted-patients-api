package uk.gov.justice.digital.hmpps.hmppsrestrictedpatientsapi.gateways

import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.stereotype.Service
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.WebClientResponseException
import org.springframework.web.reactive.function.client.bodyToMono
import reactor.core.publisher.Mono
import uk.gov.justice.digital.hmpps.hmppsrestrictedpatientsapi.model.response.Agency

@Service
class PrisonRegisterApiService(@Qualifier("prisonRegisterSystemClient") private val prisonRegisterSystemClient: WebClient) {

  // Returns the agency whether or not it is still active
  fun getAgency(agencyId: String): Agency? = agencyId
    // the register refuses any other length, and no agency has one
    .takeIf { it.isNotBlank() && it.length in 2..6 }
    ?.let { fetchAgency(it) }

  private fun fetchAgency(agencyId: String): Agency? = prisonRegisterSystemClient
    .get()
    .uri("/api/agencies/{agencyId}", agencyId)
    .retrieve()
    .bodyToMono<RegisterAgency>()
    .onErrorResume(WebClientResponseException.NotFound::class.java) {
      Mono.empty()
    }
    .block()
    ?.toAgency()
}

private data class RegisterAgency(
  val agencyId: String,
  val description: String?,
  val longDescription: String?,
  val agencyType: String,
  val active: Boolean,
) {
  fun toAgency() = Agency(
    agencyId = agencyId,
    description = description,
    longDescription = longDescription,
    agencyType = nomisAgencyTypes[agencyType] ?: agencyType,
    active = active,
  )
}

// The register has its own names for agency types, but callers of this API expect the NOMIS codes
private val nomisAgencyTypes = mapOf(
  "PRISON" to "INST",
  "HOSPITAL" to "HOSPITAL",
  "SECURE_HOSPITAL" to "HSHOSP",
)

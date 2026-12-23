package uk.gov.justice.digital.hmpps.hmppsrestrictedpatientsapi.gateways

import org.springframework.core.ParameterizedTypeReference
import org.springframework.stereotype.Service
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.WebClientResponseException
import org.springframework.web.reactive.function.client.bodyToMono
import reactor.core.publisher.Mono
import uk.gov.justice.digital.hmpps.hmppsrestrictedpatientsapi.model.response.Agency
import uk.gov.justice.digital.hmpps.hmppsrestrictedpatientsapi.model.response.MovementResponse

@Service
class PrisonApiQueryService(private val prisonApiSystemClient: WebClient) {

  fun getLatestMovements(offenderNo: String): List<MovementResponse> = prisonApiSystemClient
    .post()
    .uri("/movements/offenders?latestOnly=true&allBookings=false")
    .bodyValue(
      listOf(
        offenderNo,
      ),
    )
    .retrieve()
    .bodyToMono(object : ParameterizedTypeReference<List<MovementResponse>>() {})
    .block()!!

  fun getAgencyLocationsByType(type: String): List<Agency> = prisonApiSystemClient
    .get()
    .uri("/agencies/type/{type}", type)
    .retrieve()
    .bodyToMono(object : ParameterizedTypeReference<List<Agency>>() {})
    .block()!!

  fun getAgency(agencyId: String): Agency? = prisonApiSystemClient
    .get()
    .uri("/agencies/{agencyId}", agencyId)
    .retrieve()
    .bodyToMono<Agency>()
    .onErrorResume(WebClientResponseException.NotFound::class.java) {
      Mono.empty()
    }
    .block()
}

class InmateDetail(val offenderNo: String)

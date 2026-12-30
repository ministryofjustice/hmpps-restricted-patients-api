package uk.gov.justice.digital.hmpps.hmppsrestrictedpatientsapi.gateways

import org.springframework.core.ParameterizedTypeReference
import org.springframework.stereotype.Service
import org.springframework.web.reactive.function.client.WebClient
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
}

class InmateDetail(val offenderNo: String)

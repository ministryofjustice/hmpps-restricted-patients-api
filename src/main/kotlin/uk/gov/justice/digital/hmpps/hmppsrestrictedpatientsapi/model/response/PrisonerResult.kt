package uk.gov.justice.digital.hmpps.hmppsrestrictedpatientsapi.model.response

import java.time.LocalDate

data class PrisonerResult(
  val prisonerNumber: String,
  // null when the prisoner has never had a booking
  val bookingId: Long?,
  // for example ACTIVE IN, ACTIVE OUT, INACTIVE OUT
  val status: String?,
  val conditionalReleaseDate: LocalDate?,
  val sentenceExpiryDate: LocalDate?,
  val recall: Boolean?,
  // will be null if no sentences set
  val indeterminateSentence: Boolean?,
  // can be null for some reason
  val legalStatus: String?,
  val lastMovementTypeCode: String?,
  val lastMovementReasonCode: String?,
) {

  fun isActive(): Boolean = status?.startsWith("ACTIVE") ?: false

  // I think this is due to dodgy sentence data, but some of the recalls have legal status of INDETERMINATE_SENTENCE
  // so try to only include ones that are actually recalls
  fun isRecallPastSentenceExpiry(now: LocalDate): Boolean = recall == true && (legalStatus == "SENTENCED" || legalStatus == "RECALL") && sentenceExpiryDate?.isBefore(now) ?: false

  fun isNotRecallPastConditionalRelease(now: LocalDate): Boolean = recall == false && legalStatus == "SENTENCED" && conditionalReleaseDate?.isBefore(now) ?: false
}

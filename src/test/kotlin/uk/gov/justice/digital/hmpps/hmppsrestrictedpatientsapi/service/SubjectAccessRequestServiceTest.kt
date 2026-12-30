package uk.gov.justice.digital.hmpps.hmppsrestrictedpatientsapi.service

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.anyString
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import uk.gov.justice.digital.hmpps.hmppsrestrictedpatientsapi.dataBuilders.HOSPITAL
import uk.gov.justice.digital.hmpps.hmppsrestrictedpatientsapi.dataBuilders.PRISON
import uk.gov.justice.digital.hmpps.hmppsrestrictedpatientsapi.dataBuilders.makeRestrictedPatient
import uk.gov.justice.digital.hmpps.hmppsrestrictedpatientsapi.gateways.PrisonRegisterApiService
import uk.gov.justice.digital.hmpps.hmppsrestrictedpatientsapi.repositories.RestrictedPatientsRepository
import uk.gov.justice.digital.hmpps.hmppsrestrictedpatientsapi.services.SubjectAccessRequestService
import java.time.LocalDateTime
import java.util.Optional

class SubjectAccessRequestServiceTest {
  private val restrictedPatientsRepository: RestrictedPatientsRepository = mock()
  private val prisonRegisterApiService: PrisonRegisterApiService = mock()
  private val service = SubjectAccessRequestService(restrictedPatientsRepository, prisonRegisterApiService)

  @Nested
  inner class GetRestrictedPatient {
    @Test
    fun `throws entity not found`() {
      whenever(restrictedPatientsRepository.findById(any())).thenReturn(Optional.empty())

      assertThat(service.getPrisonContentFor("A12345", null, null)).isNull()
    }

    @Test
    fun `by prison number with no agency information`() {
      whenever(restrictedPatientsRepository.findById(anyString())).thenReturn(
        Optional.of(makeRestrictedPatient()),
      )

      val restrictedPatient = service.getPrisonContentFor("A12345", null, null)?.content

      assertThat(restrictedPatient).extracting("prisonerNumber").isEqualTo("A12345")
      assertThat(restrictedPatient).extracting("supportingPrisonId").isEqualTo(PRISON.agencyId)
      assertThat(restrictedPatient).extracting("hospitalLocationCode").isEqualTo(HOSPITAL.agencyId)
      assertThat(restrictedPatient).extracting("hospitalLocationDescription").isEqualTo(HOSPITAL.agencyId)
      assertThat(restrictedPatient).extracting("commentText").isEqualTo("test")
      assertThat(restrictedPatient).extracting("dischargeTime").isEqualTo(LocalDateTime.parse("2020-10-10T20:00:01"))
      assertThat(restrictedPatient).extracting("createdDate").isEqualTo(LocalDateTime.parse("2020-10-10T20:00:01"))
      assertThat(restrictedPatient).extracting("createdUsername").isEqualTo("ITAG_USER")
      assertThat(restrictedPatient).extracting("modifiedDate").isNull()
      assertThat(restrictedPatient).extracting("modifiedUsername").isNull()
    }

    @Test
    fun `by prison number with agency information`() {
      whenever(restrictedPatientsRepository.findById(anyString())).thenReturn(
        Optional.of(makeRestrictedPatient()),
      )
      whenever(prisonRegisterApiService.getAgency(HOSPITAL.agencyId)).thenReturn(HOSPITAL)

      val restrictedPatient = service.getPrisonContentFor("A12345", null, null)?.content

      assertThat(restrictedPatient).extracting("hospitalLocationDescription").isEqualTo(HOSPITAL.description)
    }

    @Test
    fun `populates modified date and username when set`() {
      whenever(restrictedPatientsRepository.findById(anyString())).thenReturn(
        Optional.of(
          makeRestrictedPatient(
            modifyDateTime = LocalDateTime.parse("2021-05-05T10:11:12"),
            modifyUserId = "EDITOR",
          ),
        ),
      )

      val restrictedPatient = service.getPrisonContentFor("A12345", null, null)?.content

      assertThat(restrictedPatient).extracting("modifiedDate").isEqualTo(LocalDateTime.parse("2021-05-05T10:11:12"))
      assertThat(restrictedPatient).extracting("modifiedUsername").isEqualTo("EDITOR")
    }

    @Test
    fun `returns content when created username is null`() {
      whenever(restrictedPatientsRepository.findById("A12345")).thenReturn(
        Optional.of(
          makeRestrictedPatient(
            createUserId = null,
          ),
        ),
      )

      val restrictedPatient = service.getPrisonContentFor("A12345", null, null)?.content

      assertThat(restrictedPatient).extracting("prisonerNumber").isEqualTo("A12345")
      assertThat(restrictedPatient).extracting("hospitalLocationCode").isEqualTo(HOSPITAL.agencyId)
      assertThat(restrictedPatient).extracting("createdUsername").isNull()
    }
  }
}

package com.alpacaflow.meditrackplatform.organization.domain;

import com.alpacaflow.meditrackplatform.organization.domain.model.aggregates.Organization;
import com.alpacaflow.meditrackplatform.organization.domain.model.aggregates.SeniorCitizen;
import com.alpacaflow.meditrackplatform.organization.domain.model.commands.CreateAdminCommand;
import com.alpacaflow.meditrackplatform.organization.domain.model.commands.CreateOrganizationCommand;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Calendar;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests of the Organization context: organization types, command validation
 * and the assignment rules of a senior citizen (same organization, doctor OR caregiver).
 */
class OrganizationDomainTests {

    @Test
    void organizationTypeDefinesClinicOrResidence() {
        assertThat(new Organization("Clínica San Pablo", "clinic").isClinic()).isTrue();
        assertThat(new Organization("Casa Esperanza", "resident").isResidence()).isTrue();
        assertThat(new Organization("Casa Esperanza", "resident").isClinic()).isFalse();
    }

    @Test
    void createOrganizationCommandOnlyAcceptsClinicOrResident() {
        assertThat(new CreateOrganizationCommand("Clínica San Pablo", "clinic").type()).isEqualTo("clinic");
        assertThatThrownBy(() -> new CreateOrganizationCommand("Clínica San Pablo", "hospital"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new CreateOrganizationCommand(" ", "clinic"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void createAdminCommandRequiresPositiveIdsAndNames() {
        assertThatThrownBy(() -> new CreateAdminCommand(0L, 1L, "Ana", "Torres")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new CreateAdminCommand(1L, null, "Ana", "Torres")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new CreateAdminCommand(1L, 1L, "", "Torres")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void seniorCitizenAgeIsCalculatedFromBirthDate() {
        var birth = Calendar.getInstance();
        birth.add(Calendar.YEAR, -80);
        birth.add(Calendar.DAY_OF_MONTH, -1);

        var seniorCitizen = seniorCitizen(organization(1L), birth.getTime());

        assertThat(seniorCitizen.getAge()).isEqualTo(80);
        assertThat(seniorCitizen.getFullName()).isEqualTo("Rosa Quispe");
    }

    @Test
    void seniorCitizenIsAssignedToADoctorOfTheSameOrganization() {
        var seniorCitizen = seniorCitizen(organization(1L), new Date(-788918400000L));

        seniorCitizen.assignToDoctor(5L, 1L);

        assertThat(seniorCitizen.isAssignedToDoctor(5L)).isTrue();
        assertThat(seniorCitizen.isAssignedToAnyCaregiver()).isFalse();
    }

    @Test
    void seniorCitizenCannotBeAssignedToADoctorOfAnotherOrganization() {
        var seniorCitizen = seniorCitizen(organization(1L), new Date(-788918400000L));

        assertThatThrownBy(() -> seniorCitizen.assignToDoctor(5L, 2L)).isInstanceOf(IllegalStateException.class);
        assertThat(seniorCitizen.isAssignedToAnyDoctor()).isFalse();
    }

    @Test
    void seniorCitizenIsAssignedToDoctorsOrCaregiversButNotBoth() {
        var seniorCitizen = seniorCitizen(organization(1L), new Date(-788918400000L));
        seniorCitizen.assignToCaregiver(8L, 1L);

        assertThatThrownBy(() -> seniorCitizen.assignToDoctor(5L, 1L)).isInstanceOf(IllegalStateException.class);
        assertThat(seniorCitizen.isAssignedToCaregiver(8L)).isTrue();

        seniorCitizen.unassignFromCaregiver(8L, 1L);
        seniorCitizen.assignToDoctor(5L, 1L);
        assertThat(seniorCitizen.isAssignedTo(5L)).isTrue();
    }

    private Organization organization(Long id) {
        var organization = new Organization("Clínica San Pablo", "clinic");
        ReflectionTestUtils.setField(organization, "id", id);
        return organization;
    }

    private SeniorCitizen seniorCitizen(Organization organization, Date birthDate) {
        return new SeniorCitizen(organization, "Rosa", "Quispe", birthDate, "female",
                58.5, "08123456", 1.55, "https://example.com/rosa.png", 1L);
    }
}

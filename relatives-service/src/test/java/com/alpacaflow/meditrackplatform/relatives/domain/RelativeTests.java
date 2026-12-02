package com.alpacaflow.meditrackplatform.relatives.domain;

import com.alpacaflow.meditrackplatform.relatives.domain.model.aggregates.Relative;
import com.alpacaflow.meditrackplatform.relatives.domain.model.commands.CreateRelativeCommand;
import com.alpacaflow.meditrackplatform.relatives.domain.model.entities.SeniorCitizen;
import com.alpacaflow.meditrackplatform.relatives.domain.model.valueobjects.PlanType;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests of the Relative aggregate and its creation command: domain rules only.
 */
class RelativeTests {

    private final SeniorCitizen seniorCitizen = new SeniorCitizen("Rosa", "Quispe", "08123456", "female",
            1.55f, "1945-01-01", 58.5f, "https://example.com/rosa.png", "1");

    @Test
    void newRelativeStartsWithTheFreemiumPlan() {
        var relative = new Relative("Lucía", "Pérez", "987654321", 3L, seniorCitizen);

        assertThat(relative.getPlan()).isEqualTo(PlanType.FREEMIUM);
        assertThat(relative.getUserId()).isEqualTo(3L);
        assertThat(relative.getSeniorCitizen().getDni()).isEqualTo("08123456");
    }

    @Test
    void userIdIsOptional() {
        var relative = new Relative("Lucía", "Pérez", "987654321", seniorCitizen);

        assertThat(relative.getUserId()).isNull();
    }

    @Test
    void commandAcceptsARelativeWithoutUser() {
        var command = new CreateRelativeCommand(null, "Lucía", "Pérez", "987654321", "PREMIUM", 1L);

        assertThat(command.userId()).isNull();
        assertThat(command.planType()).isEqualTo("PREMIUM");
    }

    @Test
    void commandRejectsMissingPersonalData() {
        assertThatThrownBy(() -> new CreateRelativeCommand(3L, " ", "Pérez", "987654321", "FREEMIUM", 1L))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new CreateRelativeCommand(3L, "Lucía", "Pérez", "", "FREEMIUM", 1L))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new CreateRelativeCommand(3L, "Lucía", "Pérez", "987654321", null, 1L))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void commandRequiresAPositiveSeniorCitizenId() {
        assertThatThrownBy(() -> new CreateRelativeCommand(3L, "Lucía", "Pérez", "987654321", "FREEMIUM", 0L))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new CreateRelativeCommand(3L, "Lucía", "Pérez", "987654321", "FREEMIUM", null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}

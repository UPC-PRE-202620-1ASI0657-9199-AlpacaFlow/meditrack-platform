package com.alpacaflow.meditrackplatform.monitoring.domain;

import com.alpacaflow.meditrackplatform.monitoring.domain.model.aggregates.Alert;
import com.alpacaflow.meditrackplatform.monitoring.domain.model.commands.CreateAlertCommand;
import com.alpacaflow.meditrackplatform.monitoring.domain.model.valueobjects.BloodPressureThreshold;
import com.alpacaflow.meditrackplatform.monitoring.domain.model.valueobjects.EAlertType;
import com.alpacaflow.meditrackplatform.monitoring.domain.model.valueobjects.HeartRateThreshold;
import com.alpacaflow.meditrackplatform.monitoring.domain.model.valueobjects.OxygenThreshold;
import com.alpacaflow.meditrackplatform.monitoring.domain.model.valueobjects.TemperatureThreshold;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests of the Alert aggregate and of the safe ranges of each vital sign.
 */
class AlertTests {

    @Test
    void alertIsDangerAndDescribesTheMeasurement() {
        var alert = new Alert(new CreateAlertCommand(1L, 145, "HEART_RATE"));

        assertThat(alert.getAlertType()).isEqualTo(EAlertType.DANGER);
        assertThat(alert.getDeviceId()).isEqualTo(1L);
        assertThat(alert.getMessage()).isEqualTo("Abnormal heart rate recorded: 145 bpm");
        assertThat(alert.getRegisteredAt()).isNotNull();
    }

    @Test
    void messageDependsOnTheMeasurementType() {
        assertThat(new Alert(1L, 85, "OXYGEN").getMessage()).isEqualTo("Low oxygen saturation recorded: 85%");
        assertThat(new Alert(1L, 200, "BLOOD_PRESSURE").getMessage()).isEqualTo("Abnormal blood pressure recorded: 200 mmHg");
        assertThat(new Alert(1L, 39.5, "TEMPERATURE").getMessage()).startsWith("High temperature recorded: 39");
    }

    @Test
    void commandRequiresDeviceAndMeasurementType() {
        assertThatThrownBy(() -> new CreateAlertCommand(null, 145, "HEART_RATE")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new CreateAlertCommand(1L, 145, " ")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void defaultSafeRangesOfEachVitalSign() {
        assertThat(new HeartRateThreshold().isViolatedBy(49)).isTrue();
        assertThat(new HeartRateThreshold().isViolatedBy(120)).isFalse();
        assertThat(new TemperatureThreshold().isViolatedBy(38.5)).isTrue();
        assertThat(new TemperatureThreshold().isViolatedBy(36.8)).isFalse();
        assertThat(new OxygenThreshold().isViolatedBy(89)).isTrue();
        assertThat(new OxygenThreshold().isViolatedBy(90)).isFalse();
        assertThat(new BloodPressureThreshold().isViolatedBy(181)).isTrue();
        assertThat(new BloodPressureThreshold().isViolatedBy(120)).isFalse();
    }

    @Test
    void safeRangeMinimumMustBeBelowMaximum() {
        assertThatThrownBy(() -> new HeartRateThreshold(120, 50)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new TemperatureThreshold(38, 38)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new BloodPressureThreshold(180, 90)).isInstanceOf(IllegalArgumentException.class);
    }
}

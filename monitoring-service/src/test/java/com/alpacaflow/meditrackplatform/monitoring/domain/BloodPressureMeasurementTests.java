package com.alpacaflow.meditrackplatform.monitoring.domain;

import com.alpacaflow.meditrackplatform.monitoring.domain.model.entities.BloodPressureMeasurement;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Systolic (90-180 mmHg) and diastolic (60-110 mmHg) pressures are checked against their own ranges. */
class BloodPressureMeasurementTests {

    @Test
    void normalReadingDoesNotRaiseAlerts() {
        var measurement = new BloodPressureMeasurement(80, 120);

        assertThat(measurement.diastolicSurpassesThreshold()).isFalse();
        assertThat(measurement.systolicSurpassesThreshold()).isFalse();
    }

    @Test
    void lowDiastolicRaisesAlert() {
        assertThat(new BloodPressureMeasurement(55, 120).diastolicSurpassesThreshold()).isTrue();
    }

    @Test
    void highDiastolicRaisesAlert() {
        assertThat(new BloodPressureMeasurement(115, 150).diastolicSurpassesThreshold()).isTrue();
    }

    @Test
    void highSystolicRaisesAlertEvenWithNormalDiastolic() {
        var measurement = new BloodPressureMeasurement(85, 190);

        assertThat(measurement.systolicSurpassesThreshold()).isTrue();
        assertThat(measurement.diastolicSurpassesThreshold()).isFalse();
    }
}

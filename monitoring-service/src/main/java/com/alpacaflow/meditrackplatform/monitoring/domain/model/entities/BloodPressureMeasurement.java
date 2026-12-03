package com.alpacaflow.meditrackplatform.monitoring.domain.model.entities;

import com.alpacaflow.meditrackplatform.monitoring.domain.model.valueobjects.BloodPressureThreshold;
import com.alpacaflow.meditrackplatform.monitoring.domain.model.valueobjects.EMeasurementType;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

/**
 * Entity representing a blood pressure measurement
 */
@Getter
@Setter
@Entity
@DiscriminatorValue("BLOOD_PRESSURE")
public class BloodPressureMeasurement extends Measurement {
    /**
     * Safe range of the diastolic pressure (mmHg). The embedded threshold (90-180) applies to the
     * systolic pressure; using it for the diastolic made a normal 120/80 reading raise an alert.
     */
    static final BloodPressureThreshold DIASTOLIC_THRESHOLD = new BloodPressureThreshold(60, 110);

    private int diastolic;
    private int systolic;

    @Embedded
    private BloodPressureThreshold threshold;

    public BloodPressureMeasurement() {
        super(EMeasurementType.BLOOD_PRESSURE);
        this.threshold = new BloodPressureThreshold();
    }

    public BloodPressureMeasurement(int diastolic, int systolic) {
        super(EMeasurementType.BLOOD_PRESSURE);
        this.diastolic = diastolic;
        this.systolic = systolic;
        this.threshold = new BloodPressureThreshold();
    }

    /**
     * Check if diastolic value surpasses its own threshold (60-110 mmHg)
     * @return true if diastolic value is outside safe range
     */
    public boolean diastolicSurpassesThreshold() {
        return DIASTOLIC_THRESHOLD.isViolatedBy(diastolic);
    }

    /**
     * Check if systolic value surpasses the threshold (90-180 mmHg)
     * @return true if systolic value is outside safe range
     */
    public boolean systolicSurpassesThreshold() {
        return threshold.isViolatedBy(systolic);
    }

    public int getDiastolic() {
        return diastolic;
    }

    public int getSystolic() {
        return systolic;
    }
}


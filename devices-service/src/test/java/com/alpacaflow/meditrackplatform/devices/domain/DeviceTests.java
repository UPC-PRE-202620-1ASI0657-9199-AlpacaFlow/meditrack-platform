package com.alpacaflow.meditrackplatform.devices.domain;

import com.alpacaflow.meditrackplatform.devices.domain.model.aggregates.Device;
import com.alpacaflow.meditrackplatform.devices.domain.model.commands.CreateDeviceCommand;
import com.alpacaflow.meditrackplatform.devices.domain.model.valueobjects.EDeviceStatus;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests of the Device aggregate and its creation command: domain rules only.
 */
class DeviceTests {

    @Test
    void newDeviceIsActiveAndAssignedToASeniorCitizen() {
        var device = new Device(new CreateDeviceCommand("MediTrack Patch v1", 7L));

        assertThat(device.getModel()).isEqualTo("MediTrack Patch v1");
        assertThat(device.getStatus()).isEqualTo(EDeviceStatus.ACTIVE);
        assertThat(device.getHolder().holderId()).isEqualTo(7L);
        assertThat(device.getHolder().holderType()).isEqualTo("SeniorCitizen");
    }

    @Test
    void defaultDeviceHasNoHolder() {
        var device = new Device();

        assertThat(device.getStatus()).isEqualTo(EDeviceStatus.ACTIVE);
        assertThat(device.getHolder().holderId()).isZero();
    }

    @Test
    void commandRejectsBlankModel() {
        assertThatThrownBy(() -> new CreateDeviceCommand(" ", 7L)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new CreateDeviceCommand(null, 7L)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void commandRejectsMissingHolder() {
        assertThatThrownBy(() -> new CreateDeviceCommand("MediTrack Patch v1", null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}

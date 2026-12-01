package com.alpacaflow.meditrackplatform.monitoring.domain.model.queries;

/**
 * Query to get all the alerts raised for one smart patch.
 * @param deviceId the device id
 */
public record GetAllAlertsByDeviceIdQuery(Long deviceId) {
    public GetAllAlertsByDeviceIdQuery {
        if (deviceId == null || deviceId <= 0) {
            throw new IllegalArgumentException("Device ID cannot be null or less than 1");
        }
    }
}

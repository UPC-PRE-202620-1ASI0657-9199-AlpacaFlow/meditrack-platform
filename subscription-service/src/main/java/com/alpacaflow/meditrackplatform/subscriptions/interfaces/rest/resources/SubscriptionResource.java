package com.alpacaflow.meditrackplatform.subscriptions.interfaces.rest.resources;

import java.util.List;

public record SubscriptionResource(
        Long id,
        Long userId,
        String planType,
        String planName,
        List<String> features,
        String status,
        String startDate,
        String endDate
) {
}

package com.alpacaflow.meditrackplatform.subscriptions.interfaces.rest.resources;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** Body to subscribe a user to a plan (FREE, PREMIUM or ENTERPRISE). */
public record CreateSubscriptionResource(
        @NotNull(message = "userId is required") @Positive Long userId,
        @NotBlank(message = "planType is required") String planType
) {
}

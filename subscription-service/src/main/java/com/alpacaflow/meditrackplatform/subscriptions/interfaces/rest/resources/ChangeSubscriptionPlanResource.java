package com.alpacaflow.meditrackplatform.subscriptions.interfaces.rest.resources;

import jakarta.validation.constraints.NotBlank;

/** Body to move a subscription to another plan. */
public record ChangeSubscriptionPlanResource(@NotBlank(message = "planType is required") String planType) {
}

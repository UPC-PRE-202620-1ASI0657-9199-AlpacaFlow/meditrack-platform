package com.alpacaflow.meditrackplatform.subscriptions.domain.model.commands;

import com.alpacaflow.meditrackplatform.subscriptions.domain.model.valueobjects.EPlanType;

/** Command to move an active subscription to another plan (upgrade or downgrade). */
public record ChangeSubscriptionPlanCommand(Long subscriptionId, EPlanType planType) {
    public ChangeSubscriptionPlanCommand {
        if (planType == null) throw new IllegalArgumentException("Plan type is required");
    }
}

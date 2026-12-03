package com.alpacaflow.meditrackplatform.subscriptions.domain.model.commands;

import com.alpacaflow.meditrackplatform.subscriptions.domain.model.valueobjects.EPlanType;

/**
 * Command to subscribe a user to a plan.
 * @param userId Id of the user in the IAM Service
 * @param planType Plan chosen by the user
 */
public record CreateSubscriptionCommand(Long userId, EPlanType planType) {
    public CreateSubscriptionCommand {
        if (userId == null || userId <= 0) throw new IllegalArgumentException("User ID must be a positive number");
        if (planType == null) throw new IllegalArgumentException("Plan type is required");
    }
}

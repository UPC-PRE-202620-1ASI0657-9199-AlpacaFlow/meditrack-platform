package com.alpacaflow.meditrackplatform.subscriptions.domain.model.commands;

/** Command to cancel an active subscription. */
public record CancelSubscriptionCommand(Long subscriptionId) {
}

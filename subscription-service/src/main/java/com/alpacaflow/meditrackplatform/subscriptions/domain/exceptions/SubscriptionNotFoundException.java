package com.alpacaflow.meditrackplatform.subscriptions.domain.exceptions;

public class SubscriptionNotFoundException extends RuntimeException {
    public SubscriptionNotFoundException(Long subscriptionId) {
        super("Subscription with id %d not found".formatted(subscriptionId));
    }
}

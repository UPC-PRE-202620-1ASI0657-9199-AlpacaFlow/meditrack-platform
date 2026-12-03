package com.alpacaflow.meditrackplatform.subscriptions.domain.model.valueobjects;

/**
 * Lifecycle of a subscription: it is created ACTIVE and becomes CANCELLED when the user cancels it.
 */
public enum ESubscriptionStatus {
    ACTIVE,
    CANCELLED
}

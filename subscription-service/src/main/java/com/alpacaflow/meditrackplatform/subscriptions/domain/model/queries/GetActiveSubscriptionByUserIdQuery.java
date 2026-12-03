package com.alpacaflow.meditrackplatform.subscriptions.domain.model.queries;

/** Query to get the active subscription of a user. */
public record GetActiveSubscriptionByUserIdQuery(Long userId) {
}

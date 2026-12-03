package com.alpacaflow.meditrackplatform.subscriptions.domain.model.queries;

/** Query to get the functionalities enabled for a user by its plan (US40). */
public record GetEnabledFeaturesByUserIdQuery(Long userId) {
}

package com.alpacaflow.meditrackplatform.subscriptions.domain.services;

import com.alpacaflow.meditrackplatform.subscriptions.domain.model.aggregates.Subscription;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.queries.GetActiveSubscriptionByUserIdQuery;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.queries.GetAllSubscriptionsQuery;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.queries.GetEnabledFeaturesByUserIdQuery;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.queries.GetSubscriptionByIdQuery;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.valueobjects.EPlanFeature;

import java.util.List;
import java.util.Optional;

public interface SubscriptionQueryService {
    List<Subscription> handle(GetAllSubscriptionsQuery query);

    Optional<Subscription> handle(GetSubscriptionByIdQuery query);

    Optional<Subscription> handle(GetActiveSubscriptionByUserIdQuery query);

    /** Features of the user's active plan, or of the Free plan if the user has no active subscription. */
    List<EPlanFeature> handle(GetEnabledFeaturesByUserIdQuery query);
}

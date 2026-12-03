package com.alpacaflow.meditrackplatform.subscriptions.application.internal.queryservices;

import com.alpacaflow.meditrackplatform.subscriptions.domain.model.aggregates.Plan;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.aggregates.Subscription;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.queries.GetActiveSubscriptionByUserIdQuery;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.queries.GetAllSubscriptionsQuery;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.queries.GetEnabledFeaturesByUserIdQuery;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.queries.GetSubscriptionByIdQuery;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.valueobjects.EPlanFeature;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.valueobjects.EPlanType;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.valueobjects.ESubscriptionStatus;
import com.alpacaflow.meditrackplatform.subscriptions.domain.services.SubscriptionQueryService;
import com.alpacaflow.meditrackplatform.subscriptions.infrastructure.persistence.jpa.repositories.PlanRepository;
import com.alpacaflow.meditrackplatform.subscriptions.infrastructure.persistence.jpa.repositories.SubscriptionRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SubscriptionQueryServiceImpl implements SubscriptionQueryService {

    private final SubscriptionRepository subscriptionRepository;
    private final PlanRepository planRepository;

    public SubscriptionQueryServiceImpl(SubscriptionRepository subscriptionRepository, PlanRepository planRepository) {
        this.subscriptionRepository = subscriptionRepository;
        this.planRepository = planRepository;
    }

    @Override
    public List<Subscription> handle(GetAllSubscriptionsQuery query) {
        return subscriptionRepository.findAll();
    }

    @Override
    public Optional<Subscription> handle(GetSubscriptionByIdQuery query) {
        return subscriptionRepository.findById(query.subscriptionId());
    }

    @Override
    public Optional<Subscription> handle(GetActiveSubscriptionByUserIdQuery query) {
        return subscriptionRepository.findByUserIdAndStatus(query.userId(), ESubscriptionStatus.ACTIVE);
    }

    @Override
    public List<EPlanFeature> handle(GetEnabledFeaturesByUserIdQuery query) {
        return subscriptionRepository.findByUserIdAndStatus(query.userId(), ESubscriptionStatus.ACTIVE)
                .map(Subscription::getPlan)
                .or(() -> planRepository.findByType(EPlanType.FREE))
                .map(Plan::getFeatures)
                .map(List::copyOf)
                .orElse(List.of());
    }
}

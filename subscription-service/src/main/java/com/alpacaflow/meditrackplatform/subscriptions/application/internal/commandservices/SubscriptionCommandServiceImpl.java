package com.alpacaflow.meditrackplatform.subscriptions.application.internal.commandservices;

import com.alpacaflow.meditrackplatform.subscriptions.domain.exceptions.ActiveSubscriptionAlreadyExistsException;
import com.alpacaflow.meditrackplatform.subscriptions.domain.exceptions.PlanNotFoundException;
import com.alpacaflow.meditrackplatform.subscriptions.domain.exceptions.SubscriptionNotFoundException;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.aggregates.Plan;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.aggregates.Subscription;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.commands.CancelSubscriptionCommand;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.commands.ChangeSubscriptionPlanCommand;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.commands.CreateSubscriptionCommand;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.valueobjects.EPlanType;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.valueobjects.ESubscriptionStatus;
import com.alpacaflow.meditrackplatform.subscriptions.domain.services.SubscriptionCommandService;
import com.alpacaflow.meditrackplatform.subscriptions.infrastructure.persistence.jpa.repositories.PlanRepository;
import com.alpacaflow.meditrackplatform.subscriptions.infrastructure.persistence.jpa.repositories.SubscriptionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SubscriptionCommandServiceImpl implements SubscriptionCommandService {

    private final SubscriptionRepository subscriptionRepository;
    private final PlanRepository planRepository;

    public SubscriptionCommandServiceImpl(SubscriptionRepository subscriptionRepository, PlanRepository planRepository) {
        this.subscriptionRepository = subscriptionRepository;
        this.planRepository = planRepository;
    }

    @Override
    @Transactional
    public Subscription handle(CreateSubscriptionCommand command) {
        if (subscriptionRepository.existsByUserIdAndStatus(command.userId(), ESubscriptionStatus.ACTIVE))
            throw new ActiveSubscriptionAlreadyExistsException(command.userId());
        return subscriptionRepository.save(new Subscription(command.userId(), findPlan(command.planType())));
    }

    @Override
    @Transactional
    public Subscription handle(ChangeSubscriptionPlanCommand command) {
        var subscription = findSubscription(command.subscriptionId());
        subscription.changePlan(findPlan(command.planType()));
        return subscriptionRepository.save(subscription);
    }

    @Override
    @Transactional
    public Subscription handle(CancelSubscriptionCommand command) {
        var subscription = findSubscription(command.subscriptionId());
        subscription.cancel();
        return subscriptionRepository.save(subscription);
    }

    private Plan findPlan(EPlanType type) {
        return planRepository.findByType(type).orElseThrow(() -> new PlanNotFoundException(type));
    }

    private Subscription findSubscription(Long subscriptionId) {
        return subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new SubscriptionNotFoundException(subscriptionId));
    }
}

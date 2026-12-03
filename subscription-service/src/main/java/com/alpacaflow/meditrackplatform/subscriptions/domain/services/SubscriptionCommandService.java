package com.alpacaflow.meditrackplatform.subscriptions.domain.services;

import com.alpacaflow.meditrackplatform.subscriptions.domain.model.aggregates.Subscription;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.commands.CancelSubscriptionCommand;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.commands.ChangeSubscriptionPlanCommand;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.commands.CreateSubscriptionCommand;

public interface SubscriptionCommandService {
    Subscription handle(CreateSubscriptionCommand command);

    Subscription handle(ChangeSubscriptionPlanCommand command);

    Subscription handle(CancelSubscriptionCommand command);
}

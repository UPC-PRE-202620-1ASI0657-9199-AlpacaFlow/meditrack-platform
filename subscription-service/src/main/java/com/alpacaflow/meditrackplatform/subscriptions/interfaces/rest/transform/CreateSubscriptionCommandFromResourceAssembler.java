package com.alpacaflow.meditrackplatform.subscriptions.interfaces.rest.transform;

import com.alpacaflow.meditrackplatform.subscriptions.domain.model.commands.CreateSubscriptionCommand;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.valueobjects.EPlanType;
import com.alpacaflow.meditrackplatform.subscriptions.interfaces.rest.resources.CreateSubscriptionResource;

public class CreateSubscriptionCommandFromResourceAssembler {
    public static CreateSubscriptionCommand toCommandFromResource(CreateSubscriptionResource resource) {
        return new CreateSubscriptionCommand(resource.userId(), EPlanType.from(resource.planType()));
    }
}

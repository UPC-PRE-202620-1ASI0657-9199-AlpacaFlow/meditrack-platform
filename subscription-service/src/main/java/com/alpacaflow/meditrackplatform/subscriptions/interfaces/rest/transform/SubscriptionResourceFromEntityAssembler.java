package com.alpacaflow.meditrackplatform.subscriptions.interfaces.rest.transform;

import com.alpacaflow.meditrackplatform.subscriptions.domain.model.aggregates.Subscription;
import com.alpacaflow.meditrackplatform.subscriptions.interfaces.rest.resources.SubscriptionResource;

public class SubscriptionResourceFromEntityAssembler {
    public static SubscriptionResource toResourceFromEntity(Subscription entity) {
        return new SubscriptionResource(
                entity.getId(),
                entity.getUserId(),
                entity.getPlan().getType().toString(),
                entity.getPlan().getName(),
                entity.getPlan().getFeatures().stream().map(Enum::toString).toList(),
                entity.getStatus().toString(),
                entity.getStartDate().toString(),
                entity.getEndDate() == null ? null : entity.getEndDate().toString());
    }
}

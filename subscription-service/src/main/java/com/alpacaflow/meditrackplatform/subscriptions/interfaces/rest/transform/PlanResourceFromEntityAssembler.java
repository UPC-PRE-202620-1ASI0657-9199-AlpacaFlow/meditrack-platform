package com.alpacaflow.meditrackplatform.subscriptions.interfaces.rest.transform;

import com.alpacaflow.meditrackplatform.subscriptions.domain.model.aggregates.Plan;
import com.alpacaflow.meditrackplatform.subscriptions.interfaces.rest.resources.PlanResource;

public class PlanResourceFromEntityAssembler {
    public static PlanResource toResourceFromEntity(Plan entity) {
        return new PlanResource(
                entity.getId(),
                entity.getType().toString(),
                entity.getName(),
                entity.getDescription(),
                entity.getFeatures().stream().map(Enum::toString).toList());
    }
}

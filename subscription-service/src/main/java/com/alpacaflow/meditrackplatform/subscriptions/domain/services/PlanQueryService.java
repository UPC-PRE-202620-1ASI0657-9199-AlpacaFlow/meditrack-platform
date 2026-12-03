package com.alpacaflow.meditrackplatform.subscriptions.domain.services;

import com.alpacaflow.meditrackplatform.subscriptions.domain.model.aggregates.Plan;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.queries.GetAllPlansQuery;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.queries.GetPlanByTypeQuery;

import java.util.List;
import java.util.Optional;

public interface PlanQueryService {
    List<Plan> handle(GetAllPlansQuery query);

    Optional<Plan> handle(GetPlanByTypeQuery query);
}

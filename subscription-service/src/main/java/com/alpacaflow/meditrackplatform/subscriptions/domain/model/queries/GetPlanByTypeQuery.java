package com.alpacaflow.meditrackplatform.subscriptions.domain.model.queries;

import com.alpacaflow.meditrackplatform.subscriptions.domain.model.valueobjects.EPlanType;

/** Query to get one plan of the catalog. */
public record GetPlanByTypeQuery(EPlanType planType) {
}

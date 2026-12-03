package com.alpacaflow.meditrackplatform.subscriptions.application.internal.queryservices;

import com.alpacaflow.meditrackplatform.subscriptions.domain.model.aggregates.Plan;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.queries.GetAllPlansQuery;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.queries.GetPlanByTypeQuery;
import com.alpacaflow.meditrackplatform.subscriptions.domain.services.PlanQueryService;
import com.alpacaflow.meditrackplatform.subscriptions.infrastructure.persistence.jpa.repositories.PlanRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class PlanQueryServiceImpl implements PlanQueryService {

    private final PlanRepository planRepository;

    public PlanQueryServiceImpl(PlanRepository planRepository) {
        this.planRepository = planRepository;
    }

    @Override
    public List<Plan> handle(GetAllPlansQuery query) {
        return planRepository.findAll().stream().sorted(Comparator.comparing(Plan::getType)).toList();
    }

    @Override
    public Optional<Plan> handle(GetPlanByTypeQuery query) {
        return planRepository.findByType(query.planType());
    }
}

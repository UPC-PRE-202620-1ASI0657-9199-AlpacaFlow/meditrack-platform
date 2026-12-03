package com.alpacaflow.meditrackplatform.subscriptions.application.internal.commandservices;

import com.alpacaflow.meditrackplatform.subscriptions.domain.model.aggregates.Plan;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.commands.SeedPlansCommand;
import com.alpacaflow.meditrackplatform.subscriptions.domain.services.PlanCommandService;
import com.alpacaflow.meditrackplatform.subscriptions.infrastructure.persistence.jpa.repositories.PlanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PlanCommandServiceImpl implements PlanCommandService {

    private final PlanRepository planRepository;

    public PlanCommandServiceImpl(PlanRepository planRepository) {
        this.planRepository = planRepository;
    }

    /** Creates only the plans that are missing, so restarting the service does not duplicate them. */
    @Override
    @Transactional
    public void handle(SeedPlansCommand command) {
        Plan.catalog().stream()
                .filter(plan -> !planRepository.existsByType(plan.getType()))
                .forEach(planRepository::save);
    }
}

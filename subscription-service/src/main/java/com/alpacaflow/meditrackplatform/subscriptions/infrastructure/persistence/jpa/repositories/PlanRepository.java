package com.alpacaflow.meditrackplatform.subscriptions.infrastructure.persistence.jpa.repositories;

import com.alpacaflow.meditrackplatform.subscriptions.domain.model.aggregates.Plan;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.valueobjects.EPlanType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PlanRepository extends JpaRepository<Plan, Long> {
    Optional<Plan> findByType(EPlanType type);

    boolean existsByType(EPlanType type);
}

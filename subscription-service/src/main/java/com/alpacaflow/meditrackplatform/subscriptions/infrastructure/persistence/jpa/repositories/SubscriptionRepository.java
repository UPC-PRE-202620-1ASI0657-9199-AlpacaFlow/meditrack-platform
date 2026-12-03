package com.alpacaflow.meditrackplatform.subscriptions.infrastructure.persistence.jpa.repositories;

import com.alpacaflow.meditrackplatform.subscriptions.domain.model.aggregates.Subscription;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.valueobjects.ESubscriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
    Optional<Subscription> findByUserIdAndStatus(Long userId, ESubscriptionStatus status);

    boolean existsByUserIdAndStatus(Long userId, ESubscriptionStatus status);
}

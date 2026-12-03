package com.alpacaflow.meditrackplatform.subscriptions.domain.model.aggregates;

import com.alpacaflow.meditrackplatform.shared.domain.model.aggregates.AuditableAbstractAggregateRoot;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.valueobjects.ESubscriptionStatus;
import jakarta.persistence.*;
import lombok.Getter;

import java.time.LocalDate;

/**
 * Subscription aggregate root.
 * <p>Links a user of the IAM Service to a plan. The user belongs to another bounded context,
 * so only its id is kept (no foreign key). A paid plan is valid for one month from its start;
 * the Free plan has no end date. A user can have at most one ACTIVE subscription.</p>
 */
@Getter
@Entity
public class Subscription extends AuditableAbstractAggregateRoot<Subscription> {

    @Column(nullable = false)
    private Long userId;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "plan_id")
    private Plan plan;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ESubscriptionStatus status;

    @Column(nullable = false)
    private LocalDate startDate;

    private LocalDate endDate;

    protected Subscription() {
    }

    public Subscription(Long userId, Plan plan) {
        if (userId == null || userId <= 0) throw new IllegalArgumentException("User ID must be a positive number");
        if (plan == null) throw new IllegalArgumentException("Plan is required");
        this.userId = userId;
        this.status = ESubscriptionStatus.ACTIVE;
        startPeriod(plan);
    }

    /** Moves the subscription to another plan; the validity period starts again today. */
    public void changePlan(Plan newPlan) {
        if (newPlan == null) throw new IllegalArgumentException("Plan is required");
        if (!isActive()) throw new IllegalStateException("A cancelled subscription cannot change its plan");
        if (newPlan.getType() == plan.getType())
            throw new IllegalStateException("The subscription is already on the %s plan".formatted(plan.getType()));
        startPeriod(newPlan);
    }

    /** Cancels the subscription; from now on the user gets the features of the Free plan. */
    public void cancel() {
        if (!isActive()) throw new IllegalStateException("The subscription is already cancelled");
        this.status = ESubscriptionStatus.CANCELLED;
        this.endDate = LocalDate.now();
    }

    public boolean isActive() {
        return status == ESubscriptionStatus.ACTIVE;
    }

    private void startPeriod(Plan newPlan) {
        this.plan = newPlan;
        this.startDate = LocalDate.now();
        this.endDate = switch (newPlan.getType()) {
            case FREE -> null;
            case PREMIUM, ENTERPRISE -> startDate.plusMonths(1);
        };
    }
}

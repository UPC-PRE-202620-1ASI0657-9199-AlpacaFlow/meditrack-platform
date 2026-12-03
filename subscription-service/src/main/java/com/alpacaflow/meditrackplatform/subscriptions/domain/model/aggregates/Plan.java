package com.alpacaflow.meditrackplatform.subscriptions.domain.model.aggregates;

import com.alpacaflow.meditrackplatform.shared.domain.model.aggregates.AuditableAbstractAggregateRoot;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.valueobjects.EPlanFeature;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.valueobjects.EPlanType;
import jakarta.persistence.*;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

/**
 * Plan aggregate root.
 * <p>A plan of the MediTrack catalog (Free, Premium or Enterprise) and the functionalities it enables
 * in the web application. The catalog is created when the service starts.</p>
 */
@Getter
@Entity
public class Plan extends AuditableAbstractAggregateRoot<Plan> {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true)
    private EPlanType type;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String description;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "plan_feature", joinColumns = @JoinColumn(name = "plan_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "feature", nullable = false)
    private List<EPlanFeature> features = new ArrayList<>();

    protected Plan() {
    }

    public Plan(EPlanType type, String name, String description, List<EPlanFeature> features) {
        if (type == null) throw new IllegalArgumentException("Plan type is required");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Plan name is required");
        if (features == null || features.isEmpty()) throw new IllegalArgumentException("A plan must enable at least one feature");
        this.type = type;
        this.name = name;
        this.description = description;
        this.features = new ArrayList<>(features);
    }

    public boolean includes(EPlanFeature feature) {
        return features.contains(feature);
    }

    /** The catalog defined from US08, US09 and US10. */
    public static List<Plan> catalog() {
        var basic = List.of(EPlanFeature.BASIC_VITAL_SIGNS, EPlanFeature.REAL_TIME_ALERTS);
        var premium = new ArrayList<>(basic);
        premium.addAll(List.of(EPlanFeature.PREMIUM_VITAL_SIGNS, EPlanFeature.CUSTOM_REPORTS, EPlanFeature.PRIORITY_SUPPORT));
        var enterprise = new ArrayList<>(premium);
        enterprise.add(EPlanFeature.ORGANIZATION_MANAGEMENT);
        return List.of(
                new Plan(EPlanType.FREE, "Free",
                        "Basic vital signs monitoring, real-time alerts and web access.", basic),
                new Plan(EPlanType.PREMIUM, "Premium",
                        "Adds body temperature, personalized reports and priority support.", premium),
                new Plan(EPlanType.ENTERPRISE, "Enterprise",
                        "For clinics and care homes. Quotation through direct contact.", enterprise));
    }
}

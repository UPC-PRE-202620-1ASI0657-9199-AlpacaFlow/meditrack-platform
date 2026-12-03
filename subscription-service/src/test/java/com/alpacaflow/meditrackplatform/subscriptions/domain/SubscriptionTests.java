package com.alpacaflow.meditrackplatform.subscriptions.domain;

import com.alpacaflow.meditrackplatform.subscriptions.domain.model.aggregates.Plan;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.aggregates.Subscription;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.valueobjects.EPlanFeature;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.valueobjects.EPlanType;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.valueobjects.ESubscriptionStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Domain rules of the Plan and Subscription aggregates (no database or Spring context needed). */
class SubscriptionTests {

    private static Plan plan(EPlanType type) {
        return Plan.catalog().stream().filter(p -> p.getType() == type).findFirst().orElseThrow();
    }

    @Test
    void catalogHasThreePlansAndEachOneIncludesThePreviousFeatures() {
        assertThat(Plan.catalog()).extracting(Plan::getType)
                .containsExactly(EPlanType.FREE, EPlanType.PREMIUM, EPlanType.ENTERPRISE);
        assertThat(plan(EPlanType.PREMIUM).getFeatures()).containsAll(plan(EPlanType.FREE).getFeatures());
        assertThat(plan(EPlanType.ENTERPRISE).getFeatures()).containsAll(plan(EPlanType.PREMIUM).getFeatures());
    }

    @Test
    void onlyPaidPlansEnableTemperature() {
        assertThat(plan(EPlanType.FREE).includes(EPlanFeature.PREMIUM_VITAL_SIGNS)).isFalse();
        assertThat(plan(EPlanType.PREMIUM).includes(EPlanFeature.PREMIUM_VITAL_SIGNS)).isTrue();
        assertThat(plan(EPlanType.ENTERPRISE).includes(EPlanFeature.ORGANIZATION_MANAGEMENT)).isTrue();
    }

    @Test
    void newSubscriptionIsActiveAndFreeHasNoEndDate() {
        var subscription = new Subscription(1L, plan(EPlanType.FREE));

        assertThat(subscription.getStatus()).isEqualTo(ESubscriptionStatus.ACTIVE);
        assertThat(subscription.getStartDate()).isEqualTo(LocalDate.now());
        assertThat(subscription.getEndDate()).isNull();
    }

    @Test
    void paidPlanIsValidForOneMonth() {
        var subscription = new Subscription(1L, plan(EPlanType.PREMIUM));

        assertThat(subscription.getEndDate()).isEqualTo(LocalDate.now().plusMonths(1));
    }

    @Test
    void changePlanMovesTheSubscriptionAndRestartsThePeriod() {
        var subscription = new Subscription(1L, plan(EPlanType.FREE));

        subscription.changePlan(plan(EPlanType.PREMIUM));

        assertThat(subscription.getPlan().getType()).isEqualTo(EPlanType.PREMIUM);
        assertThat(subscription.getEndDate()).isEqualTo(LocalDate.now().plusMonths(1));
    }

    @Test
    void cannotChangeToTheSamePlan() {
        var subscription = new Subscription(1L, plan(EPlanType.PREMIUM));

        assertThatThrownBy(() -> subscription.changePlan(plan(EPlanType.PREMIUM)))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void cancelledSubscriptionCannotBeCancelledOrChangedAgain() {
        var subscription = new Subscription(1L, plan(EPlanType.PREMIUM));

        subscription.cancel();

        assertThat(subscription.isActive()).isFalse();
        assertThat(subscription.getEndDate()).isEqualTo(LocalDate.now());
        assertThatThrownBy(subscription::cancel).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> subscription.changePlan(plan(EPlanType.FREE))).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void rejectsInvalidData() {
        assertThatThrownBy(() -> new Subscription(0L, plan(EPlanType.FREE))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Subscription(1L, null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> EPlanType.from("GOLD")).isInstanceOf(IllegalArgumentException.class);
        assertThat(EPlanType.from(" premium ")).isEqualTo(EPlanType.PREMIUM);
    }
}

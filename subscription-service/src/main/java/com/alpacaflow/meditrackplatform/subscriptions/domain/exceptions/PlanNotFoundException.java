package com.alpacaflow.meditrackplatform.subscriptions.domain.exceptions;

public class PlanNotFoundException extends RuntimeException {
    public PlanNotFoundException(Object plan) {
        super("Plan %s not found".formatted(plan));
    }
}

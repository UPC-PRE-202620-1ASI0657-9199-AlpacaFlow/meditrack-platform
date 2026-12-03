package com.alpacaflow.meditrackplatform.subscriptions.domain.exceptions;

public class ActiveSubscriptionAlreadyExistsException extends RuntimeException {
    public ActiveSubscriptionAlreadyExistsException(Long userId) {
        super("User %d already has an active subscription; change its plan instead".formatted(userId));
    }
}

package com.alpacaflow.meditrackplatform.subscriptions.domain.services;

import com.alpacaflow.meditrackplatform.subscriptions.domain.model.commands.SeedPlansCommand;

public interface PlanCommandService {
    void handle(SeedPlansCommand command);
}

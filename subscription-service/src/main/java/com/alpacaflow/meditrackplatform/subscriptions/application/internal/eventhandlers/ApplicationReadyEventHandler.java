package com.alpacaflow.meditrackplatform.subscriptions.application.internal.eventhandlers;

import com.alpacaflow.meditrackplatform.subscriptions.domain.model.commands.SeedPlansCommand;
import com.alpacaflow.meditrackplatform.subscriptions.domain.services.PlanCommandService;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

/** Creates the catalog of plans (Free, Premium, Enterprise) when the service starts. */
@Service
public class ApplicationReadyEventHandler {

    private final PlanCommandService planCommandService;

    public ApplicationReadyEventHandler(PlanCommandService planCommandService) {
        this.planCommandService = planCommandService;
    }

    @EventListener
    public void on(ApplicationReadyEvent event) {
        planCommandService.handle(new SeedPlansCommand());
    }
}

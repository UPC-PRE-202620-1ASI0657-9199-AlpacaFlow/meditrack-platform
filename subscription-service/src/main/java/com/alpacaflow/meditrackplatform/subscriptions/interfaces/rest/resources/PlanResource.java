package com.alpacaflow.meditrackplatform.subscriptions.interfaces.rest.resources;

import java.util.List;

public record PlanResource(Long id, String type, String name, String description, List<String> features) {
}

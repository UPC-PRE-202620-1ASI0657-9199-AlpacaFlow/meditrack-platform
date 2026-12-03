package com.alpacaflow.meditrackplatform.subscriptions.interfaces.rest.resources;

import java.util.List;

/** Functionalities the web application must show to a user (US40). */
public record EnabledFeaturesResource(Long userId, String planType, List<String> features) {
}

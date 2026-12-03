package com.alpacaflow.meditrackplatform.subscriptions.domain.model.valueobjects;

/**
 * Functionalities that a plan enables in the web application (US40).
 */
public enum EPlanFeature {
    /** Blood pressure, heart rate and oxygen saturation, with statistical charts (US36). */
    BASIC_VITAL_SIGNS,
    /** Real-time alerts when a vital sign is out of range (US24, US28, US39). */
    REAL_TIME_ALERTS,
    /** Body temperature in addition to the basic vital signs (US37). */
    PREMIUM_VITAL_SIGNS,
    /** Personalized reports of the senior citizen's health (US09). */
    CUSTOM_REPORTS,
    /** Priority customer support (US09). */
    PRIORITY_SUPPORT,
    /** Management of a clinic or care home with its doctors and caregivers (US10). */
    ORGANIZATION_MANAGEMENT
}

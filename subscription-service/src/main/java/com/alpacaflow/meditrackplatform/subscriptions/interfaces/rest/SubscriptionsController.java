package com.alpacaflow.meditrackplatform.subscriptions.interfaces.rest;

import com.alpacaflow.meditrackplatform.subscriptions.domain.model.commands.CancelSubscriptionCommand;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.commands.ChangeSubscriptionPlanCommand;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.queries.GetActiveSubscriptionByUserIdQuery;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.queries.GetAllSubscriptionsQuery;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.queries.GetEnabledFeaturesByUserIdQuery;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.queries.GetSubscriptionByIdQuery;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.valueobjects.EPlanType;
import com.alpacaflow.meditrackplatform.subscriptions.domain.services.SubscriptionCommandService;
import com.alpacaflow.meditrackplatform.subscriptions.domain.services.SubscriptionQueryService;
import com.alpacaflow.meditrackplatform.subscriptions.interfaces.rest.resources.ChangeSubscriptionPlanResource;
import com.alpacaflow.meditrackplatform.subscriptions.interfaces.rest.resources.CreateSubscriptionResource;
import com.alpacaflow.meditrackplatform.subscriptions.interfaces.rest.resources.EnabledFeaturesResource;
import com.alpacaflow.meditrackplatform.subscriptions.interfaces.rest.resources.SubscriptionResource;
import com.alpacaflow.meditrackplatform.subscriptions.interfaces.rest.transform.CreateSubscriptionCommandFromResourceAssembler;
import com.alpacaflow.meditrackplatform.subscriptions.interfaces.rest.transform.SubscriptionResourceFromEntityAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

/**
 * SubscriptionsController
 * <p>Subscriptions of users to plans and the features enabled by them (US40).</p>
 */
@RestController
@RequestMapping(value = "/api/v1/subscriptions", produces = APPLICATION_JSON_VALUE)
@Tag(name = "Subscriptions", description = "Available Subscription Endpoints")
public class SubscriptionsController {

    private final SubscriptionCommandService subscriptionCommandService;
    private final SubscriptionQueryService subscriptionQueryService;

    public SubscriptionsController(SubscriptionCommandService subscriptionCommandService,
                                   SubscriptionQueryService subscriptionQueryService) {
        this.subscriptionCommandService = subscriptionCommandService;
        this.subscriptionQueryService = subscriptionQueryService;
    }

    @PostMapping
    @Operation(summary = "Subscribe a user", description = "Creates an ACTIVE subscription. A user can have only one active subscription.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Subscription created"),
            @ApiResponse(responseCode = "400", description = "Invalid data or unknown plan type"),
            @ApiResponse(responseCode = "409", description = "The user already has an active subscription")})
    public ResponseEntity<SubscriptionResource> createSubscription(@Valid @RequestBody CreateSubscriptionResource resource) {
        var subscription = subscriptionCommandService.handle(
                CreateSubscriptionCommandFromResourceAssembler.toCommandFromResource(resource));
        return new ResponseEntity<>(SubscriptionResourceFromEntityAssembler.toResourceFromEntity(subscription), HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Get subscriptions", description = "All subscriptions, or the active subscription of one user with userId.")
    @ApiResponses(value = {@ApiResponse(responseCode = "200", description = "Subscriptions found")})
    public ResponseEntity<List<SubscriptionResource>> getSubscriptions(
            @Parameter(description = "User id (IAM Service)") @RequestParam(required = false) Long userId) {
        var subscriptions = userId == null
                ? subscriptionQueryService.handle(new GetAllSubscriptionsQuery())
                : subscriptionQueryService.handle(new GetActiveSubscriptionByUserIdQuery(userId)).stream().toList();
        return ResponseEntity.ok(subscriptions.stream()
                .map(SubscriptionResourceFromEntityAssembler::toResourceFromEntity)
                .toList());
    }

    @GetMapping("/{subscriptionId}")
    @Operation(summary = "Get subscription by id", description = "Get subscription by id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Subscription found"),
            @ApiResponse(responseCode = "404", description = "Subscription not found")})
    public ResponseEntity<SubscriptionResource> getSubscriptionById(@PathVariable Long subscriptionId) {
        return subscriptionQueryService.handle(new GetSubscriptionByIdQuery(subscriptionId))
                .map(SubscriptionResourceFromEntityAssembler::toResourceFromEntity)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{subscriptionId}/plan")
    @Operation(summary = "Change plan", description = "Moves an active subscription to another plan; the validity period starts again.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Plan changed"),
            @ApiResponse(responseCode = "404", description = "Subscription not found"),
            @ApiResponse(responseCode = "409", description = "Subscription cancelled or already on that plan")})
    public ResponseEntity<SubscriptionResource> changePlan(@PathVariable Long subscriptionId,
                                                           @Valid @RequestBody ChangeSubscriptionPlanResource resource) {
        var subscription = subscriptionCommandService.handle(
                new ChangeSubscriptionPlanCommand(subscriptionId, EPlanType.from(resource.planType())));
        return ResponseEntity.ok(SubscriptionResourceFromEntityAssembler.toResourceFromEntity(subscription));
    }

    @PatchMapping("/{subscriptionId}/cancel")
    @Operation(summary = "Cancel subscription", description = "Cancels an active subscription; the user falls back to the Free features.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Subscription cancelled"),
            @ApiResponse(responseCode = "404", description = "Subscription not found"),
            @ApiResponse(responseCode = "409", description = "Subscription already cancelled")})
    public ResponseEntity<SubscriptionResource> cancel(@PathVariable Long subscriptionId) {
        var subscription = subscriptionCommandService.handle(new CancelSubscriptionCommand(subscriptionId));
        return ResponseEntity.ok(SubscriptionResourceFromEntityAssembler.toResourceFromEntity(subscription));
    }

    @GetMapping("/users/{userId}/features")
    @Operation(summary = "Get enabled features of a user",
            description = "Features of the user's active plan, or of the Free plan if the user has none. The web application uses it to adapt the dashboard (US40).")
    @ApiResponses(value = {@ApiResponse(responseCode = "200", description = "Features found")})
    public ResponseEntity<EnabledFeaturesResource> getEnabledFeatures(@PathVariable Long userId) {
        var planType = subscriptionQueryService.handle(new GetActiveSubscriptionByUserIdQuery(userId))
                .map(subscription -> subscription.getPlan().getType().toString())
                .orElse(EPlanType.FREE.toString());
        var features = subscriptionQueryService.handle(new GetEnabledFeaturesByUserIdQuery(userId)).stream()
                .map(Enum::toString).toList();
        return ResponseEntity.ok(new EnabledFeaturesResource(userId, planType, features));
    }
}

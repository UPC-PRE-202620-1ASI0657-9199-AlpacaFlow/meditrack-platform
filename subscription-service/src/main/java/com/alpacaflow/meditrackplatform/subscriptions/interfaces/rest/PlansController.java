package com.alpacaflow.meditrackplatform.subscriptions.interfaces.rest;

import com.alpacaflow.meditrackplatform.subscriptions.domain.model.queries.GetAllPlansQuery;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.queries.GetPlanByTypeQuery;
import com.alpacaflow.meditrackplatform.subscriptions.domain.model.valueobjects.EPlanType;
import com.alpacaflow.meditrackplatform.subscriptions.domain.services.PlanQueryService;
import com.alpacaflow.meditrackplatform.subscriptions.interfaces.rest.resources.PlanResource;
import com.alpacaflow.meditrackplatform.subscriptions.interfaces.rest.transform.PlanResourceFromEntityAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

/**
 * PlansController
 * <p>Public catalog of plans: visitors can see it before registering (US08, US09, US10).</p>
 */
@RestController
@RequestMapping(value = "/api/v1/plans", produces = APPLICATION_JSON_VALUE)
@Tag(name = "Plans", description = "Catalog of MediTrack plans")
public class PlansController {

    private final PlanQueryService planQueryService;

    public PlansController(PlanQueryService planQueryService) {
        this.planQueryService = planQueryService;
    }

    @GetMapping
    @Operation(summary = "Get plans", description = "Free, Premium and Enterprise plans with the features each one enables. Public endpoint.")
    @ApiResponses(value = {@ApiResponse(responseCode = "200", description = "Plans found")})
    public ResponseEntity<List<PlanResource>> getPlans() {
        return ResponseEntity.ok(planQueryService.handle(new GetAllPlansQuery()).stream()
                .map(PlanResourceFromEntityAssembler::toResourceFromEntity)
                .toList());
    }

    @GetMapping("/{planType}")
    @Operation(summary = "Get plan by type", description = "planType: FREE, PREMIUM or ENTERPRISE. Public endpoint.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Plan found"),
            @ApiResponse(responseCode = "400", description = "Unknown plan type"),
            @ApiResponse(responseCode = "404", description = "Plan not found")})
    public ResponseEntity<PlanResource> getPlanByType(@PathVariable String planType) {
        return planQueryService.handle(new GetPlanByTypeQuery(EPlanType.from(planType)))
                .map(PlanResourceFromEntityAssembler::toResourceFromEntity)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}

package com.disney.adplatform.controller;

import com.disney.adplatform.data.MockCampaignFeed;
import com.disney.adplatform.model.CampaignMetrics;
import com.disney.adplatform.model.OptimizerResponse;
import com.disney.adplatform.model.OptimizationRecommendation;
import com.disney.adplatform.model.PerformanceAlert;
import com.disney.adplatform.service.OrchestrationService;
import com.disney.adplatform.service.PerformanceAnalysisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST API — Ad Campaign Optimizer endpoints.
 * Base URL: /api/v1/ad-optimizer
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/ad-optimizer")
@RequiredArgsConstructor
public class AdOptimizerController {

    private final OrchestrationService orchestrationService;
    private final PerformanceAnalysisService analysisService;
    private final MockCampaignFeed campaignFeed;

    /**
     * POST /analyse
     * Triggers full pipeline: campaign ingestion → performance analysis → AI optimization.
     */
    @PostMapping("/analyse")
    public ResponseEntity<OptimizerResponse> triggerAnalysis() {
        log.info("Manual analysis triggered via API");
        var campaigns = campaignFeed.getCampaigns();
        var alerts = analysisService.analyse(campaigns);
        var recommendations = orchestrationService.runPipeline();
        return ResponseEntity.ok(OptimizerResponse.ok(
                campaigns.size(), alerts.size(), recommendations.size(), recommendations));
    }

    /**
     * GET /recommendations
     * Returns all optimization recommendations.
     * Optional: ?severity=CRITICAL or ?platform=ESPN
     */
    @GetMapping("/recommendations")
    public ResponseEntity<OptimizerResponse> getRecommendations(
            @RequestParam(required = false) String severity,
            @RequestParam(required = false) String platform) {

        List<OptimizationRecommendation> recs;

        if (severity != null) {
            try {
                var sev = PerformanceAlert.Severity.valueOf(severity.toUpperCase());
                recs = orchestrationService.getBySeverity(sev);
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest()
                        .body(OptimizerResponse.error("Invalid severity. Use: LOW, MEDIUM, HIGH, CRITICAL"));
            }
        } else if (platform != null) {
            recs = orchestrationService.getByPlatform(platform);
        } else {
            recs = orchestrationService.getAllRecommendations();
        }

        return ResponseEntity.ok(OptimizerResponse.ok(
                orchestrationService.getTotalCampaignsCount(), recs.size(), recs.size(), recs));
    }

    /**
     * GET /recommendations/{campaignId}
     * Returns recommendation for a specific campaign.
     */
    @GetMapping("/recommendations/{campaignId}")
    public ResponseEntity<OptimizerResponse> getRecommendation(@PathVariable String campaignId) {
        var rec = orchestrationService.getRecommendationByCampaign(campaignId);
        if (rec == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(OptimizerResponse.ok(1, 1, 1, rec));
    }

    /**
     * GET /campaigns
     * Returns current campaign performance data.
     */
    @GetMapping("/campaigns")
    public ResponseEntity<List<CampaignMetrics>> getCampaigns() {
        return ResponseEntity.ok(campaignFeed.getCampaigns());
    }

    /**
     * GET /campaigns/alerts
     * Runs performance analysis only — no AI. Returns raw alerts.
     */
    @GetMapping("/campaigns/alerts")
    public ResponseEntity<?> getAlerts() {
        var alerts = analysisService.analyse(campaignFeed.getCampaigns());
        return ResponseEntity.ok(Map.of("count", alerts.size(), "alerts", alerts));
    }

    /**
     * GET /health
     */
    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "AI Ad Campaign Optimizer",
                "description", "Disney Ad Platform — AI-powered campaign performance optimization"
        ));
    }
}

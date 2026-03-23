package com.disney.adplatform.service;

import com.disney.adplatform.agent.CampaignOptimizerAgent;
import com.disney.adplatform.data.MockCampaignFeed;
import com.disney.adplatform.model.OptimizationRecommendation;
import com.disney.adplatform.model.PerformanceAlert;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

/**
 * Orchestration Service — the pipeline coordinator.
 *
 * Connects: campaign feed → performance analysis → AI optimization
 * into a single automated workflow.
 *
 * Key design decisions:
 * - Parallel AI calls: CompletableFuture processes multiple campaigns concurrently
 *   (same parallelisation pattern that delivered 40% latency improvement at Virtusa)
 * - In-memory store: ConcurrentHashMap for POC; production uses PostgreSQL/Druid
 * - Scheduled scan: every 60 seconds simulating a live campaign performance poll
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrchestrationService {

    private final MockCampaignFeed campaignFeed;
    private final PerformanceAnalysisService analysisService;
    private final CampaignOptimizerAgent optimizerAgent;

    private final Map<String, OptimizationRecommendation> recommendationStore = new ConcurrentHashMap<>();
    private final Executor executor = Executors.newFixedThreadPool(4);

    @Scheduled(fixedDelay = 60000, initialDelay = 5000)
    public void runScheduledAnalysis() {
        log.info("=== Scheduled campaign performance analysis starting ===");
        runPipeline();
    }

    public List<OptimizationRecommendation> runPipeline() {
        var campaigns = campaignFeed.getCampaigns();
        var alerts = analysisService.analyse(campaigns);

        if (alerts.isEmpty()) {
            log.info("All campaigns performing within targets.");
            return List.of();
        }

        // Parallel AI optimization — one recommendation per alert
        List<CompletableFuture<OptimizationRecommendation>> futures = alerts.stream()
                .map(alert -> CompletableFuture.supplyAsync(
                        () -> optimizerAgent.optimize(alert), executor))
                .collect(Collectors.toList());

        List<OptimizationRecommendation> recommendations = new ArrayList<>();
        for (var future : futures) {
            try {
                var rec = future.join();
                recommendations.add(rec);
                recommendationStore.put(rec.getCampaignId(), rec);
                log.info("Recommendation generated for {} [{}]", rec.getCampaignName(), rec.getSeverity());
            } catch (Exception e) {
                log.error("Failed to generate recommendation: {}", e.getMessage());
            }
        }

        log.info("=== Pipeline complete: {} campaigns → {} alerts → {} recommendations ===",
                campaigns.size(), alerts.size(), recommendations.size());
        return recommendations;
    }

    public List<OptimizationRecommendation> getAllRecommendations() {
        return new ArrayList<>(recommendationStore.values());
    }

    public OptimizationRecommendation getRecommendationByCampaign(String campaignId) {
        return recommendationStore.get(campaignId);
    }

    public List<OptimizationRecommendation> getByPlatform(String platform) {
        return recommendationStore.values().stream()
                .filter(r -> r.getPlatform().equalsIgnoreCase(platform))
                .collect(Collectors.toList());
    }

    public List<OptimizationRecommendation> getBySeverity(PerformanceAlert.Severity severity) {
        return recommendationStore.values().stream()
                .filter(r -> r.getSeverity() == severity)
                .collect(Collectors.toList());
    }

    public int getTotalCampaignsCount() {
        return campaignFeed.getCampaigns().size();
    }
}

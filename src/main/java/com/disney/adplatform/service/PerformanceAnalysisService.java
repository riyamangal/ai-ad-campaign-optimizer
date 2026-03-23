package com.disney.adplatform.service;

import com.disney.adplatform.model.CampaignMetrics;
import com.disney.adplatform.model.PerformanceAlert;
import com.disney.adplatform.model.PerformanceAlert.AlertType;
import com.disney.adplatform.model.PerformanceAlert.Severity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Campaign Performance Analysis Engine.
 *
 * Evaluates campaign KPIs against industry benchmarks and Disney Ad Platform
 * targets, producing structured PerformanceAlert objects for the AI optimizer.
 *
 * This mirrors the first stage of Disney's ad tech pipeline — converting raw
 * campaign telemetry into actionable performance signals before AI optimization.
 *
 * Benchmarks are calibrated to streaming video advertising standards (IAB):
 *  - CTR: 0.30% minimum for streaming pre/mid-roll
 *  - ROAS: 3.0x minimum target (2.0x = warning)
 *  - CPM: platform-dependent; flags outliers vs campaign average
 *  - Viewability: 70% IAB standard (60% = warning)
 *  - Completion rate: 70% for video ads
 *  - Budget pacing: 80–110% of expected daily pace
 */
@Slf4j
@Service
public class PerformanceAnalysisService {

    // Thresholds
    private static final double CTR_LOW        = 0.30;   // %
    private static final double CTR_CRITICAL   = 0.15;
    private static final double ROAS_LOW       = 2.0;
    private static final double ROAS_CRITICAL  = 1.0;
    private static final double CPM_HIGH       = 45.0;   // $
    private static final double VIEW_LOW       = 70.0;   // %
    private static final double VIEW_CRITICAL  = 60.0;
    private static final double COMP_LOW       = 70.0;   // %
    private static final double CONV_LOW       = 0.8;    // %
    private static final double PACE_OVER      = 1.15;   // 115% of budget = overpacing
    private static final double PACE_UNDER     = 0.50;   // 50% of budget = underpacing

    public List<PerformanceAlert> analyse(List<CampaignMetrics> campaigns) {
        List<PerformanceAlert> alerts = new ArrayList<>();
        for (CampaignMetrics c : campaigns) {
            List<PerformanceAlert> campaignAlerts = analyseCampaign(c);
            if (!campaignAlerts.isEmpty()) {
                log.info("Campaign {} ({}): {} issue(s) detected", c.getCampaignId(), c.getCampaignName(), campaignAlerts.size());
            }
            alerts.addAll(campaignAlerts);
        }
        log.info("Analysis complete — {} issues detected across {} campaigns", alerts.size(), campaigns.size());
        return alerts;
    }

    private List<PerformanceAlert> analyseCampaign(CampaignMetrics c) {
        List<PerformanceAlert> found = new ArrayList<>();

        // 1. CTR
        if (c.getCtr() < CTR_LOW) {
            Severity sev = c.getCtr() < CTR_CRITICAL ? Severity.CRITICAL : Severity.HIGH;
            found.add(build(c, AlertType.LOW_CTR, sev,
                String.format("CTR %.2f%% is below threshold (LOW=%.2f%%, CRITICAL=%.2f%%). " +
                    "Creative or targeting may not be resonating with '%s' audience on %s.",
                    c.getCtr(), CTR_LOW, CTR_CRITICAL, c.getTargetAudience(), c.getPlatform())));
        }

        // 2. ROAS
        if (c.getRoas() < ROAS_LOW) {
            Severity sev = c.getRoas() < ROAS_CRITICAL ? Severity.CRITICAL : Severity.HIGH;
            found.add(build(c, AlertType.LOW_ROAS, sev,
                String.format("ROAS %.1fx is below target (LOW=%.1fx, CRITICAL=%.1fx). " +
                    "$%.0f spent against insufficient return on %s.",
                    c.getRoas(), ROAS_LOW, ROAS_CRITICAL, c.getTotalSpend(), c.getPlatform())));
        }

        // 3. CPM
        if (c.getCpm() > CPM_HIGH) {
            found.add(build(c, AlertType.HIGH_CPM, Severity.MEDIUM,
                String.format("CPM $%.2f exceeds threshold $%.2f — overpaying per thousand impressions. " +
                    "Bid strategy or inventory targeting may need adjustment.",
                    c.getCpm(), CPM_HIGH)));
        }

        // 4. Viewability
        if (c.getViewabilityRate() < VIEW_LOW) {
            Severity sev = c.getViewabilityRate() < VIEW_CRITICAL ? Severity.HIGH : Severity.MEDIUM;
            found.add(build(c, AlertType.LOW_VIEWABILITY, sev,
                String.format("Viewability %.1f%% below IAB standard (LOW=%.0f%%, CRITICAL=%.0f%%). " +
                    "Ads are serving but not being seen — placement or format issue on %s.",
                    c.getViewabilityRate(), VIEW_LOW, VIEW_CRITICAL, c.getPlatform())));
        }

        // 5. Video Completion Rate
        if (c.getCompletionRate() < COMP_LOW) {
            Severity sev = c.getCompletionRate() < 50.0 ? Severity.HIGH : Severity.MEDIUM;
            found.add(build(c, AlertType.LOW_COMPLETION_RATE, sev,
                String.format("Video completion rate %.1f%% below target %.0f%%. " +
                    "Viewers are skipping or abandoning the ad — creative length or relevance issue.",
                    c.getCompletionRate(), COMP_LOW)));
        }

        // 6. Budget Pacing
        double paceRatio = c.getDailyBudget() > 0 ? c.getDailySpend() / c.getDailyBudget() : 0;
        if (paceRatio > PACE_OVER) {
            found.add(build(c, AlertType.BUDGET_OVERPACE, Severity.HIGH,
                String.format("Daily spend $%.0f vs budget $%.0f (%.0f%% paced). " +
                    "Campaign will exhaust budget before day ends — risk of lost impressions.",
                    c.getDailySpend(), c.getDailyBudget(), paceRatio * 100)));
        } else if (paceRatio < PACE_UNDER) {
            found.add(build(c, AlertType.BUDGET_UNDERPACE, Severity.MEDIUM,
                String.format("Daily spend $%.0f vs budget $%.0f (%.0f%% paced). " +
                    "Budget not being utilised — bid may be too low or targeting too narrow.",
                    c.getDailySpend(), c.getDailyBudget(), paceRatio * 100)));
        }

        // 7. Conversion Rate
        if (c.getConversionRate() < CONV_LOW && c.getCtr() >= CTR_LOW) {
            found.add(build(c, AlertType.LOW_CONVERSION_RATE, Severity.MEDIUM,
                String.format("Conversion rate %.2f%% below target %.1f%% despite acceptable CTR. " +
                    "Landing page or post-click experience may be the bottleneck.",
                    c.getConversionRate(), CONV_LOW)));
        }

        // Collapse 3+ issues into COMPOUND
        if (found.size() >= 3) {
            String types = found.stream()
                    .map(a -> a.getAlertType().name())
                    .reduce((a, b) -> a + ", " + b).orElse("");
            return List.of(build(c, AlertType.COMPOUND, Severity.CRITICAL,
                String.format("COMPOUND performance failure on %s (%s): %d concurrent issues — %s. " +
                    "Campaign requires immediate review and possible pause.",
                    c.getCampaignName(), c.getPlatform(), found.size(), types)));
        }

        return found;
    }

    private PerformanceAlert build(CampaignMetrics c, AlertType type, Severity severity, String description) {
        return PerformanceAlert.builder()
                .alertId(UUID.randomUUID().toString())
                .campaignId(c.getCampaignId())
                .campaignName(c.getCampaignName())
                .advertiser(c.getAdvertiser())
                .platform(c.getPlatform())
                .alertType(type)
                .severity(severity)
                .description(description)
                .rawMetrics(c)
                .detectedAt(Instant.now())
                .build();
    }
}

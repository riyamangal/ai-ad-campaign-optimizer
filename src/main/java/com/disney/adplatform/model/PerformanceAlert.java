package com.disney.adplatform.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Represents a detected performance issue on a campaign.
 * Produced by the PerformanceAnalysisService and passed to the AI optimizer.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PerformanceAlert {

    public enum Severity { LOW, MEDIUM, HIGH, CRITICAL }

    public enum AlertType {
        LOW_CTR,                  // Click-through rate below threshold
        LOW_ROAS,                 // Return on ad spend below target
        HIGH_CPM,                 // Cost per thousand too high — overpaying
        LOW_VIEWABILITY,          // Ads not being seen
        LOW_COMPLETION_RATE,      // Video ads being skipped
        BUDGET_OVERPACE,          // Spending too fast — will exhaust budget early
        BUDGET_UNDERPACE,         // Spending too slowly — budget will go unused
        LOW_CONVERSION_RATE,      // Clicks not converting
        COMPOUND                  // Multiple issues on same campaign
    }

    private String alertId;
    private String campaignId;
    private String campaignName;
    private String advertiser;
    private String platform;

    private AlertType alertType;
    private Severity severity;
    private String description;

    private CampaignMetrics rawMetrics;
    private Instant detectedAt;

    public String toAiContext() {
        return String.format(
            "Campaign: %s (%s) | Advertiser: %s | Platform: %s | Format: %s\n" +
            "Alert: %s | Severity: %s\n" +
            "Issue: %s\n" +
            "Metrics — CTR: %.2f%% | ROAS: %.2fx | CPM: $%.2f | " +
            "Viewability: %.1f%% | Completion: %.1f%% | Conversion: %.2f%%\n" +
            "Budget — Daily: $%.0f spent of $%.0f allocated | " +
            "Total: $%.0f spent of $%.0f | Impressions: %,d",
            campaignName, campaignId, advertiser, platform,
            rawMetrics.getAdFormat(),
            alertType, severity,
            description,
            rawMetrics.getCtr(), rawMetrics.getRoas(), rawMetrics.getCpm(),
            rawMetrics.getViewabilityRate(), rawMetrics.getCompletionRate(),
            rawMetrics.getConversionRate(),
            rawMetrics.getDailySpend(), rawMetrics.getDailyBudget(),
            rawMetrics.getTotalSpend(), rawMetrics.getTotalBudget(),
            rawMetrics.getImpressions()
        );
    }
}

package com.disney.adplatform.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

/**
 * AI-generated optimization recommendation for an underperforming campaign.
 * Produced by the Claude AI orchestration agent.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OptimizationRecommendation {

    private String recommendationId;
    private String alertId;
    private String campaignId;
    private String campaignName;
    private String advertiser;
    private String platform;
    private PerformanceAlert.Severity severity;

    // AI-generated content
    private String rootCauseAnalysis;            // Why is the campaign underperforming?
    private String budgetReallocation;           // Specific budget change recommendation
    private List<String> immediateActions;       // What to do right now
    private List<String> optimizationStrategies; // Targeting, creative, bidding changes
    private List<String> aToTestSuggestions;     // A/B test ideas to improve performance
    private String expectedImpact;               // Projected improvement if actions taken
    private String timeToImpact;                 // When results should be visible

    private Instant generatedAt;
    private String aiModel;
}

package com.disney.adplatform.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Represents performance metrics for a single ad campaign.
 *
 * In Disney's Ad Platform, this data flows in real-time from ad servers
 * across Disney+, Hulu, ESPN, and ABC — ingested via high-throughput
 * Kafka pipelines and stored in a time-series data warehouse.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CampaignMetrics {

    private String campaignId;
    private String campaignName;
    private String advertiser;           // e.g. "Nike", "Apple", "Coca-Cola"
    private String platform;             // DISNEY_PLUS, HULU, ESPN, ABC
    private String adFormat;             // PRE_ROLL, MID_ROLL, DISPLAY, PAUSE_AD
    private String targetAudience;       // e.g. "Sports fans 18-34", "Families"

    // Performance KPIs
    private double ctr;                  // Click-through rate (%)
    private double roas;                 // Return on ad spend (revenue / spend)
    private double cpm;                  // Cost per thousand impressions ($)
    private double viewabilityRate;      // % of ads that were actually viewed
    private double completionRate;       // % of video ads watched to completion
    private double conversionRate;       // % of clicks that converted

    // Budget
    private double dailyBudget;          // Allocated daily budget ($)
    private double dailySpend;           // Actual spend today ($)
    private double totalBudget;          // Total campaign budget ($)
    private double totalSpend;           // Total spend to date ($)

    // Reach
    private long impressions;            // Total impressions delivered
    private long clicks;                 // Total clicks
    private long conversions;            // Total conversions

    private LocalDate startDate;
    private LocalDate endDate;
    private String status;               // ACTIVE, PAUSED, COMPLETED
}

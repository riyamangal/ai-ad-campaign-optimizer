package com.disney.adplatform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * AI Ad Campaign Optimizer — Disney Ad Platform POC
 *
 * Simulates the Ad Platform engineering use case from Disney Entertainment
 * and ESPN Product & Technology:
 *   - Ingests campaign performance data (CTR, ROAS, CPM, viewability, spend)
 *   - Detects underperforming campaigns using threshold + trend analysis
 *   - Orchestrates Claude AI to generate budget reallocation recommendations
 *     and campaign optimization strategies
 *   - Exposes REST APIs for triggering analysis and retrieving recommendations
 *
 * Disney's Ad Platform handles high-scale, high-throughput, revenue-critical
 * workloads across Disney+, Hulu, ESPN, and ABC — this POC mirrors that
 * domain with realistic campaign data and AI-driven optimization logic.
 */
@SpringBootApplication
@EnableScheduling
public class AdCampaignOptimizerApplication {

    public static void main(String[] args) {
        SpringApplication.run(AdCampaignOptimizerApplication.class, args);
    }
}

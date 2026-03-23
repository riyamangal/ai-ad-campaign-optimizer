package com.disney.adplatform.data;

import com.disney.adplatform.model.CampaignMetrics;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/**
 * Simulates a real-time campaign performance feed from Disney's Ad Platform.
 *
 * In production, this data streams from Disney's ad servers via:
 *  - High-throughput Kafka pipelines ingesting bid/win/impression events
 *  - Real-time aggregation layer (Flink or Spark Streaming)
 *  - Time-series data warehouse (Druid / BigQuery)
 *
 * Platforms represented: Disney+, Hulu, ESPN, ABC — Disney's four main
 * ad-supported content surfaces, each with distinct audience profiles
 * and performance benchmarks.
 *
 * Industry benchmarks used for threshold calibration:
 *  - Streaming video CTR benchmark: 0.3–0.8%
 *  - Streaming ROAS target: 3.0x minimum
 *  - Viewability benchmark: 70%+ (IAB standard)
 *  - Video completion rate benchmark: 70%+
 */
@Component
public class MockCampaignFeed {

    public List<CampaignMetrics> getCampaigns() {
        return List.of(

            // ✅ HEALTHY — Nike sports campaign on ESPN, strong performance
            CampaignMetrics.builder()
                .campaignId("CAM-ESPN-001")
                .campaignName("Nike Just Do It — NFL Season")
                .advertiser("Nike")
                .platform("ESPN")
                .adFormat("PRE_ROLL")
                .targetAudience("Sports fans 18-49")
                .ctr(0.72).roas(4.8).cpm(28.50)
                .viewabilityRate(88.0).completionRate(82.0).conversionRate(3.1)
                .dailyBudget(15000).dailySpend(14200)
                .totalBudget(300000).totalSpend(187000)
                .impressions(6_547_000).clicks(47_138).conversions(1_461)
                .startDate(LocalDate.now().minusDays(20))
                .endDate(LocalDate.now().plusDays(40))
                .status("ACTIVE")
                .build(),

            // 🔴 CRITICAL — Apple campaign on Disney+, terrible ROAS + low CTR
            CampaignMetrics.builder()
                .campaignId("CAM-DPLUS-002")
                .campaignName("Apple iPhone 16 — Holiday Push")
                .advertiser("Apple")
                .platform("DISNEY_PLUS")
                .adFormat("PRE_ROLL")
                .targetAudience("Families with children")
                .ctr(0.11).roas(0.9).cpm(42.00)
                .viewabilityRate(61.0).completionRate(48.0).conversionRate(0.4)
                .dailyBudget(20000).dailySpend(19800)
                .totalBudget(500000).totalSpend(312000)
                .impressions(7_428_000).clicks(8_171).conversions(327)
                .startDate(LocalDate.now().minusDays(15))
                .endDate(LocalDate.now().plusDays(15))
                .status("ACTIVE")
                .build(),

            // 🟠 HIGH — Coca-Cola on Hulu, budget overpacing + low viewability
            CampaignMetrics.builder()
                .campaignId("CAM-HULU-003")
                .campaignName("Coca-Cola Summer Refresh")
                .advertiser("Coca-Cola")
                .platform("HULU")
                .adFormat("MID_ROLL")
                .targetAudience("Adults 21-45")
                .ctr(0.38).roas(2.1).cpm(31.00)
                .viewabilityRate(58.0).completionRate(64.0).conversionRate(1.2)
                .dailyBudget(8000).dailySpend(11200)
                .totalBudget(160000).totalSpend(148000)
                .impressions(4_774_000).clicks(18_141).conversions(218)
                .startDate(LocalDate.now().minusDays(18))
                .endDate(LocalDate.now().plusDays(2))
                .status("ACTIVE")
                .build(),

            // 🟡 MEDIUM — Amazon on ABC, low conversion rate despite decent CTR
            CampaignMetrics.builder()
                .campaignId("CAM-ABC-004")
                .campaignName("Amazon Prime — New Arrivals")
                .advertiser("Amazon")
                .platform("ABC")
                .adFormat("MID_ROLL")
                .targetAudience("Households 25-54")
                .ctr(0.51).roas(2.8).cpm(22.00)
                .viewabilityRate(74.0).completionRate(71.0).conversionRate(0.6)
                .dailyBudget(10000).dailySpend(9100)
                .totalBudget(200000).totalSpend(91000)
                .impressions(4_136_000).clicks(21_094).conversions(127)
                .startDate(LocalDate.now().minusDays(9))
                .endDate(LocalDate.now().plusDays(21))
                .status("ACTIVE")
                .build(),

            // 🟠 HIGH — Samsung on ESPN, budget underpacing + high CPM
            CampaignMetrics.builder()
                .campaignId("CAM-ESPN-005")
                .campaignName("Samsung Galaxy — Game Day")
                .advertiser("Samsung")
                .platform("ESPN")
                .adFormat("PAUSE_AD")
                .targetAudience("Tech-savvy sports fans 18-35")
                .ctr(0.29).roas(1.8).cpm(55.00)
                .viewabilityRate(79.0).completionRate(91.0).conversionRate(0.9)
                .dailyBudget(12000).dailySpend(4100)
                .totalBudget(240000).totalSpend(38000)
                .impressions(690_000).clicks(2_001).conversions(18)
                .startDate(LocalDate.now().minusDays(10))
                .endDate(LocalDate.now().plusDays(20))
                .status("ACTIVE")
                .build(),

            // ✅ HEALTHY — McDonald's on Hulu, solid all-round performance
            CampaignMetrics.builder()
                .campaignId("CAM-HULU-006")
                .campaignName("McDonald's Breakfast — Morning Boost")
                .advertiser("McDonald's")
                .platform("HULU")
                .adFormat("PRE_ROLL")
                .targetAudience("Adults 18-40 morning viewers")
                .ctr(0.64).roas(3.9).cpm(24.00)
                .viewabilityRate(83.0).completionRate(76.0).conversionRate(2.8)
                .dailyBudget(7000).dailySpend(6800)
                .totalBudget(140000).totalSpend(89000)
                .impressions(3_708_000).clicks(23_731).conversions(664)
                .startDate(LocalDate.now().minusDays(12))
                .endDate(LocalDate.now().plusDays(18))
                .status("ACTIVE")
                .build(),

            // 🔴 CRITICAL — compound failure: low CTR + low ROAS + low completion on Disney+
            CampaignMetrics.builder()
                .campaignId("CAM-DPLUS-007")
                .campaignName("Netflix Gaming — Cross-Platform Push")
                .advertiser("Netflix Gaming")
                .platform("DISNEY_PLUS")
                .adFormat("MID_ROLL")
                .targetAudience("Gamers 16-30")
                .ctr(0.09).roas(0.6).cpm(48.00)
                .viewabilityRate(52.0).completionRate(31.0).conversionRate(0.2)
                .dailyBudget(18000).dailySpend(17900)
                .totalBudget(360000).totalSpend(271000)
                .impressions(5_645_000).clicks(5_080).conversions(102)
                .startDate(LocalDate.now().minusDays(25))
                .endDate(LocalDate.now().plusDays(5))
                .status("ACTIVE")
                .build()
        );
    }
}

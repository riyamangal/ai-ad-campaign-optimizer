package com.disney.adplatform.agent;

import com.disney.adplatform.model.OptimizationRecommendation;
import com.disney.adplatform.model.PerformanceAlert;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * AI Campaign Optimization Agent — Claude API Integration.
 *
 * For each detected performance issue, this agent constructs a rich,
 * context-aware prompt and calls Claude to generate structured optimization
 * recommendations including budget reallocation, targeting adjustments,
 * creative changes, and A/B test suggestions.
 *
 * This is the AI "brain" of Disney's ad optimization pipeline — turning
 * raw performance signals into actionable advertiser recommendations at scale.
 *
 * To use: set ANTHROPIC_API_KEY environment variable.
 * No API key = DEMO mode with realistic simulated recommendations.
 */
@Slf4j
@Component
public class CampaignOptimizerAgent {

    private static final String CLAUDE_MODEL   = "claude-sonnet-4-20250514";
    private static final String CLAUDE_API_URL = "https://api.anthropic.com";
    private static final int    MAX_TOKENS     = 1500;

    @Value("${anthropic.api.key:DEMO}")
    private String apiKey;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public OptimizationRecommendation optimize(PerformanceAlert alert) {
        log.info("Generating optimization for campaign {} [{}]", alert.getCampaignId(), alert.getSeverity());

        if ("DEMO".equals(apiKey)) {
            log.warn("ANTHROPIC_API_KEY not set — returning demo recommendation for {}", alert.getCampaignId());
            return generateDemoRecommendation(alert);
        }

        try {
            return callClaudeApi(alert);
        } catch (Exception e) {
            log.error("Claude API call failed for {}: {}", alert.getCampaignId(), e.getMessage());
            return generateDemoRecommendation(alert);
        }
    }

    private OptimizationRecommendation callClaudeApi(PerformanceAlert alert) throws Exception {
        WebClient client = WebClient.builder()
                .baseUrl(CLAUDE_API_URL)
                .defaultHeader("x-api-key", apiKey)
                .defaultHeader("anthropic-version", "2023-06-01")
                .defaultHeader("content-type", "application/json")
                .build();

        String responseBody = client.post()
                .uri("/v1/messages")
                .bodyValue(Map.of(
                        "model", CLAUDE_MODEL,
                        "max_tokens", MAX_TOKENS,
                        "messages", List.of(Map.of("role", "user", "content", buildPrompt(alert)))
                ))
                .retrieve()
                .bodyToMono(String.class)
                .block();

        JsonNode response = objectMapper.readTree(responseBody);
        String aiText = response.path("content").get(0).path("text").asText();
        return parseAiResponse(aiText, alert);
    }

    private String buildPrompt(PerformanceAlert alert) {
        return String.format("""
            You are a senior ad platform optimization AI agent for The Walt Disney Company.
            Disney's Ad Platform serves advertising across Disney+, Hulu, ESPN, and ABC —
            high-scale, revenue-critical systems handling billions of impressions.

            ## Underperforming Campaign Detected
            %s

            ## Your Task
            Generate a structured optimization recommendation. Return ONLY a JSON object
            with exactly these fields (no markdown, no preamble):
            {
              "rootCauseAnalysis": "2-3 sentence diagnosis of why the campaign is underperforming",
              "budgetReallocation": "Specific budget change recommendation with dollar amounts or percentages",
              "immediateActions": ["Action 1", "Action 2", "Action 3"],
              "optimizationStrategies": ["Strategy 1: targeting/bidding/creative change", "Strategy 2", "Strategy 3"],
              "aToTestSuggestions": ["A/B test idea 1", "A/B test idea 2"],
              "expectedImpact": "Projected improvement in KPIs if recommendations followed",
              "timeToImpact": "When results should be measurable"
            }

            Be specific to Disney's streaming ad environment. Reference the platform and
            audience in your recommendations. Use industry-standard ad tech terminology.
            """, alert.toAiContext());
    }

    private OptimizationRecommendation parseAiResponse(String aiText, PerformanceAlert alert) throws Exception {
        String clean = aiText.replaceAll("```json|```", "").trim();
        JsonNode json = objectMapper.readTree(clean);

        List<String> immediateActions = new ArrayList<>();
        List<String> optimizationStrategies = new ArrayList<>();
        List<String> aToTestSuggestions = new ArrayList<>();

        json.path("immediateActions").forEach(n -> immediateActions.add(n.asText()));
        json.path("optimizationStrategies").forEach(n -> optimizationStrategies.add(n.asText()));
        json.path("aToTestSuggestions").forEach(n -> aToTestSuggestions.add(n.asText()));

        return OptimizationRecommendation.builder()
                .recommendationId(UUID.randomUUID().toString())
                .alertId(alert.getAlertId())
                .campaignId(alert.getCampaignId())
                .campaignName(alert.getCampaignName())
                .advertiser(alert.getAdvertiser())
                .platform(alert.getPlatform())
                .severity(alert.getSeverity())
                .rootCauseAnalysis(json.path("rootCauseAnalysis").asText())
                .budgetReallocation(json.path("budgetReallocation").asText())
                .immediateActions(immediateActions)
                .optimizationStrategies(optimizationStrategies)
                .aToTestSuggestions(aToTestSuggestions)
                .expectedImpact(json.path("expectedImpact").asText())
                .timeToImpact(json.path("timeToImpact").asText())
                .generatedAt(Instant.now())
                .aiModel(CLAUDE_MODEL)
                .build();
    }

    private OptimizationRecommendation generateDemoRecommendation(PerformanceAlert alert) {
        String rca, budget, impact, timeToImpact;
        List<String> actions, strategies, tests;

        switch (alert.getAlertType()) {
            case LOW_CTR, LOW_ROAS -> {
                rca = String.format("The %s campaign on %s is generating insufficient engagement " +
                    "(CTR: %.2f%%, ROAS: %.1fx). The creative is likely not resonating with the '%s' " +
                    "audience — possibly wrong messaging angle, weak call-to-action, or audience-creative mismatch.",
                    alert.getCampaignName(), alert.getPlatform(),
                    alert.getRawMetrics().getCtr(), alert.getRawMetrics().getRoas(),
                    alert.getRawMetrics().getTargetAudience());
                budget = String.format("Reduce daily budget by 30%% ($%.0f → $%.0f) until creative is refreshed. " +
                    "Reallocate saved budget to top-performing campaigns (e.g. Nike ESPN pre-roll).",
                    alert.getRawMetrics().getDailyBudget(),
                    alert.getRawMetrics().getDailyBudget() * 0.7);
                actions = List.of(
                    "Pause the current creative and swap in an alternative ad variant within 24 hours",
                    "Narrow audience targeting — remove broad segments and focus on highest-intent cohorts",
                    "Review frequency capping — if users are seeing this ad 3+ times, fatigue may be driving low CTR"
                );
                strategies = List.of(
                    "Targeting: Switch from broad demographic targeting to interest-based behavioural segments on " + alert.getPlatform(),
                    "Creative: Test shorter ad duration (15s vs 30s) — streaming audiences have lower tolerance for long pre-rolls",
                    "Bidding: Switch from CPM to target ROAS bidding to let the algorithm optimise for conversion value",
                    "Placement: Test mid-roll vs pre-roll on " + alert.getPlatform() + " — mid-roll typically has higher completion rates"
                );
                tests = List.of(
                    "A/B test: Emotional storytelling creative vs product-feature-focused creative — 50/50 split for 7 days",
                    "A/B test: Current broad audience vs lookalike audience modelled on past converters"
                );
                impact = "CTR improvement to 0.40–0.55% expected; ROAS improvement to 2.5–3.5x within 2 weeks of creative refresh";
                timeToImpact = "CTR changes visible within 48–72 hours; ROAS improvement measurable after 7–10 days";
            }
            case BUDGET_OVERPACE -> {
                rca = String.format("Daily spend of $%.0f against a $%.0f budget (%.0f%% paced) indicates " +
                    "the campaign is burning through budget too quickly. This will exhaust the daily cap " +
                    "before peak viewing hours, causing impression gaps when CPMs and audience quality are highest.",
                    alert.getRawMetrics().getDailySpend(), alert.getRawMetrics().getDailyBudget(),
                    (alert.getRawMetrics().getDailySpend() / alert.getRawMetrics().getDailyBudget()) * 100);
                budget = "Enable dayparting — concentrate 60% of remaining daily budget on 6–10 PM prime time " +
                    "viewing window on " + alert.getPlatform() + ". Implement hourly spend caps at $" +
                    String.format("%.0f", alert.getRawMetrics().getDailyBudget() / 18) + "/hour.";
                actions = List.of(
                    "Immediately apply a spend cap of $" + String.format("%.0f", alert.getRawMetrics().getDailyBudget() * 0.08) + "/hour to prevent further overpace",
                    "Enable dayparting to concentrate spend in 6–10 PM prime window",
                    "Review bid floors — reduce max CPM bid by 15–20% to slow spend velocity"
                );
                strategies = List.of(
                    "Pacing: Switch from 'accelerated' to 'standard' delivery pacing in ad server settings",
                    "Dayparting: Allocate 60% of budget to 6–10 PM, 25% to 12–6 PM, 15% to other hours",
                    "Bidding: Apply frequency caps (max 3 impressions per user per day) to reduce volume"
                );
                tests = List.of(
                    "A/B test dayparting strategies: flat hourly distribution vs prime-time weighted allocation",
                    "Test reduced bid (-15%) vs frequency cap approach for pacing control"
                );
                impact = "Normalised pacing should recover within 1–2 hours; prime time impression share expected to increase 20–30%";
                timeToImpact = "Pacing correction visible within 1–2 hours of changes";
            }
            case BUDGET_UNDERPACE -> {
                rca = String.format("Daily spend of $%.0f against a $%.0f budget (%.0f%% paced) suggests the " +
                    "campaign is not winning enough auctions. High CPM ($%.2f) combined with narrow targeting " +
                    "is likely resulting in low bid win rates in Disney's programmatic auction.",
                    alert.getRawMetrics().getDailySpend(), alert.getRawMetrics().getDailyBudget(),
                    (alert.getRawMetrics().getDailySpend() / alert.getRawMetrics().getDailyBudget()) * 100,
                    alert.getRawMetrics().getCpm());
                budget = "Increase max CPM bid by 20% to improve auction win rate. " +
                    "Expand audience reach by 25% — add lookalike segments to current targeting. " +
                    "Unused budget risk: $" + String.format("%.0f", alert.getRawMetrics().getDailyBudget() - alert.getRawMetrics().getDailySpend()) + "/day going unspent.";
                actions = List.of(
                    "Increase max CPM bid by 20% to improve win rate in programmatic auctions",
                    "Expand audience targeting — add lookalike segments and broader interest categories",
                    "Check for restrictive brand safety settings that may be blocking eligible inventory"
                );
                strategies = List.of(
                    "Reach expansion: Add second-tier audience segments (interested in " + alert.getRawMetrics().getTargetAudience() + ")",
                    "Inventory: Open up additional ad inventory tiers on " + alert.getPlatform(),
                    "Bidding: Test target impression share bidding to ensure budget is fully utilised"
                );
                tests = List.of(
                    "A/B test: Current narrow targeting vs 20% broader audience — measure ROAS impact",
                    "Test: Programmatic guaranteed vs open auction inventory mix"
                );
                impact = "Full budget utilisation expected within 24–48 hours; impression volume increase of 40–60%";
                timeToImpact = "Spend pace should normalise within 6–12 hours of bid and targeting adjustments";
            }
            default -> {
                rca = "Campaign " + alert.getCampaignName() + " on " + alert.getPlatform() +
                    " is underperforming across multiple KPIs. " + alert.getDescription();
                budget = "Reduce daily spend by 20% and reallocate to better-performing campaigns pending further analysis.";
                actions = List.of(
                    "Review campaign setup — targeting, creative, bid strategy, and placement settings",
                    "Compare performance against similar campaigns on " + alert.getPlatform(),
                    "Schedule campaign review call with advertiser " + alert.getAdvertiser()
                );
                strategies = List.of(
                    "Conduct full campaign audit across targeting, creative, and bidding",
                    "Benchmark against Disney Ad Platform averages for " + alert.getPlatform()
                );
                tests = List.of(
                    "A/B test creative variants to identify highest-performing messaging",
                    "Test alternative audience segments to find better-fit cohorts"
                );
                impact = "Improvement dependent on root cause — expect measurable change within 7–14 days";
                timeToImpact = "7–14 days post-optimisation";
            }
        }

        return OptimizationRecommendation.builder()
                .recommendationId(UUID.randomUUID().toString())
                .alertId(alert.getAlertId())
                .campaignId(alert.getCampaignId())
                .campaignName(alert.getCampaignName())
                .advertiser(alert.getAdvertiser())
                .platform(alert.getPlatform())
                .severity(alert.getSeverity())
                .rootCauseAnalysis(rca)
                .budgetReallocation(budget)
                .immediateActions(actions)
                .optimizationStrategies(strategies)
                .aToTestSuggestions(tests)
                .expectedImpact(impact)
                .timeToImpact(timeToImpact)
                .generatedAt(Instant.now())
                .aiModel(CLAUDE_MODEL + " [DEMO MODE — set ANTHROPIC_API_KEY for live AI]")
                .build();
    }
}

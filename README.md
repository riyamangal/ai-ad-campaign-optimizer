# 🎬 AI Ad Campaign Optimizer — Disney Ad Platform POC

An AI-powered advertising campaign performance analysis and optimization engine,
built to demonstrate alignment with **Disney Entertainment and ESPN Product & Technology's
Ad Platform** engineering team.

> *"Ad Platform builds Disney's industry-leading advertising technology, supporting sports,
> news, and entertainment content across all major media platforms. Our systems handle
> high-scale, high-throughput, revenue-critical workloads."*
> — Disney Staff/Architect Software Engineer (Ad Platform), Job ID 10141579

---

## What This Does

```
Campaign Performance Data  →  Analysis Engine  →  AI Optimization Agent  →  Recommendations
  (Disney+, Hulu, ESPN,       (KPI thresholds,      (Claude API —             (budget realloc,
       ABC campaigns)          trend detection)     structured output)        A/B test ideas,
                                                                             targeting changes)
```

### Key Capabilities

| Capability | Details |
|---|---|
| **Campaign Ingestion** | Simulates real-time performance data from Disney+, Hulu, ESPN, and ABC ad campaigns (CTR, ROAS, CPM, viewability, completion rate, budget pacing) |
| **Performance Analysis** | Detects: LOW_CTR, LOW_ROAS, HIGH_CPM, LOW_VIEWABILITY, LOW_COMPLETION_RATE, BUDGET_OVERPACE, BUDGET_UNDERPACE, COMPOUND failures |
| **AI Optimization** | Claude API generates structured recommendations: root cause analysis, budget reallocation, targeting strategies, A/B test ideas |
| **Parallel Processing** | CompletableFuture-based concurrent recommendation generation across all underperforming campaigns |
| **REST API** | Self-service endpoints for triggering analysis and filtering recommendations by platform or severity |
| **Scheduled Analysis** | Automatic campaign scans every 60 seconds (simulating live data pipeline) |
| **Demo Mode** | Fully functional without an API key — generates realistic recommendations for every alert type |

---

## Architecture

```
┌──────────────────────────────────────────────────────────────────┐
│                    AI Ad Campaign Optimizer                        │
│                                                                    │
│  ┌──────────────────┐    ┌────────────────────────────────────┐  │
│  │  MockCampaignFeed │    │       REST API Controller           │  │
│  │ (Kafka/Druid sim) │    │  POST /analyse                      │  │
│  └────────┬─────────┘    │  GET  /recommendations              │  │
│           │               │  GET  /recommendations/{campaignId} │  │
│           ▼               │  GET  /campaigns/alerts             │  │
│  ┌──────────────────────┐ └──────────────┬─────────────────────┘  │
│  │ PerformanceAnalysis  │                │                          │
│  │      Service         │◄───────────────┘                         │
│  └────────┬─────────────┘                                          │
│           │  List<PerformanceAlert>                                 │
│           ▼                                                         │
│  ┌──────────────────────────────┐                                  │
│  │     OrchestrationService     │                                  │
│  │  CompletableFuture parallel  │                                  │
│  │  AI calls per alert          │                                  │
│  └────────┬─────────────────────┘                                  │
│           │  async per alert                                        │
│           ▼                                                         │
│  ┌────────────────────┐  ┌──────────────────────────────────────┐ │
│  │ CampaignOptimizer  │─►│  Claude API (claude-sonnet)           │ │
│  │      Agent         │  │  Structured JSON recommendation       │ │
│  └────────────────────┘  └──────────────────────────────────────┘ │
└──────────────────────────────────────────────────────────────────┘
```

---

## Disney Ad Platforms Simulated

| Platform | Campaigns |
|---|---|
| `ESPN` | Nike NFL Season (healthy), Samsung Galaxy Game Day (underpacing) |
| `DISNEY_PLUS` | Apple iPhone 16 (low CTR/ROAS), Netflix Gaming (compound failure) |
| `HULU` | Coca-Cola Summer (overpacing + low viewability), McDonald's Breakfast (healthy) |
| `ABC` | Amazon Prime New Arrivals (low conversion rate) |

---

## Getting Started

### Prerequisites
- Java 17+, Maven 3.8+
- (Optional) Anthropic API key for live AI recommendations

### Run in Demo Mode

```bash
git clone https://github.com/riyamangal/ai-ad-campaign-optimizer.git
cd ai-ad-campaign-optimizer
mvn spring-boot:run
```

### Run with Live Claude AI

```bash
export ANTHROPIC_API_KEY=your_key_here
mvn spring-boot:run
```

---

## API Reference

### Trigger Full Analysis
```bash
curl -X POST http://localhost:8080/api/v1/ad-optimizer/analyse | jq .
```

**Response:**
```json
{
  "success": true,
  "campaignsAnalysed": 7,
  "alertsDetected": 5,
  "recommendationsGenerated": 5,
  "data": [
    {
      "campaignId": "CAM-DPLUS-002",
      "campaignName": "Apple iPhone 16 — Holiday Push",
      "platform": "DISNEY_PLUS",
      "severity": "CRITICAL",
      "rootCauseAnalysis": "CTR of 0.11% and ROAS of 0.9x indicate the creative is not resonating...",
      "budgetReallocation": "Reduce daily budget by 30% ($20,000 → $14,000) until creative is refreshed...",
      "immediateActions": ["Pause current creative and swap in alternative within 24 hours", "..."],
      "optimizationStrategies": ["Switch to interest-based targeting on Disney+", "..."],
      "aToTestSuggestions": ["A/B test: emotional storytelling vs product-feature creative", "..."],
      "expectedImpact": "CTR improvement to 0.40–0.55% expected within 2 weeks",
      "timeToImpact": "CTR changes visible within 48–72 hours"
    }
  ]
}
```

### Filter by Platform
```bash
curl "http://localhost:8080/api/v1/ad-optimizer/recommendations?platform=ESPN" | jq .
```

### Filter by Severity
```bash
curl "http://localhost:8080/api/v1/ad-optimizer/recommendations?severity=CRITICAL" | jq .
```

### View Raw Campaign Data
```bash
curl http://localhost:8080/api/v1/ad-optimizer/campaigns | jq .
```

### Detection Only (No AI)
```bash
curl http://localhost:8080/api/v1/ad-optimizer/campaigns/alerts | jq .
```

---

## Sample AI-Generated Recommendation

```
CAMPAIGN:  Apple iPhone 16 — Holiday Push (CAM-DPLUS-002)
PLATFORM:  DISNEY_PLUS | ADVERTISER: Apple
SEVERITY:  CRITICAL

ROOT CAUSE:
  CTR of 0.11% is 3x below the streaming benchmark (0.30%) and ROAS of 0.9x means
  Disney is delivering $312,000 in spend against less than that in return. The creative
  is not resonating with Disney+'s family audience — Apple's tech-forward messaging
  is likely misaligned with the platform's content context.

BUDGET REALLOCATION:
  Reduce daily budget by 30% ($20,000 → $14,000) immediately. Reallocate $6,000/day
  to top-performing campaigns (Nike ESPN pre-roll: 4.8x ROAS). Resume full budget
  only after creative refresh is validated in A/B test.

IMMEDIATE ACTIONS:
  1. Pause current creative — swap in family-oriented iPhone variant within 24 hours
  2. Apply frequency cap: max 2 impressions/user/day to reduce waste
  3. Narrow targeting to Disney+ family subscribers with purchase intent signals

OPTIMIZATION STRATEGIES:
  1. Creative: Test family use-case messaging (Family Sharing, kids content, parental controls)
     vs current tech-spec-forward creative
  2. Targeting: Layer Disney+ family subscriber segment + household income $75k+
  3. Placement: Test pause ads vs pre-roll — pause ads have higher viewability on Disney+
  4. Bidding: Switch to target ROAS bidding at 3.0x floor

A/B TESTS:
  1. Family lifestyle creative vs product-feature creative — 50/50 split, 7 days
  2. Pre-roll vs pause ad format — measure completion rate and ROAS by format

EXPECTED IMPACT: CTR improvement to 0.45–0.60%, ROAS to 2.8–3.5x within 2 weeks
TIME TO IMPACT:  CTR visible in 48–72 hours; ROAS improvement measurable after 7 days
```

---

## Why This Is Relevant to Disney's Ad Platform

| Disney JD Requirement | This POC |
|---|---|
| "High-scale, high-throughput, revenue-critical workloads" | Campaign analysis pipeline processes 7 platforms concurrently with parallel AI calls |
| "AI-driven advertising platforms" | Claude API integration generates structured ad optimization recommendations |
| "Hands-on technical leadership across squads" | Clean layered architecture — each module independently owned and testable |
| "Champion quality engineering practices (unit testing, pipeline automation)" | 8 unit tests, scheduled pipeline automation, Spring Actuator observability |
| "Assist in rapid prototyping of design concepts" | Full POC from concept to working REST API |
| "Translate business requirements into elegant technical solutions" | KPI thresholds calibrated to IAB industry standards, Disney's 4 platforms represented |

---

## My Background That Maps to This Role

This POC draws directly on real production experience:
- **High-frequency, revenue-critical systems**: Investment risk calculation at Citi Bank (AVP) and forex trading platforms at Synechron operate at the same engineering rigour — latency-sensitive, fault-tolerant, distributed
- **AI agents in production**: Built Claude API + LangChain reconciliation agent at Virtusa reducing manual effort 60%
- **Parallel processing**: CompletableFuture architecture here mirrors the pattern that delivered 40% API latency improvement at Virtusa
- **E-commerce ad tech**: Payment and subscription systems at Accenture (Swisscom) are adjacent to the advertiser/billing side of ad platforms

---

## Extending This POC

| Extension | How |
|---|---|
| Real-time data | Replace `MockCampaignFeed` with a `@KafkaListener` consuming bid/win/impression events |
| Persistence | Spring Data JPA → PostgreSQL for recommendation history and trend analysis |
| Dashboard | React frontend — campaign health heatmap by platform, severity drill-down |
| Alerting | Slack/PagerDuty webhook on CRITICAL recommendations |
| ML layer | Train a gradient boosting model on historical campaign data to predict ROAS before spend |

---

## Tech Stack
**Java 17** · **Spring Boot 3.2** · **WebFlux** · **CompletableFuture** · **Claude API** · **Spring Actuator** · **JUnit 5** · **Maven**

---

## Author
**Riya Mangal** — Associate Architect | Backend & AI Systems
[linkedin.com/in/riya-mangal-829538a2](https://linkedin.com/in/riya-mangal-829538a2) | [github.com/riyamangal](https://github.com/riyamangal)

*Built as a technical POC demonstrating alignment with Disney's Ad Platform engineering vision.*

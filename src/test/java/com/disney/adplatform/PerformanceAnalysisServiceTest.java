package com.disney.adplatform;

import com.disney.adplatform.model.CampaignMetrics;
import com.disney.adplatform.model.PerformanceAlert;
import com.disney.adplatform.service.PerformanceAnalysisService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PerformanceAnalysisServiceTest {

    private PerformanceAnalysisService service;

    @BeforeEach
    void setUp() { service = new PerformanceAnalysisService(); }

    private CampaignMetrics healthy() {
        return CampaignMetrics.builder()
                .campaignId("CAM-001").campaignName("Healthy Campaign")
                .advertiser("Nike").platform("ESPN").adFormat("PRE_ROLL")
                .targetAudience("Sports fans 18-49")
                .ctr(0.65).roas(4.2).cpm(28.0)
                .viewabilityRate(85.0).completionRate(78.0).conversionRate(2.5)
                .dailyBudget(10000).dailySpend(9500)
                .totalBudget(200000).totalSpend(120000)
                .impressions(4_000_000).clicks(26_000).conversions(650)
                .startDate(LocalDate.now().minusDays(10)).endDate(LocalDate.now().plusDays(20))
                .status("ACTIVE").build();
    }

    @Test
    void healthyCampaign_shouldProduceNoAlerts() {
        assertThat(service.analyse(List.of(healthy()))).isEmpty();
    }

    @Test
    void lowCtr_shouldProduceHighAlert() {
        var c = healthy(); c.setCtr(0.20);
        var alerts = service.analyse(List.of(c));
        assertThat(alerts).anyMatch(a -> a.getAlertType() == PerformanceAlert.AlertType.LOW_CTR
                && a.getSeverity() == PerformanceAlert.Severity.HIGH);
    }

    @Test
    void criticallyLowCtr_shouldProduceCriticalAlert() {
        var c = healthy(); c.setCtr(0.08);
        var alerts = service.analyse(List.of(c));
        assertThat(alerts).anyMatch(a -> a.getAlertType() == PerformanceAlert.AlertType.LOW_CTR
                && a.getSeverity() == PerformanceAlert.Severity.CRITICAL);
    }

    @Test
    void lowRoas_shouldProduceAlert() {
        var c = healthy(); c.setRoas(1.5);
        var alerts = service.analyse(List.of(c));
        assertThat(alerts).anyMatch(a -> a.getAlertType() == PerformanceAlert.AlertType.LOW_ROAS);
    }

    @Test
    void budgetOverpace_shouldProduceHighAlert() {
        var c = healthy(); c.setDailyBudget(10000); c.setDailySpend(12000);
        var alerts = service.analyse(List.of(c));
        assertThat(alerts).anyMatch(a -> a.getAlertType() == PerformanceAlert.AlertType.BUDGET_OVERPACE);
    }

    @Test
    void budgetUnderpace_shouldProduceAlert() {
        var c = healthy(); c.setDailyBudget(10000); c.setDailySpend(3000);
        var alerts = service.analyse(List.of(c));
        assertThat(alerts).anyMatch(a -> a.getAlertType() == PerformanceAlert.AlertType.BUDGET_UNDERPACE);
    }

    @Test
    void multipleIssues_shouldCollapseToCOMPOUND() {
        var c = healthy();
        c.setCtr(0.09); c.setRoas(0.6); c.setViewabilityRate(50.0);
        c.setCompletionRate(30.0); c.setCpm(52.0);
        var alerts = service.analyse(List.of(c));
        assertThat(alerts).hasSize(1);
        assertThat(alerts.get(0).getAlertType()).isEqualTo(PerformanceAlert.AlertType.COMPOUND);
        assertThat(alerts.get(0).getSeverity()).isEqualTo(PerformanceAlert.Severity.CRITICAL);
    }

    @Test
    void multipleCampaigns_shouldOnlyFlagUnderperformers() {
        var good = healthy();
        var bad = healthy(); bad.setCampaignId("CAM-002"); bad.setCtr(0.09); bad.setRoas(0.7);
        var alerts = service.analyse(List.of(good, bad));
        assertThat(alerts).allMatch(a -> a.getCampaignId().equals("CAM-002"));
    }
}

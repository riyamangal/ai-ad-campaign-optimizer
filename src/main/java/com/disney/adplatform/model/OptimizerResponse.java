package com.disney.adplatform.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OptimizerResponse {

    private boolean success;
    private int campaignsAnalysed;
    private int alertsDetected;
    private int recommendationsGenerated;
    private String message;
    private Object data;

    public static OptimizerResponse ok(int campaigns, int alerts, int recs, Object data) {
        return OptimizerResponse.builder()
                .success(true)
                .campaignsAnalysed(campaigns)
                .alertsDetected(alerts)
                .recommendationsGenerated(recs)
                .message(String.format("Analysed %d campaigns, detected %d issues, generated %d recommendations",
                        campaigns, alerts, recs))
                .data(data)
                .build();
    }

    public static OptimizerResponse error(String message) {
        return OptimizerResponse.builder()
                .success(false)
                .message(message)
                .build();
    }
}

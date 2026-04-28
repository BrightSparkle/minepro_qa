package org.example.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record LimsPostAnalysesRequest(
        @JsonProperty("MNPR_ORDERS") List<MnprOrder> mnprOrders
) {
    public record MnprOrder(
            @JsonProperty("ORDER_ID") String orderId,
            @JsonProperty("MNPRO_PROBES") List<MnproProbe> mnproProbes
    ) {}

    public record MnproProbe(
            @JsonProperty("PROBE_ID") String probeId,
            @JsonProperty("STATUS") String status,
            @JsonProperty("MNPR_RESULTS") List<MnprResult> mnprResults
    ) {}

    public record MnprResult(
            @JsonProperty("ACTION") String action,
            @JsonProperty("ELEMENT") String element,
            @JsonProperty("METHOD") String method,
            @JsonProperty("READY_DT") String readyDt,
            @JsonProperty("RESULT") Double result,
            @JsonProperty("UNIT") String unit
    ) {}
}
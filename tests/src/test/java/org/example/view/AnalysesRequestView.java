package org.example.view;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnalysesRequestView {
    @JsonProperty("MNPR_ORDERS")
    private List<MnprOrder> mnprOrders;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MnprOrder {
        @JsonProperty("ORDER_ID")
        private String orderId;
        @JsonProperty("MNPRO_PROBES")
        private List<MnproProbe> mnproProbes;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MnproProbe {
        @JsonProperty("PROBE_ID")
        private String probeId;
        @JsonProperty("STATUS")
        private String status;
        @JsonProperty("MNPR_RESULTS")
        private List<MnprResult> mnprResults;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MnprResult {
        @JsonProperty("ACTION")
        private String action;
        @JsonProperty("ELEMENT")
        private String element;
        @JsonProperty("METHOD")
        private String method;
        @JsonProperty("READY_DT")
        private String readyDt;
        @JsonProperty("RESULT")
        private Double result;
        @JsonProperty("UNIT")
        private String unit;
    }
}
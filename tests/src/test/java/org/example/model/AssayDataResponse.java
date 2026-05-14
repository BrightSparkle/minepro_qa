package org.example.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssayDataResponse {

    @JsonProperty(value = "DATA", access = JsonProperty.Access.WRITE_ONLY)
    private Data data;

    @JsonProperty("MNPR_ORDERS")
    private List<MnprOrder> mnprOrders = new ArrayList<>();

    @lombok.Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Data {
        @JsonProperty("ASSAY_ORDERS")
        private List<AssayOrder> assayOrders;
    }

    @lombok.Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AssayOrder {
        @JsonProperty("MINE_ID")
        private String mineId;
        @JsonProperty("ORDERS")
        private List<Order> orders;
    }

    @lombok.Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Order {
        @JsonProperty("ASYOR_ID")
        private String asyorId;
        @JsonProperty("START_DATE")
        private String startDate;
        @JsonProperty("ACTOR")
        private String actor;
        @JsonProperty("NAME")
        private String name;
        @JsonProperty("STATUS")
        private String status;
        @JsonProperty("CONTROL_KINDS")
        private String controlKinds;
        @JsonProperty("ELEMENTS")
        private List<String> elements;
        @JsonProperty("PROBES")
        private List<Probe> probes;
    }

    @lombok.Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Probe {
        @JsonProperty("PRBASY_ID")
        private String prbasyId;
        @JsonProperty("GEOLOGIC_SAMPLE_NUMBER")
        private String geologicSampleNumber;
        @JsonProperty("PROBE_URGENCY")
        private Integer probeUrgency;
        @JsonProperty("IS_CONTROL_SAMPLE")
        private Boolean isControlSample;
        @JsonProperty("PROBE_KINDS")
        private String probeKinds;
        @JsonProperty("PROBE_STATUS")
        private String probeStatus;
        @JsonProperty("REGISTRATION_NUMBER_SOP")
        private String registrationNumberSop;
        @JsonProperty("GEOLOGIC_NUMBER_DUPLICATE")
        private String geologicNumberDuplicate;
        @JsonProperty("ORE_OBJECT")
        private String oreObject;
        @JsonProperty("ROCK_CODE")
        private String rockCode;
    }

    @lombok.Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MnprOrder {
        @JsonProperty("ORDER_ID")
        private String orderId;
        @JsonProperty("MNPRO_PROBES")
        private List<MnproProbe> mnproProbes = new ArrayList<>();
    }

    @lombok.Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MnproProbe {
        @JsonProperty("PROBE_ID")
        private String probeId;
        @JsonProperty("STATUS")
        private String status;
        @JsonProperty("MNPR_RESULTS")
        private List<MnprResult> mnprResults = new ArrayList<>();
    }

    @lombok.Data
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
package org.example.view;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class AssayDataResponseView {
    @JsonProperty("DATA")
    private Data data;

    @lombok.Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Data {
        @JsonProperty("ASSAY_ORDERS")
        private List<AssayOrder> assayOrders;
    }

    @lombok.Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class AssayOrder {
        @JsonProperty("MINE_ID")
        private String mineId;
        @JsonProperty("ORDERS")
        private List<Order> orders;
    }

    @lombok.Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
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
    @JsonIgnoreProperties(ignoreUnknown = true)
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
}
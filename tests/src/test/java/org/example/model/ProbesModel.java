package org.example.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProbesModel {
    private List<OrderInfo> orders;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderInfo {
        private String orderId;
        private String startDate;
        private String actor;
        private String name;
        private String status;
        private String controlKinds;
        private List<String> elements;
        private List<ProbeInfo> probes;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProbeInfo {
        private String probeId;
        private String geologicSampleNumber;
        private Integer probeUrgency;
        private Boolean isControlSample;
        private String probeKinds;
        private String probeStatus;
        private String registrationNumberSop;
        private String geologicNumberDuplicate;
        private String oreObject;
        private String rockCode;

        private String targetStatus;
        private List<MnprResult> results;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MnprResult {
        private String action;
        private String element;
        private String method;
        private String readyDt;
        private Double result;
        private String unit;
    }
}
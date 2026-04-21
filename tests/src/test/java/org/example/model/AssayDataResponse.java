package org.example.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record AssayDataResponse(
        @JsonProperty("DATA") Data data
) {
    public record Data(
            @JsonProperty("ASSAY_ORDERS") List<AssayOrder> assayOrders
    ) {}

    public record AssayOrder(
            @JsonProperty("MINE_ID") String mineId,
            @JsonProperty("ORDERS") List<Order> orders
    ) {}

    public record Order(
            @JsonProperty("ASYOR_ID") String asyorId,
            @JsonProperty("START_DATE") String startDate,
            @JsonProperty("ACTOR") String actor,
            @JsonProperty("NAME") String name,
            @JsonProperty("STATUS") String status,
            @JsonProperty("CONTROL_KINDS") String controlKinds,
            @JsonProperty("ELEMENTS") List<String> elements,
            @JsonProperty("PROBES") List<Probe> probes
    ) {}

    public record Probe(
            @JsonProperty("PRBASY_ID") String prbasyId,
            @JsonProperty("GEOLOGIC_SAMPLE_NUMBER") String geologicSampleNumber,
            @JsonProperty("PROBE_URGENCY") Integer probeUrgency,
            @JsonProperty("IS_CONTROL_SAMPLE") Boolean isControlSample,
            @JsonProperty("PROBE_KINDS") String probeKinds,
            @JsonProperty("PROBE_STATUS") String probeStatus,
            @JsonProperty("REGISTRATION_NUMBER_SOP") String registrationNumberSop,
            @JsonProperty("GEOLOGIC_NUMBER_DUPLICATE") String geologicNumberDuplicate,
            @JsonProperty("ORE_OBJECT") String oreObject,
            @JsonProperty("ROCK_CODE") String rockCode
    ) {}
}
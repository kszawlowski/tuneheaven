package com.wolfrasoft.tuneheaven.stats.dto;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.wolfrasoft.tuneheaven.common.util.TwoDecimalSerializer;

public record MonthlyAverageResponse(
        String month,
        @JsonSerialize(using = TwoDecimalSerializer.class)
        double avg
) {}

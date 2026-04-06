package com.adops.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DailyTrendDto(
        LocalDate date,
        BigDecimal cost,
        BigDecimal revenue,
        long clicks,
        int conversions,
        long impressions
) {}

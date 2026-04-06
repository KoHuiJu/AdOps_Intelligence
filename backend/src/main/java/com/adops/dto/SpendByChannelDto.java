package com.adops.dto;

import java.math.BigDecimal;

public record SpendByChannelDto(
        String channel,
        BigDecimal spend
) {}

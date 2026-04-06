package com.adops.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CampaignListDto(
        Long id,
        String name,
        String brandName,
        String channelName,
        String status,
        String managerName,
        BigDecimal dailyBudget,
        BigDecimal totalBudget,
        LocalDate startDate,
        LocalDate endDate,
        long todayImpressions,
        long todayClicks,
        BigDecimal todayCost,
        int todayConversions,
        BigDecimal todayRevenue,
        double todayCtr,
        BigDecimal todayCpc,
        double todayRoas,
        double budgetBurnRate,
        int openIssueCount,
        boolean hasAnomaly
) {}

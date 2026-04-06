package com.adops.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record DashboardSummaryDto(
        long totalCampaigns,
        long activeCampaigns,
        long pausedCampaigns,
        BigDecimal totalSpendToday,
        BigDecimal totalRevenueToday,
        long totalImpressionsToday,
        long totalClicksToday,
        int totalConversionsToday,
        double averageCtr,
        double averageRoas,
        int openIssues,
        int criticalIssues,
        List<SpendByChannelDto> spendByChannel,
        List<DailyTrendDto> last7DaysTrend,
        Map<String, Integer> statusDistribution
) {}

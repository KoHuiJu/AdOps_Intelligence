package com.adops.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record CampaignDetailDto(
        Long id,
        String name,
        String brandName,
        Long brandId,
        String channelName,
        Long channelId,
        String channelType,
        String managerName,
        Long managerId,
        String status,
        String objective,
        BigDecimal dailyBudget,
        BigDecimal totalBudget,
        LocalDate startDate,
        LocalDate endDate,
        Double targetCtr,
        Double targetRoas,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        long totalImpressions,
        long totalClicks,
        BigDecimal totalCost,
        int totalConversions,
        BigDecimal totalRevenue,
        double avgCtr,
        BigDecimal avgCpc,
        double avgRoas
) {}

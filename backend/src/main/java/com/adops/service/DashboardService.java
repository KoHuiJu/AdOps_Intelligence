package com.adops.service;

import com.adops.dto.DailyTrendDto;
import com.adops.dto.DashboardSummaryDto;
import com.adops.dto.SpendByChannelDto;
import com.adops.entity.Campaign;
import com.adops.entity.CampaignStatus;
import com.adops.entity.DailyMetric;
import com.adops.entity.IssueStatus;
import com.adops.entity.IssueSeverity;
import com.adops.repository.CampaignRepository;
import com.adops.repository.DailyMetricRepository;
import com.adops.repository.IssueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final CampaignRepository campaignRepository;
    private final DailyMetricRepository dailyMetricRepository;
    private final IssueRepository issueRepository;

    public DashboardSummaryDto getSummary() {
        List<Campaign> allCampaigns = campaignRepository.findAll();
        LocalDate today = LocalDate.now();

        long totalCampaigns = allCampaigns.size();
        long activeCampaigns = allCampaigns.stream().filter(c -> c.getStatus() == CampaignStatus.ACTIVE).count();
        long pausedCampaigns = allCampaigns.stream().filter(c -> c.getStatus() == CampaignStatus.PAUSED).count();

        // Today's metrics
        List<DailyMetric> todayMetrics = dailyMetricRepository.findByDate(today);

        BigDecimal totalSpendToday = todayMetrics.stream()
                .map(DailyMetric::getCost)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalRevenueToday = todayMetrics.stream()
                .map(DailyMetric::getRevenue)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long totalImpressionsToday = todayMetrics.stream().mapToLong(m -> m.getImpressions() != null ? m.getImpressions() : 0).sum();
        long totalClicksToday = todayMetrics.stream().mapToLong(m -> m.getClicks() != null ? m.getClicks() : 0).sum();
        int totalConversionsToday = todayMetrics.stream().mapToInt(m -> m.getConversions() != null ? m.getConversions() : 0).sum();

        double averageCtr = totalImpressionsToday > 0 ? (double) totalClicksToday / totalImpressionsToday * 100 : 0;
        double averageRoas = totalSpendToday.compareTo(BigDecimal.ZERO) > 0
                ? totalRevenueToday.divide(totalSpendToday, 4, RoundingMode.HALF_UP).doubleValue()
                : 0;

        // Issues
        int openIssues = (int) issueRepository.countByStatus(IssueStatus.OPEN);
        int criticalIssues = (int) issueRepository.countBySeverityAndStatus(IssueSeverity.CRITICAL, IssueStatus.OPEN);

        // Spend by channel
        Map<String, BigDecimal> channelSpend = new HashMap<>();
        for (DailyMetric m : todayMetrics) {
            String channelName = m.getCampaign().getChannel().getName();
            channelSpend.merge(channelName, m.getCost() != null ? m.getCost() : BigDecimal.ZERO, BigDecimal::add);
        }
        List<SpendByChannelDto> spendByChannel = channelSpend.entrySet().stream()
                .map(e -> new SpendByChannelDto(e.getKey(), e.getValue()))
                .sorted(Comparator.comparing(SpendByChannelDto::spend).reversed())
                .toList();

        // Last 7 days trend
        LocalDate sevenDaysAgo = today.minusDays(6);
        List<DailyMetric> last7DaysMetrics = dailyMetricRepository.findByDateBetween(sevenDaysAgo, today);
        Map<LocalDate, List<DailyMetric>> byDate = last7DaysMetrics.stream()
                .collect(Collectors.groupingBy(DailyMetric::getDate));

        List<DailyTrendDto> last7DaysTrend = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate date = sevenDaysAgo.plusDays(i);
            List<DailyMetric> dayMetrics = byDate.getOrDefault(date, Collections.emptyList());
            BigDecimal dayCost = dayMetrics.stream().map(DailyMetric::getCost).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal dayRevenue = dayMetrics.stream().map(DailyMetric::getRevenue).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
            long dayClicks = dayMetrics.stream().mapToLong(m -> m.getClicks() != null ? m.getClicks() : 0).sum();
            int dayConversions = dayMetrics.stream().mapToInt(m -> m.getConversions() != null ? m.getConversions() : 0).sum();
            long dayImpressions = dayMetrics.stream().mapToLong(m -> m.getImpressions() != null ? m.getImpressions() : 0).sum();
            last7DaysTrend.add(new DailyTrendDto(date, dayCost, dayRevenue, dayClicks, dayConversions, dayImpressions));
        }

        // Status distribution
        Map<String, Integer> statusDistribution = new LinkedHashMap<>();
        for (CampaignStatus s : CampaignStatus.values()) {
            statusDistribution.put(s.name(), (int) allCampaigns.stream().filter(c -> c.getStatus() == s).count());
        }

        return new DashboardSummaryDto(
                totalCampaigns, activeCampaigns, pausedCampaigns,
                totalSpendToday, totalRevenueToday,
                totalImpressionsToday, totalClicksToday, totalConversionsToday,
                Math.round(averageCtr * 100.0) / 100.0,
                Math.round(averageRoas * 100.0) / 100.0,
                openIssues, criticalIssues,
                spendByChannel, last7DaysTrend, statusDistribution
        );
    }
}

package com.adops.service;

import com.adops.entity.*;
import com.adops.repository.CampaignRepository;
import com.adops.repository.DailyMetricRepository;
import com.adops.repository.IssueRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class IssueDetectionService {

    private final CampaignRepository campaignRepository;
    private final DailyMetricRepository dailyMetricRepository;
    private final IssueRepository issueRepository;

    private static final List<IssueStatus> ACTIVE_STATUSES = List.of(IssueStatus.OPEN, IssueStatus.ACKNOWLEDGED);

    @Scheduled(cron = "0 0 1 * * *")
    public void scheduledDetection() {
        log.info("이슈 자동 감지 시작");
        int count = detect(LocalDate.now().minusDays(1));
        log.info("이슈 자동 감지 완료: {}건 생성", count);
    }

    @Transactional
    public int detect(LocalDate targetDate) {
        List<Campaign> activeCampaigns = campaignRepository.findByStatus(CampaignStatus.ACTIVE);
        List<Issue> newIssues = new ArrayList<>();

        for (Campaign campaign : activeCampaigns) {
            var todayMetric = dailyMetricRepository.findByCampaignIdAndDate(campaign.getId(), targetDate)
                    .orElse(null);

            List<DailyMetric> past7Days = dailyMetricRepository.findByCampaignIdAndDateBetween(
                    campaign.getId(), targetDate.minusDays(7), targetDate.minusDays(1));

            checkBudgetOverspend(campaign, todayMetric, newIssues);
            checkCtrDrop(campaign, todayMetric, newIssues);
            checkCpcSpike(campaign, todayMetric, past7Days, newIssues);
            checkNoImpressions(campaign, todayMetric, newIssues);
            checkConversionDrop(campaign, todayMetric, past7Days, newIssues);
            checkPacingFast(campaign, targetDate, newIssues);
        }

        if (!newIssues.isEmpty()) {
            issueRepository.saveAll(newIssues);
        }
        return newIssues.size();
    }

    private void checkBudgetOverspend(Campaign campaign, DailyMetric metric, List<Issue> issues) {
        if (metric == null || campaign.getDailyBudget() == null) return;
        BigDecimal threshold = campaign.getDailyBudget().multiply(BigDecimal.valueOf(1.2));
        if (metric.getCost().compareTo(threshold) > 0) {
            createIssueIfNotExists(campaign, IssueType.BUDGET_OVERSPEND, IssueSeverity.CRITICAL,
                    "일 예산 초과",
                    String.format("일 예산 %s원 대비 %s원 지출 (%.0f%% 초과)",
                            campaign.getDailyBudget(), metric.getCost(),
                            metric.getCost().divide(campaign.getDailyBudget(), 4, RoundingMode.HALF_UP)
                                    .multiply(BigDecimal.valueOf(100)).doubleValue() - 100),
                    issues);
        }
    }

    private void checkCtrDrop(Campaign campaign, DailyMetric metric, List<Issue> issues) {
        if (metric == null || campaign.getTargetCtr() == null || metric.getCtr() == null) return;
        double threshold = campaign.getTargetCtr() * 0.5;
        if (metric.getCtr() < threshold) {
            createIssueIfNotExists(campaign, IssueType.CTR_DROP, IssueSeverity.WARNING,
                    "CTR 급락",
                    String.format("목표 CTR %.2f%% 대비 현재 %.2f%% (목표의 %.0f%%)",
                            campaign.getTargetCtr() * 100, metric.getCtr() * 100,
                            (metric.getCtr() / campaign.getTargetCtr()) * 100),
                    issues);
        }
    }

    private void checkCpcSpike(Campaign campaign, DailyMetric metric, List<DailyMetric> past7Days, List<Issue> issues) {
        if (metric == null || metric.getCpc() == null || past7Days.isEmpty()) return;
        BigDecimal avgCpc = past7Days.stream()
                .filter(m -> m.getCpc() != null)
                .map(DailyMetric::getCpc)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(past7Days.stream().filter(m -> m.getCpc() != null).count()), 4, RoundingMode.HALF_UP);
        if (avgCpc.compareTo(BigDecimal.ZERO) == 0) return;
        BigDecimal threshold = avgCpc.multiply(BigDecimal.valueOf(2.0));
        if (metric.getCpc().compareTo(threshold) > 0) {
            createIssueIfNotExists(campaign, IssueType.CPC_SPIKE, IssueSeverity.WARNING,
                    "CPC 급등",
                    String.format("7일 평균 CPC %s원 대비 현재 %s원 (%.0f%% 상승)",
                            avgCpc, metric.getCpc(),
                            metric.getCpc().divide(avgCpc, 4, RoundingMode.HALF_UP)
                                    .multiply(BigDecimal.valueOf(100)).doubleValue() - 100),
                    issues);
        }
    }

    private void checkNoImpressions(Campaign campaign, DailyMetric metric, List<Issue> issues) {
        if (metric == null) return;
        if (metric.getImpressions() == null || metric.getImpressions() == 0) {
            createIssueIfNotExists(campaign, IssueType.NO_IMPRESSIONS, IssueSeverity.CRITICAL,
                    "노출 없음",
                    "활성 캠페인이지만 노출이 0건입니다. 광고 설정을 확인해주세요.",
                    issues);
        }
    }

    private void checkConversionDrop(Campaign campaign, DailyMetric metric, List<DailyMetric> past7Days, List<Issue> issues) {
        if (metric == null || metric.getConversions() == null || past7Days.isEmpty()) return;
        double avgConversions = past7Days.stream()
                .filter(m -> m.getConversions() != null)
                .mapToInt(DailyMetric::getConversions)
                .average()
                .orElse(0);
        if (avgConversions == 0) return;
        double threshold = avgConversions * 0.3;
        if (metric.getConversions() < threshold) {
            createIssueIfNotExists(campaign, IssueType.CONVERSION_DROP, IssueSeverity.WARNING,
                    "전환 급감",
                    String.format("7일 평균 전환 %.1f건 대비 현재 %d건 (%.0f%% 감소)",
                            avgConversions, metric.getConversions(),
                            (1 - metric.getConversions() / avgConversions) * 100),
                    issues);
        }
    }

    private void checkPacingFast(Campaign campaign, LocalDate targetDate, List<Issue> issues) {
        if (campaign.getTotalBudget() == null || campaign.getStartDate() == null || campaign.getEndDate() == null) return;
        if (campaign.getTotalBudget().compareTo(BigDecimal.ZERO) == 0) return;

        long totalDays = ChronoUnit.DAYS.between(campaign.getStartDate(), campaign.getEndDate());
        long elapsedDays = ChronoUnit.DAYS.between(campaign.getStartDate(), targetDate);
        if (totalDays <= 0 || elapsedDays <= 0) return;

        double expectedRate = (double) elapsedDays / totalDays;

        List<DailyMetric> allMetrics = dailyMetricRepository.findByCampaignIdAndDateBetween(
                campaign.getId(), campaign.getStartDate(), targetDate);
        BigDecimal totalSpent = allMetrics.stream()
                .map(DailyMetric::getCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        double actualRate = totalSpent.divide(campaign.getTotalBudget(), 4, RoundingMode.HALF_UP).doubleValue();

        if (actualRate - expectedRate > 0.3) {
            createIssueIfNotExists(campaign, IssueType.PACING_FAST, IssueSeverity.INFO,
                    "예산 소진 과속",
                    String.format("기간 경과율 %.0f%% 대비 예산 소진율 %.0f%% (%.0f%%p 초과)",
                            expectedRate * 100, actualRate * 100, (actualRate - expectedRate) * 100),
                    issues);
        }
    }

    private void createIssueIfNotExists(Campaign campaign, IssueType type, IssueSeverity severity,
                                         String title, String description, List<Issue> issues) {
        if (issueRepository.existsByCampaignIdAndTypeAndStatusIn(campaign.getId(), type, ACTIVE_STATUSES)) {
            return;
        }
        Issue issue = new Issue();
        issue.setCampaign(campaign);
        issue.setType(type);
        issue.setSeverity(severity);
        issue.setStatus(IssueStatus.OPEN);
        issue.setTitle(title);
        issue.setDescription(description);
        issue.setDetectedAt(LocalDateTime.now());
        issues.add(issue);
    }
}

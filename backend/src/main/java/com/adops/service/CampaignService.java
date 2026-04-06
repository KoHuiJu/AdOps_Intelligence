package com.adops.service;

import com.adops.dto.*;
import com.adops.entity.*;
import com.adops.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CampaignService {

    private final CampaignRepository campaignRepository;
    private final DailyMetricRepository dailyMetricRepository;
    private final IssueRepository issueRepository;
    private final MemoRepository memoRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public PageResponse<CampaignListDto> list(String status, Long brandId, Long channelId,
                                               String search, String sortBy, String sortDir,
                                               int page, int size) {
        List<Campaign> all = campaignRepository.findAll();
        LocalDate today = LocalDate.now();
        List<DailyMetric> todayMetrics = dailyMetricRepository.findByDate(today);
        Map<Long, DailyMetric> todayMetricByCampaign = todayMetrics.stream()
                .collect(Collectors.toMap(m -> m.getCampaign().getId(), m -> m, (a, b) -> a));

        // Filter
        var filtered = all.stream()
                .filter(c -> status == null || status.isEmpty() || c.getStatus().name().equalsIgnoreCase(status))
                .filter(c -> brandId == null || c.getBrand().getId().equals(brandId))
                .filter(c -> channelId == null || c.getChannel().getId().equals(channelId))
                .filter(c -> search == null || search.isEmpty() || c.getName().toLowerCase().contains(search.toLowerCase()))
                .toList();

        // Map to DTO
        List<CampaignListDto> dtos = filtered.stream().map(c -> {
            DailyMetric m = todayMetricByCampaign.get(c.getId());
            long imp = m != null && m.getImpressions() != null ? m.getImpressions() : 0;
            long clicks = m != null && m.getClicks() != null ? m.getClicks() : 0;
            BigDecimal cost = m != null && m.getCost() != null ? m.getCost() : BigDecimal.ZERO;
            int conv = m != null && m.getConversions() != null ? m.getConversions() : 0;
            BigDecimal rev = m != null && m.getRevenue() != null ? m.getRevenue() : BigDecimal.ZERO;
            double ctr = m != null && m.getCtr() != null ? m.getCtr() : 0;
            BigDecimal cpc = m != null && m.getCpc() != null ? m.getCpc() : BigDecimal.ZERO;
            double roas = m != null && m.getRoas() != null ? m.getRoas() : 0;

            double burnRate = 0;
            if (c.getTotalBudget() != null && c.getTotalBudget().compareTo(BigDecimal.ZERO) > 0) {
                List<DailyMetric> allMetrics = dailyMetricRepository.findByCampaignIdOrderByDateDesc(c.getId());
                BigDecimal totalSpent = allMetrics.stream()
                        .map(DailyMetric::getCost).filter(Objects::nonNull)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                burnRate = totalSpent.divide(c.getTotalBudget(), 4, RoundingMode.HALF_UP).doubleValue() * 100;
            }

            long openIssueCount = issueRepository.findByCampaignId(c.getId()).stream()
                    .filter(i -> i.getStatus() == IssueStatus.OPEN).count();

            boolean hasAnomaly = openIssueCount > 0;

            return new CampaignListDto(
                    c.getId(), c.getName(),
                    c.getBrand().getName(), c.getChannel().getName(),
                    c.getStatus().name(), c.getManager().getName(),
                    c.getDailyBudget(), c.getTotalBudget(),
                    c.getStartDate(), c.getEndDate(),
                    imp, clicks, cost, conv, rev,
                    Math.round(ctr * 100.0) / 100.0, cpc,
                    Math.round(roas * 100.0) / 100.0,
                    Math.round(burnRate * 100.0) / 100.0,
                    (int) openIssueCount, hasAnomaly
            );
        }).collect(Collectors.toList());

        // Sort
        if (sortBy != null && !sortBy.isEmpty()) {
            Comparator<CampaignListDto> comp = switch (sortBy) {
                case "name" -> Comparator.comparing(CampaignListDto::name, String.CASE_INSENSITIVE_ORDER);
                case "todayCost" -> Comparator.comparing(CampaignListDto::todayCost);
                case "todayRoas" -> Comparator.comparingDouble(CampaignListDto::todayRoas);
                case "todayCtr" -> Comparator.comparingDouble(CampaignListDto::todayCtr);
                case "budgetBurnRate" -> Comparator.comparingDouble(CampaignListDto::budgetBurnRate);
                case "openIssueCount" -> Comparator.comparingInt(CampaignListDto::openIssueCount);
                default -> Comparator.comparing(CampaignListDto::id);
            };
            if ("desc".equalsIgnoreCase(sortDir)) {
                comp = comp.reversed();
            }
            dtos.sort(comp);
        }

        // Paginate
        int totalElements = dtos.size();
        int totalPages = (int) Math.ceil((double) totalElements / size);
        int fromIndex = Math.min(page * size, totalElements);
        int toIndex = Math.min(fromIndex + size, totalElements);
        List<CampaignListDto> pageContent = dtos.subList(fromIndex, toIndex);

        return new PageResponse<>(pageContent, page, size, totalElements, totalPages);
    }

    @Transactional(readOnly = true)
    public CampaignDetailDto getById(Long id) {
        Campaign c = campaignRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Campaign not found: " + id));

        List<DailyMetric> metrics = dailyMetricRepository.findByCampaignIdOrderByDateDesc(c.getId());

        long totalImpressions = metrics.stream().mapToLong(m -> m.getImpressions() != null ? m.getImpressions() : 0).sum();
        long totalClicks = metrics.stream().mapToLong(m -> m.getClicks() != null ? m.getClicks() : 0).sum();
        BigDecimal totalCost = metrics.stream().map(DailyMetric::getCost).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
        int totalConversions = metrics.stream().mapToInt(m -> m.getConversions() != null ? m.getConversions() : 0).sum();
        BigDecimal totalRevenue = metrics.stream().map(DailyMetric::getRevenue).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);

        double avgCtr = totalImpressions > 0 ? (double) totalClicks / totalImpressions * 100 : 0;
        BigDecimal avgCpc = totalClicks > 0 ? totalCost.divide(BigDecimal.valueOf(totalClicks), 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
        double avgRoas = totalCost.compareTo(BigDecimal.ZERO) > 0
                ? totalRevenue.divide(totalCost, 4, RoundingMode.HALF_UP).doubleValue() : 0;

        return new CampaignDetailDto(
                c.getId(), c.getName(),
                c.getBrand().getName(), c.getBrand().getId(),
                c.getChannel().getName(), c.getChannel().getId(), c.getChannel().getType(),
                c.getManager().getName(), c.getManager().getId(),
                c.getStatus().name(), c.getObjective(),
                c.getDailyBudget(), c.getTotalBudget(),
                c.getStartDate(), c.getEndDate(),
                c.getTargetCtr(), c.getTargetRoas(),
                c.getCreatedAt(), c.getUpdatedAt(),
                totalImpressions, totalClicks, totalCost, totalConversions, totalRevenue,
                Math.round(avgCtr * 100.0) / 100.0, avgCpc,
                Math.round(avgRoas * 100.0) / 100.0
        );
    }

    @Transactional(readOnly = true)
    public List<DailyMetric> getMetrics(Long id, LocalDate startDate, LocalDate endDate) {
        if (startDate != null && endDate != null) {
            return dailyMetricRepository.findByCampaignIdAndDateBetween(id, startDate, endDate);
        }
        return dailyMetricRepository.findByCampaignIdOrderByDateDesc(id);
    }

    @Transactional(readOnly = true)
    public List<MemoDto> getMemos(Long id) {
        return memoRepository.findByCampaignIdOrderByCreatedAtDesc(id).stream()
                .map(m -> new MemoDto(m.getId(), m.getCampaign().getId(), m.getAuthor().getName(), m.getContent(), m.getCreatedAt()))
                .toList();
    }

    @Transactional
    public MemoDto addMemo(Long campaignId, MemoCreateRequest request) {
        Campaign campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new RuntimeException("Campaign not found: " + campaignId));
        User author = userRepository.findById(request.authorId())
                .orElseThrow(() -> new RuntimeException("User not found: " + request.authorId()));

        Memo memo = new Memo();
        memo.setCampaign(campaign);
        memo.setAuthor(author);
        memo.setContent(request.content());
        memo = memoRepository.save(memo);

        return new MemoDto(memo.getId(), campaignId, author.getName(), memo.getContent(), memo.getCreatedAt());
    }
}

package com.adops.repository;

import com.adops.entity.DailyMetric;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DailyMetricRepository extends JpaRepository<DailyMetric, Long> {

    List<DailyMetric> findByCampaignIdAndDateBetween(Long campaignId, LocalDate startDate, LocalDate endDate);

    List<DailyMetric> findByCampaignIdOrderByDateDesc(Long campaignId);

    List<DailyMetric> findByDate(LocalDate date);

    List<DailyMetric> findByDateBetween(LocalDate startDate, LocalDate endDate);

    Optional<DailyMetric> findByCampaignIdAndDate(Long campaignId, LocalDate date);
}

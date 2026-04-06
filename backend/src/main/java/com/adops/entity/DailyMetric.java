package com.adops.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class DailyMetric {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campaign_id")
    private Campaign campaign;

    private LocalDate date;

    private Long impressions;

    private Long clicks;

    private BigDecimal cost;

    private Integer conversions;

    private BigDecimal revenue;

    private Double ctr;

    private BigDecimal cpc;

    private BigDecimal cpa;

    private Double roas;
}

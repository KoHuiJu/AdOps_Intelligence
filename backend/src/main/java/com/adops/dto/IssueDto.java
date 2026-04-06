package com.adops.dto;

import java.time.LocalDateTime;

public record IssueDto(
        Long id,
        Long campaignId,
        String campaignName,
        String type,
        String severity,
        String status,
        String title,
        String description,
        LocalDateTime detectedAt,
        LocalDateTime resolvedAt
) {}

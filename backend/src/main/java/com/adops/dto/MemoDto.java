package com.adops.dto;

import java.time.LocalDateTime;

public record MemoDto(
        Long id,
        Long campaignId,
        String authorName,
        String content,
        LocalDateTime createdAt
) {}

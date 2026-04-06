package com.adops.dto;

public record MemoCreateRequest(
        String content,
        Long authorId
) {}

package com.adops.controller;

import com.adops.dto.*;
import com.adops.entity.DailyMetric;
import com.adops.service.CampaignService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/campaigns")
@RequiredArgsConstructor
public class CampaignController {

    private final CampaignService campaignService;

    @GetMapping
    public PageResponse<CampaignListDto> list(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long brandId,
            @RequestParam(required = false) Long channelId,
            @RequestParam(required = false) String search,
            @RequestParam(required = false, defaultValue = "id") String sortBy,
            @RequestParam(required = false, defaultValue = "asc") String sortDir,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "20") int size) {
        return campaignService.list(status, brandId, channelId, search, sortBy, sortDir, page, size);
    }

    @GetMapping("/{id}")
    public CampaignDetailDto getById(@PathVariable Long id) {
        return campaignService.getById(id);
    }

    @GetMapping("/{id}/metrics")
    public List<DailyMetric> getMetrics(
            @PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return campaignService.getMetrics(id, startDate, endDate);
    }

    @GetMapping("/{id}/memos")
    public List<MemoDto> getMemos(@PathVariable Long id) {
        return campaignService.getMemos(id);
    }

    @PostMapping("/{id}/memos")
    public MemoDto addMemo(@PathVariable Long id, @RequestBody MemoCreateRequest request) {
        return campaignService.addMemo(id, request);
    }
}

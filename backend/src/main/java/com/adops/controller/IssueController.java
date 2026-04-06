package com.adops.controller;

import com.adops.dto.IssueDto;
import com.adops.dto.IssueStatusUpdateRequest;
import com.adops.service.IssueDetectionService;
import com.adops.service.IssueService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/issues")
@RequiredArgsConstructor
public class IssueController {

    private final IssueService issueService;
    private final IssueDetectionService issueDetectionService;

    @GetMapping
    public List<IssueDto> list(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String severity,
            @RequestParam(required = false) Long campaignId) {
        return issueService.list(status, severity, campaignId);
    }

    @PatchMapping("/{id}/status")
    public IssueDto updateStatus(@PathVariable Long id, @RequestBody IssueStatusUpdateRequest request) {
        return issueService.updateStatus(id, request);
    }

    @PostMapping("/detect")
    public Map<String, Object> detect(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        LocalDate targetDate = date != null ? date : LocalDate.now().minusDays(1);
        int count = issueDetectionService.detect(targetDate);
        return Map.of("detectedCount", count, "targetDate", targetDate.toString());
    }
}

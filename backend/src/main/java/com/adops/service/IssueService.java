package com.adops.service;

import com.adops.dto.IssueDto;
import com.adops.dto.IssueStatusUpdateRequest;
import com.adops.entity.Issue;
import com.adops.entity.IssueStatus;
import com.adops.repository.IssueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class IssueService {

    private final IssueRepository issueRepository;

    @Transactional(readOnly = true)
    public List<IssueDto> list(String status, String severity, Long campaignId) {
        List<Issue> issues;

        if (status != null && !status.isEmpty()) {
            issues = issueRepository.findByStatus(IssueStatus.valueOf(status.toUpperCase()));
        } else {
            issues = issueRepository.findAll();
        }

        return issues.stream()
                .filter(i -> severity == null || severity.isEmpty() || i.getSeverity().name().equalsIgnoreCase(severity))
                .filter(i -> campaignId == null || i.getCampaign().getId().equals(campaignId))
                .sorted(Comparator.comparing(Issue::getDetectedAt).reversed())
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public IssueDto updateStatus(Long id, IssueStatusUpdateRequest request) {
        Issue issue = issueRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Issue not found: " + id));

        IssueStatus newStatus = IssueStatus.valueOf(request.status().toUpperCase());
        issue.setStatus(newStatus);

        if (newStatus == IssueStatus.RESOLVED) {
            issue.setResolvedAt(LocalDateTime.now());
        }

        issue = issueRepository.save(issue);
        return toDto(issue);
    }

    private IssueDto toDto(Issue i) {
        return new IssueDto(
                i.getId(),
                i.getCampaign().getId(),
                i.getCampaign().getName(),
                i.getType().name(),
                i.getSeverity().name(),
                i.getStatus().name(),
                i.getTitle(),
                i.getDescription(),
                i.getDetectedAt(),
                i.getResolvedAt()
        );
    }
}

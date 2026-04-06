package com.adops.repository;

import com.adops.entity.Issue;
import com.adops.entity.IssueSeverity;
import com.adops.entity.IssueStatus;
import com.adops.entity.IssueType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IssueRepository extends JpaRepository<Issue, Long> {

    List<Issue> findByStatus(IssueStatus status);

    List<Issue> findByCampaignId(Long campaignId);

    long countByStatus(IssueStatus status);

    long countBySeverityAndStatus(IssueSeverity severity, IssueStatus status);

    boolean existsByCampaignIdAndTypeAndStatusIn(Long campaignId, IssueType type, List<IssueStatus> statuses);
}

package com.adops.repository;

import com.adops.entity.Memo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MemoRepository extends JpaRepository<Memo, Long> {

    List<Memo> findByCampaignIdOrderByCreatedAtDesc(Long campaignId);
}

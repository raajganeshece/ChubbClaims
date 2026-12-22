package com.chubb.claims.claim;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ClaimTimelineRepository extends JpaRepository<ClaimTimelineEntity, Long> {

	List<ClaimTimelineEntity> findByClaimIdOrderByCreatedAtAsc(Long claimId);
}

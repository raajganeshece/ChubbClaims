package com.chubb.claims.info;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface InfoRequestRepository extends JpaRepository<InfoRequestEntity, Long> {

	List<InfoRequestEntity> findByClaimIdAndStatusOrderByCreatedAtAsc(Long claimId, InfoRequestStatus status);

	List<InfoRequestEntity> findByClaimIdOrderByCreatedAtAsc(Long claimId);

	boolean existsByClaimIdAndStatus(Long claimId, InfoRequestStatus status);
}

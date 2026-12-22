package com.chubb.claims.claim;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ClaimRepository extends JpaRepository<ClaimEntity, Long> {

	Optional<ClaimEntity> findByClaimNumber(String claimNumber);

	@Query("""
			select c from ClaimEntity c
			where (:market is null or c.market = :market)
			  and (:status is null or c.status = :status)
			  and (:assignedTo is null or c.assignedOfficerId = :assignedTo)
			order by c.id
			""")
	List<ClaimEntity> findQueue(@Param("market") Market market, @Param("status") ClaimStatus status,
			@Param("assignedTo") String assignedTo);

	List<ClaimEntity> findByStatus(ClaimStatus status);

	long countByStatus(ClaimStatus status);
}

package com.chubb.claims.exposure;

import java.util.Optional;

import com.chubb.claims.claim.Market;
import com.chubb.claims.claim.PolicyType;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MarketExposureRepository extends JpaRepository<MarketExposureEntity, Long> {

	Optional<MarketExposureEntity> findByMarketAndPolicyType(Market market, PolicyType policyType);
}

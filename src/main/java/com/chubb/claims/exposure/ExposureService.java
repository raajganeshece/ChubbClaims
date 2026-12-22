package com.chubb.claims.exposure;

import java.util.ArrayList;
import java.util.List;

import com.chubb.claims.claim.ClaimEntity;
import com.chubb.claims.claim.ClaimRepository;
import com.chubb.claims.claim.ClaimStatus;
import com.chubb.claims.claim.Market;
import com.chubb.claims.claim.PolicyType;
import com.chubb.claims.exposure.dto.ExposureSummary;
import com.chubb.claims.exposure.dto.MarketExposureView;
import com.chubb.claims.exposure.dto.PolicyExposureView;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ExposureService {

	private final MarketExposureRepository exposureRepository;
	private final ClaimRepository claimRepository;

	public ExposureService(MarketExposureRepository exposureRepository, ClaimRepository claimRepository) {
		this.exposureRepository = exposureRepository;
		this.claimRepository = claimRepository;
	}

	@Transactional(readOnly = true)
	public ExposureSummary summary() {
		List<ClaimEntity> claims = claimRepository.findAll();
		List<MarketExposureEntity> exposures = exposureRepository.findAll();
		List<MarketExposureView> markets = new ArrayList<>();
		for (Market market : Market.values()) {
			List<PolicyExposureView> policies = new ArrayList<>();
			for (PolicyType policyType : PolicyType.values()) {
				MarketExposureEntity exposure = exposures.stream()
						.filter(item -> item.getMarket() == market && item.getPolicyType() == policyType)
						.findFirst()
						.orElse(new MarketExposureEntity(market, policyType));
				policies.add(new PolicyExposureView(policyType, exposure.getOpenClaimsCount(),
						exposure.getReserveAmount(), exposure.getSettledAmount()));
			}
			markets.add(new MarketExposureView(market, policies,
					count(claims, market, ClaimStatus.SUBMITTED),
					count(claims, market, ClaimStatus.UNDER_REVIEW),
					count(claims, market, ClaimStatus.AWAITING_INFO)));
		}
		return new ExposureSummary(markets);
	}

	private long count(List<ClaimEntity> claims, Market market, ClaimStatus status) {
		return claims.stream()
				.filter(claim -> claim.getMarket() == market && claim.getStatus() == status)
				.count();
	}
}

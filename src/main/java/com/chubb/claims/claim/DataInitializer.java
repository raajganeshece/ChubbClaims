package com.chubb.claims.claim;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.chubb.claims.claim.dto.ClaimSubmitRequest;
import com.chubb.claims.exposure.MarketExposureEntity;
import com.chubb.claims.exposure.MarketExposureRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

	private final ClaimRepository claimRepository;
	private final MarketExposureRepository exposureRepository;
	private final ClaimService claimService;

	public DataInitializer(ClaimRepository claimRepository, MarketExposureRepository exposureRepository,
			ClaimService claimService) {
		this.claimRepository = claimRepository;
		this.exposureRepository = exposureRepository;
		this.claimService = claimService;
	}

	@Override
	public void run(String... args) {
		if (claimRepository.count() > 0) {
			return;
		}
		for (Market market : Market.values()) {
			for (PolicyType policyType : PolicyType.values()) {
				exposureRepository.save(new MarketExposureEntity(market, policyType));
			}
		}
		claimService.submitClaim(new ClaimSubmitRequest(Market.SG, PolicyType.MOTOR, "Lee Wei",
				"lee@example.com", LocalDate.of(2026, 12, 19), new BigDecimal("4200.00"),
				"Vehicle collision in Singapore"));
		claimService.submitClaim(new ClaimSubmitRequest(Market.MY, PolicyType.MOTOR, "Aiman Hakim",
				"aiman@example.com", LocalDate.of(2026, 12, 20), new BigDecimal("8500.00"),
				"Rear-end collision at Federal Highway junction"));
		claimService.submitClaim(new ClaimSubmitRequest(Market.MY, PolicyType.PROPERTY, "Nur Aina",
				"aina@example.com", LocalDate.of(2026, 12, 18), new BigDecimal("12000.00"),
				"Flood damage to a residential property"));
		claimService.submitClaim(new ClaimSubmitRequest(Market.HK, PolicyType.PROPERTY, "Chan Mei",
				"chan@example.com", LocalDate.of(2026, 12, 17), new BigDecimal("6500.00"),
				"Storm damage to a commercial unit"));
	}
}

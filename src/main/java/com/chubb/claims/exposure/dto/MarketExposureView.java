package com.chubb.claims.exposure.dto;

import java.util.List;

import com.chubb.claims.claim.Market;

public record MarketExposureView(
		Market market,
		List<PolicyExposureView> policies,
		long submittedCount,
		long inReviewCount,
		long awaitingInfoCount) {
}

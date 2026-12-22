package com.chubb.claims.exposure.dto;

import java.math.BigDecimal;

import com.chubb.claims.claim.PolicyType;

public record PolicyExposureView(
		PolicyType policyType,
		long openClaimsCount,
		BigDecimal reserveAmount,
		BigDecimal settledAmount) {
}

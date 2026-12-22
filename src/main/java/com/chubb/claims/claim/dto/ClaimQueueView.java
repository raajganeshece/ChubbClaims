package com.chubb.claims.claim.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.chubb.claims.claim.ClaimStatus;
import com.chubb.claims.claim.Market;
import com.chubb.claims.claim.PolicyType;

public record ClaimQueueView(
		String claimNumber,
		Market market,
		PolicyType policyType,
		String claimantName,
		LocalDate incidentDate,
		BigDecimal estimatedAmount,
		ClaimStatus status,
		String assignedOfficerId,
		long version) {
}

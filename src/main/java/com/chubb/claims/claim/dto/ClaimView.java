package com.chubb.claims.claim.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.chubb.claims.claim.ClaimStatus;
import com.chubb.claims.claim.Market;
import com.chubb.claims.claim.PolicyType;

public record ClaimView(
		String claimNumber,
		Market market,
		PolicyType policyType,
		String claimantName,
		String claimantEmail,
		LocalDate incidentDate,
		BigDecimal estimatedAmount,
		BigDecimal settledAmount,
		String description,
		ClaimStatus status,
		String assignedOfficerId,
		long version,
		List<TimelineView> timeline,
		List<InfoRequestView> pendingQuestions) {
}

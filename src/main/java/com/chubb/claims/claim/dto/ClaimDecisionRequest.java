package com.chubb.claims.claim.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ClaimDecisionRequest(
		@NotBlank String officerId,
		@NotNull Decision decision,
		@Positive BigDecimal settledAmount,
		String notes) {

	public enum Decision {
		SETTLE, REJECT
	}
}

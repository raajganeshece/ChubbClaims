package com.chubb.claims.claim.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.chubb.claims.claim.Market;
import com.chubb.claims.claim.PolicyType;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ClaimSubmitRequest(
		@NotNull Market market,
		@NotNull PolicyType policyType,
		@NotBlank String claimantName,
		@NotBlank @Email String claimantEmail,
		@NotNull LocalDate incidentDate,
		@NotNull @Positive BigDecimal estimatedAmount,
		@NotBlank String description) {
}

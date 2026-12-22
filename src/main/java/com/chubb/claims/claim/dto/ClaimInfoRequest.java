package com.chubb.claims.claim.dto;

import jakarta.validation.constraints.NotBlank;

public record ClaimInfoRequest(
		@NotBlank String officerId,
		@NotBlank String question) {
}

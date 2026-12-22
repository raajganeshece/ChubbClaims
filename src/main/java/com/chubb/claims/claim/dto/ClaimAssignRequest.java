package com.chubb.claims.claim.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

public record ClaimAssignRequest(
		@NotBlank String officerId,
		@PositiveOrZero long version) {
}

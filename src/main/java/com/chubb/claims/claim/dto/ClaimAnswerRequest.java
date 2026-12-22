package com.chubb.claims.claim.dto;

import jakarta.validation.constraints.NotBlank;

public record ClaimAnswerRequest(
		@NotBlank String response) {
}

package com.chubb.claims.claim.dto;

import java.time.Instant;

import com.chubb.claims.info.InfoRequestStatus;

public record InfoRequestView(
		Long id,
		String question,
		String response,
		InfoRequestStatus status,
		Instant createdAt) {
}

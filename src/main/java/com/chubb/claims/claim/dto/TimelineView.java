package com.chubb.claims.claim.dto;

import java.time.Instant;

public record TimelineView(
		String eventType,
		String actor,
		String detail,
		Instant createdAt) {
}

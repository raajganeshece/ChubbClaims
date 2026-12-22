package com.chubb.claims.claim;

public interface ClaimEventPublisher {

	void publish(String claimNumber, String eventType, String actor, String detail);
}

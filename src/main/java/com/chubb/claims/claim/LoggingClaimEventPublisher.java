package com.chubb.claims.claim;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class LoggingClaimEventPublisher implements ClaimEventPublisher {

	private static final Logger LOGGER = LoggerFactory.getLogger(LoggingClaimEventPublisher.class);

	@Override
	public void publish(String claimNumber, String eventType, String actor, String detail) {
		LOGGER.info("claimEvent claimNumber={} eventType={} actor={} detail={}", claimNumber, eventType, actor,
				detail);
	}
}

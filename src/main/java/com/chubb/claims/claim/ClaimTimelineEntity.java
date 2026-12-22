package com.chubb.claims.claim;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "claim_timeline")
public class ClaimTimelineEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "claim_id", nullable = false)
	private ClaimEntity claim;

	@Column(name = "event_type", nullable = false)
	private String eventType;

	@Column(nullable = false)
	private String actor;

	@Column(nullable = false, length = 2000)
	private String detail;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	protected ClaimTimelineEntity() {
	}

	public ClaimTimelineEntity(ClaimEntity claim, String eventType, String actor, String detail) {
		this.claim = claim;
		this.eventType = eventType;
		this.actor = actor;
		this.detail = detail;
		this.createdAt = Instant.now();
	}

	public Long getId() {
		return id;
	}

	public String getEventType() {
		return eventType;
	}

	public String getActor() {
		return actor;
	}

	public String getDetail() {
		return detail;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
}

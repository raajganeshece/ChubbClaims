package com.chubb.claims.info;

import java.time.Instant;

import com.chubb.claims.claim.ClaimEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "claim_info_requests")
public class InfoRequestEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "claim_id", nullable = false)
	private ClaimEntity claim;

	@Column(nullable = false, length = 2000)
	private String question;

	@Column(length = 4000)
	private String response;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private InfoRequestStatus status;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	protected InfoRequestEntity() {
	}

	public InfoRequestEntity(ClaimEntity claim, String question) {
		this.claim = claim;
		this.question = question;
		this.status = InfoRequestStatus.PENDING;
		this.createdAt = Instant.now();
	}

	public Long getId() {
		return id;
	}

	public String getQuestion() {
		return question;
	}

	public String getResponse() {
		return response;
	}

	public InfoRequestStatus getStatus() {
		return status;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public ClaimEntity getClaim() {
		return claim;
	}

	public void answer(String response) {
		this.response = response;
		this.status = InfoRequestStatus.ANSWERED;
	}
}

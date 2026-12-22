package com.chubb.claims.claim;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "claims")
public class ClaimEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "claim_number", nullable = false, unique = true)
	private String claimNumber;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private Market market;

	@Enumerated(EnumType.STRING)
	@Column(name = "policy_type", nullable = false)
	private PolicyType policyType;

	@Column(name = "claimant_name", nullable = false)
	private String claimantName;

	@Column(name = "claimant_email", nullable = false)
	private String claimantEmail;

	@Column(name = "incident_date", nullable = false)
	private LocalDate incidentDate;

	@Column(name = "estimated_amount", nullable = false)
	private BigDecimal estimatedAmount;

	@Column(name = "settled_amount")
	private BigDecimal settledAmount;

	@Column(nullable = false, length = 2000)
	private String description;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private ClaimStatus status;

	@Column(name = "assigned_officer_id")
	private String assignedOfficerId;

	@Version
	private long version;

	protected ClaimEntity() {
	}

	public ClaimEntity(String claimNumber, Market market, PolicyType policyType, String claimantName,
			String claimantEmail, LocalDate incidentDate, BigDecimal estimatedAmount, String description) {
		this.claimNumber = claimNumber;
		this.market = market;
		this.policyType = policyType;
		this.claimantName = claimantName;
		this.claimantEmail = claimantEmail;
		this.incidentDate = incidentDate;
		this.estimatedAmount = estimatedAmount;
		this.description = description;
		this.status = ClaimStatus.SUBMITTED;
	}

	public Long getId() {
		return id;
	}

	public String getClaimNumber() {
		return claimNumber;
	}

	public Market getMarket() {
		return market;
	}

	public PolicyType getPolicyType() {
		return policyType;
	}

	public String getClaimantName() {
		return claimantName;
	}

	public String getClaimantEmail() {
		return claimantEmail;
	}

	public LocalDate getIncidentDate() {
		return incidentDate;
	}

	public BigDecimal getEstimatedAmount() {
		return estimatedAmount;
	}

	public BigDecimal getSettledAmount() {
		return settledAmount;
	}

	public String getDescription() {
		return description;
	}

	public ClaimStatus getStatus() {
		return status;
	}

	public String getAssignedOfficerId() {
		return assignedOfficerId;
	}

	public long getVersion() {
		return version;
	}

	public void assign(String officerId) {
		this.assignedOfficerId = officerId;
		this.status = ClaimStatus.UNDER_REVIEW;
	}

	public void awaitInformation() {
		this.status = ClaimStatus.AWAITING_INFO;
	}

	public void returnToReview() {
		this.status = ClaimStatus.UNDER_REVIEW;
	}

	public void settle(BigDecimal amount) {
		this.settledAmount = amount;
		this.status = ClaimStatus.SETTLED;
	}

	public void reject() {
		this.status = ClaimStatus.REJECTED;
	}
}

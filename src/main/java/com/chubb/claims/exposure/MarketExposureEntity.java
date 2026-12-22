package com.chubb.claims.exposure;

import java.math.BigDecimal;

import com.chubb.claims.claim.Market;
import com.chubb.claims.claim.PolicyType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "market_exposure", uniqueConstraints = @UniqueConstraint(columnNames = { "market", "policy_type" }))
public class MarketExposureEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private Market market;

	@Enumerated(EnumType.STRING)
	@Column(name = "policy_type", nullable = false)
	private PolicyType policyType;

	@Column(name = "open_claims_count", nullable = false)
	private long openClaimsCount;

	@Column(name = "reserve_amount", nullable = false)
	private BigDecimal reserveAmount;

	@Column(name = "settled_amount", nullable = false)
	private BigDecimal settledAmount;

	protected MarketExposureEntity() {
	}

	public MarketExposureEntity(Market market, PolicyType policyType) {
		this.market = market;
		this.policyType = policyType;
		this.reserveAmount = BigDecimal.ZERO;
		this.settledAmount = BigDecimal.ZERO;
	}

	public Long getId() {
		return id;
	}

	public Market getMarket() {
		return market;
	}

	public PolicyType getPolicyType() {
		return policyType;
	}

	public long getOpenClaimsCount() {
		return openClaimsCount;
	}

	public BigDecimal getReserveAmount() {
		return reserveAmount;
	}

	public BigDecimal getSettledAmount() {
		return settledAmount;
	}

	public void addReserve(BigDecimal amount) {
		this.reserveAmount = this.reserveAmount.add(amount);
		this.openClaimsCount++;
	}

	public void settle(BigDecimal estimatedAmount, BigDecimal settledAmount) {
		this.reserveAmount = this.reserveAmount.subtract(estimatedAmount);
		this.settledAmount = this.settledAmount.add(settledAmount);
		this.openClaimsCount--;
	}

	public void reject(BigDecimal estimatedAmount) {
		this.reserveAmount = this.reserveAmount.subtract(estimatedAmount);
		this.openClaimsCount--;
	}
}

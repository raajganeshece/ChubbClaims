package com.chubb.claims.claim;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import com.chubb.claims.claim.dto.ClaimAnswerRequest;
import com.chubb.claims.claim.dto.ClaimAssignRequest;
import com.chubb.claims.claim.dto.ClaimDecisionRequest;
import com.chubb.claims.claim.dto.ClaimInfoRequest;
import com.chubb.claims.claim.dto.ClaimQueueView;
import com.chubb.claims.claim.dto.ClaimSubmitRequest;
import com.chubb.claims.claim.dto.ClaimView;
import com.chubb.claims.claim.dto.InfoRequestView;
import com.chubb.claims.claim.dto.TimelineView;
import com.chubb.claims.exposure.MarketExposureEntity;
import com.chubb.claims.exposure.MarketExposureRepository;
import com.chubb.claims.info.InfoRequestEntity;
import com.chubb.claims.info.InfoRequestRepository;
import com.chubb.claims.info.InfoRequestStatus;

import jakarta.persistence.OptimisticLockException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClaimService {

	private final ClaimRepository claimRepository;
	private final ClaimTimelineRepository timelineRepository;
	private final InfoRequestRepository infoRequestRepository;
	private final MarketExposureRepository exposureRepository;
	private final ClaimEventPublisher eventPublisher;

	public ClaimService(ClaimRepository claimRepository, ClaimTimelineRepository timelineRepository,
			InfoRequestRepository infoRequestRepository, MarketExposureRepository exposureRepository,
			ClaimEventPublisher eventPublisher) {
		this.claimRepository = claimRepository;
		this.timelineRepository = timelineRepository;
		this.infoRequestRepository = infoRequestRepository;
		this.exposureRepository = exposureRepository;
		this.eventPublisher = eventPublisher;
	}

	@Transactional
	public ClaimView submitClaim(ClaimSubmitRequest request) {
		String claimNumber = "CHB-" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase(Locale.ROOT);
		//CHB-3553D3D35E
		ClaimEntity claim = new ClaimEntity(claimNumber, request.market(), request.policyType(),
				request.claimantName(), request.claimantEmail(), request.incidentDate(), request.estimatedAmount(),
				request.description());
		claimRepository.save(claim);

		addTimeline(claim, "CLAIM_SUBMITTED", "CLAIMANT", "Claim submitted");
		exposure(claim.getMarket(), claim.getPolicyType()).addReserve(claim.getEstimatedAmount());
		exposureRepository.flush();
		eventPublisher.publish(claimNumber, "CLAIM_SUBMITTED", "CLAIMANT", "Claim submitted");
		//Future Kafka Integration
		return toClaimView(claim);
	}

	@Transactional(readOnly = true)
	public ClaimView trackClaim(String claimNumber) {
		ClaimEntity claim = findClaim(claimNumber);
		return toClaimView(claim);
	}

	@Transactional(readOnly = true)
	public List<ClaimQueueView> queue(Market market, ClaimStatus status, String assignedTo) {
		return claimRepository.findQueue(market, status, assignedTo).stream().map(this::toQueueView).toList();
	}

	@Transactional
	public ClaimView assign(String claimNumber, ClaimAssignRequest request) {
		ClaimEntity claim = findClaim(claimNumber);
		if (claim.getVersion() != request.version()) {
			throw new OptimisticLockException("Claim version is stale");
		}
		requireState(claim, ClaimStatus.SUBMITTED, "assign");
		claim.assign(request.officerId());
		addTimeline(claim, "CLAIM_ASSIGNED", request.officerId(), "Claim assigned");
		eventPublisher.publish(claimNumber, "CLAIM_ASSIGNED", request.officerId(), "Claim assigned");
		claimRepository.flush();
		return toClaimView(claim);
	}

	@Transactional
	public InfoRequestView requestInformation(String claimNumber, ClaimInfoRequest request) {
		ClaimEntity claim = findClaim(claimNumber);
		requireState(claim, ClaimStatus.UNDER_REVIEW, "request information");
		claim.awaitInformation();
		InfoRequestEntity infoRequest = infoRequestRepository.save(new InfoRequestEntity(claim, request.question()));
		addTimeline(claim, "INFO_REQUESTED", request.officerId(), request.question());
		eventPublisher.publish(claimNumber, "INFO_REQUESTED", request.officerId(), request.question());
		return toInfoView(infoRequest);
	}

	@Transactional
	public ClaimView answerInformation(String claimNumber, Long requestId, ClaimAnswerRequest request) {
		ClaimEntity claim = findClaim(claimNumber);
		InfoRequestEntity infoRequest = infoRequestRepository.findById(requestId)
				.orElseThrow(() -> new ClaimNotFoundException("Information request not found"));
		if (!infoRequest.getClaim().getId().equals(claim.getId())) {
			throw new ClaimConflictException("Information request does not belong to the claim");
		}
		if (infoRequest.getStatus() != InfoRequestStatus.PENDING) {
			throw new ClaimConflictException("Information request is no longer pending");
		}
		infoRequest.answer(request.response());
		if (!infoRequestRepository.existsByClaimIdAndStatus(claim.getId(), InfoRequestStatus.PENDING)) {
			claim.returnToReview();
		}
		addTimeline(claim, "INFO_PROVIDED", "CLAIMANT", request.response());
		eventPublisher.publish(claimNumber, "INFO_PROVIDED", "CLAIMANT", request.response());
		return toClaimView(claim);
	}

	@Transactional
	public ClaimView decide(String claimNumber, ClaimDecisionRequest request) {
		ClaimEntity claim = findClaim(claimNumber);
		requireState(claim, ClaimStatus.UNDER_REVIEW, "make a decision");
		MarketExposureEntity exposure = exposure(claim.getMarket(), claim.getPolicyType());
		if (request.decision() == ClaimDecisionRequest.Decision.SETTLE) {
			if (request.settledAmount() == null) {
				throw new BadRequestException("settledAmount is required for SETTLE");
			}
			claim.settle(request.settledAmount());
			exposure.settle(claim.getEstimatedAmount(), request.settledAmount());
			addTimeline(claim, "CLAIM_SETTLED", request.officerId(),
					request.notes() == null ? "Claim settled" : request.notes());
			eventPublisher.publish(claimNumber, "CLAIM_SETTLED", request.officerId(),
					request.notes() == null ? "Claim settled" : request.notes());
		} else {
			claim.reject();
			exposure.reject(claim.getEstimatedAmount());
			addTimeline(claim, "CLAIM_REJECTED", request.officerId(),
					request.notes() == null ? "Claim rejected" : request.notes());
			eventPublisher.publish(claimNumber, "CLAIM_REJECTED", request.officerId(),
					request.notes() == null ? "Claim rejected" : request.notes());
		}
		return toClaimView(claim);
	}

	private ClaimEntity findClaim(String claimNumber) {
		return claimRepository.findByClaimNumber(claimNumber)
				.orElseThrow(() -> new ClaimNotFoundException("Claim not found: " + claimNumber));
	}

	private void requireState(ClaimEntity claim, ClaimStatus expected, String action) {
		if (claim.getStatus() != expected) {
			throw new ClaimConflictException("Cannot " + action + " claim in " + claim.getStatus() + " state");
		}
	}

	private MarketExposureEntity exposure(Market market, PolicyType policyType) {
		return exposureRepository.findByMarketAndPolicyType(market, policyType)
				.orElseGet(() -> exposureRepository.save(new MarketExposureEntity(market, policyType)));
	}

	private void addTimeline(ClaimEntity claim, String eventType, String actor, String detail) {
		timelineRepository.save(new ClaimTimelineEntity(claim, eventType, actor, detail));
	}

	private ClaimView toClaimView(ClaimEntity claim) {
		List<TimelineView> timeline = timelineRepository.findByClaimIdOrderByCreatedAtAsc(claim.getId()).stream()
				.map(item -> new TimelineView(item.getEventType(), item.getActor(), item.getDetail(),
						item.getCreatedAt()))
				.toList();
		List<InfoRequestView> pending = infoRequestRepository
				.findByClaimIdAndStatusOrderByCreatedAtAsc(claim.getId(), InfoRequestStatus.PENDING).stream()
				.map(this::toInfoView)
				.toList();
		return new ClaimView(claim.getClaimNumber(), claim.getMarket(), claim.getPolicyType(),
				claim.getClaimantName(), claim.getClaimantEmail(), claim.getIncidentDate(),
				claim.getEstimatedAmount(), claim.getSettledAmount(), claim.getDescription(), claim.getStatus(),
				claim.getAssignedOfficerId(), claim.getVersion(), timeline, pending);
	}

	private ClaimQueueView toQueueView(ClaimEntity claim) {
		return new ClaimQueueView(claim.getClaimNumber(), claim.getMarket(), claim.getPolicyType(),
				claim.getClaimantName(), claim.getIncidentDate(), claim.getEstimatedAmount(), claim.getStatus(),
				claim.getAssignedOfficerId(), claim.getVersion());
	}

	private InfoRequestView toInfoView(InfoRequestEntity request) {
		return new InfoRequestView(request.getId(), request.getQuestion(), request.getResponse(),
				request.getStatus(), request.getCreatedAt());
	}
}

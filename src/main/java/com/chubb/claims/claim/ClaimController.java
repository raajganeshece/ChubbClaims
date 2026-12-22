package com.chubb.claims.claim;

import java.net.URI;
import java.util.List;

import com.chubb.claims.claim.dto.ClaimAnswerRequest;
import com.chubb.claims.claim.dto.ClaimAssignRequest;
import com.chubb.claims.claim.dto.ClaimDecisionRequest;
import com.chubb.claims.claim.dto.ClaimInfoRequest;
import com.chubb.claims.claim.dto.ClaimQueueView;
import com.chubb.claims.claim.dto.ClaimSubmitRequest;
import com.chubb.claims.claim.dto.ClaimView;
import com.chubb.claims.claim.dto.InfoRequestView;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/claims")
public class ClaimController {

	private final ClaimService claimService;

	public ClaimController(ClaimService claimService) {
		this.claimService = claimService;
	}

	@PostMapping
	public ResponseEntity<ClaimView> submit(@Valid @RequestBody ClaimSubmitRequest request) {
		ClaimView claim = claimService.submitClaim(request);
		return ResponseEntity.created(URI.create("/api/v1/claims/" + claim.claimNumber())).body(claim);
	}

	@GetMapping("/{claimNumber}")
	public ClaimView track(@PathVariable String claimNumber) {
		return claimService.trackClaim(claimNumber);
	}

	@GetMapping
	public List<ClaimQueueView> queue(@RequestParam(required = false) Market market,
			@RequestParam(required = false) ClaimStatus status,
			@RequestParam(required = false) String assignedTo) {
		return claimService.queue(market, status, assignedTo);
	}

	@PatchMapping("/{claimNumber}/assign")
	public ClaimView assign(@PathVariable String claimNumber, @Valid @RequestBody ClaimAssignRequest request) {
		return claimService.assign(claimNumber, request);
	}

	@PostMapping("/{claimNumber}/info-requests")
	public ResponseEntity<InfoRequestView> requestInformation(@PathVariable String claimNumber,
			@Valid @RequestBody ClaimInfoRequest request) {
		InfoRequestView infoRequest = claimService.requestInformation(claimNumber, request);
		return ResponseEntity.created(URI.create("/api/v1/claims/" + claimNumber + "/info-requests/"
				+ infoRequest.id())).body(infoRequest);
	}

	@PostMapping("/{claimNumber}/info-requests/{requestId}/answer")
	public ClaimView answer(@PathVariable String claimNumber, @PathVariable Long requestId,
			@Valid @RequestBody ClaimAnswerRequest request) {
		return claimService.answerInformation(claimNumber, requestId, request);
	}

	@PostMapping("/{claimNumber}/decision")
	public ClaimView decide(@PathVariable String claimNumber, @Valid @RequestBody ClaimDecisionRequest request) {
		return claimService.decide(claimNumber, request);
	}
}

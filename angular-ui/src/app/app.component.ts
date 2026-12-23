import { Component, OnInit } from '@angular/core';
import { ClaimsApiService } from './claims-api.service';
import {
  ClaimQueueView,
  ClaimStatus,
  ClaimSubmitRequest,
  ClaimView,
  ExposureSummary,
  Market
} from './models';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.scss']
})
export class AppComponent implements OnInit {
  title = 'Chubb Claims Operations';
  markets: Market[] = ['SG', 'MY', 'TH', 'ID', 'PH', 'HK'];
  statuses: ClaimStatus[] = ['SUBMITTED', 'UNDER_REVIEW', 'AWAITING_INFO', 'SETTLED', 'REJECTED'];

  claimForm: ClaimSubmitRequest = {
    market: 'MY',
    policyType: 'MOTOR',
    claimantName: '',
    claimantEmail: '',
    incidentDate: '',
    estimatedAmount: 0,
    description: ''
  };

  claimNumber = '';
  selectedClaim: ClaimView | null = null;
  queue: ClaimQueueView[] = [];
  exposure: ExposureSummary | null = null;
  queueMarket: Market | '' = '';
  queueStatus: ClaimStatus | '' = '';
  queueOfficer = '';
  officerId = 'officer-1';
  version = 0;
  question = '';
  requestId: number | null = null;
  answer = '';
  decision: 'SETTLE' | 'REJECT' = 'SETTLE';
  settledAmount: number | null = null;
  notes = '';
  message = '';
  error = '';
  loading = false;
  submittedClaimNumber = '';

  constructor(private readonly api: ClaimsApiService) {}

  ngOnInit(): void {
    this.loadQueue();
    this.loadExposure();
  }

  submitClaim(): void {
    this.clearFeedback();
    this.loading = true;
    this.api.submitClaim(this.claimForm).subscribe({
      next: claim => {
        this.selectedClaim = claim;
        this.claimNumber = claim.claimNumber;
        this.submittedClaimNumber = claim.claimNumber;
        this.version = claim.version;
        this.message = 'Claim submitted successfully.';
        this.loading = false;
        this.loadQueue();
        this.loadExposure();
      },
      error: error => this.handleError(error)
    });
  }

  copyClaimNumber(): void {
    if (!this.submittedClaimNumber) return;
    void navigator.clipboard.writeText(this.submittedClaimNumber);
    this.message = `Claim number ${this.submittedClaimNumber} copied.`;
  }

  trackClaim(): void {
    if (!this.claimNumber.trim()) {
      this.error = 'Enter a claim number.';
      return;
    }
    this.clearFeedback();
    this.loading = true;
    this.api.getClaim(this.claimNumber.trim()).subscribe({
      next: claim => {
        this.selectedClaim = claim;
        this.version = claim.version;
        this.message = `Claim ${claim.claimNumber} loaded.`;
        this.loading = false;
      },
      error: error => this.handleError(error)
    });
  }

  loadQueue(): void {
    const market = this.queueMarket || undefined;
    const status = this.queueStatus || undefined;
    this.api.getQueue(market, status, this.queueOfficer || undefined).subscribe({
      next: queue => this.queue = queue,
      error: error => this.handleError(error)
    });
  }

  selectClaim(claim: ClaimQueueView): void {
    this.claimNumber = claim.claimNumber;
    this.version = claim.version;
    this.trackClaim();
  }

  assignClaim(): void {
    if (!this.ensureClaimNumber()) return;
    this.runClaimAction(
      this.api.assign(this.claimNumber.trim(), this.officerId, this.version),
      'Claim assigned.'
    );
  }

  requestInfo(): void {
    if (!this.ensureClaimNumber()) return;
    this.clearFeedback();
    this.loading = true;
    this.api.requestInfo(this.claimNumber.trim(), this.officerId, this.question).subscribe({
      next: request => {
        this.requestId = request.id;
        this.refreshClaimState(`Information request ${request.id} created.`);
      },
      error: error => this.handleError(error)
    });
  }

  answerInfo(): void {
    if (!this.ensureClaimNumber()) return;
    if (this.requestId === null) {
      this.error = 'Enter an information request ID.';
      return;
    }
    this.runClaimAction(
      this.api.answerInfo(this.claimNumber.trim(), this.requestId, this.answer),
      'Information answered.'
    );
  }

  decideClaim(): void {
    if (!this.ensureClaimNumber()) return;
    this.runClaimAction(
      this.api.decide(
        this.claimNumber.trim(),
        this.officerId,
        this.decision,
        this.decision === 'SETTLE' ? this.settledAmount : null,
        this.notes
      ),
      `Claim ${this.decision === 'SETTLE' ? 'settled' : 'rejected'}.`
    );
  }

  loadExposure(): void {
    this.api.getExposure().subscribe({
      next: exposure => this.exposure = exposure,
      error: error => this.handleError(error)
    });
  }

  statusClass(status: ClaimStatus): string {
    return status.toLowerCase().replace('_', '-');
  }

  private runClaimAction(request: ReturnType<ClaimsApiService['assign']>, success: string): void {
    this.clearFeedback();
    this.loading = true;
    request.subscribe({
      next: claim => {
        this.selectedClaim = claim;
        this.version = claim.version;
        this.refreshClaimState(success);
      },
      error: error => this.handleError(error)
    });
  }

  private clearFeedback(): void {
    this.message = '';
    this.error = '';
  }

  private ensureClaimNumber(): boolean {
    if (!this.claimNumber.trim()) {
      this.error = 'Submit a claim or enter/load a claim number before using staff actions.';
      return false;
    }
    return true;
  }

  refreshClaimState(success: string): void {
    this.clearFeedback();
    this.loading = true;
    this.api.getClaim(this.claimNumber.trim()).subscribe({
      next: claim => {
        this.selectedClaim = claim;
        this.version = claim.version;
        this.message = success;
        this.loading = false;
        this.loadQueue();
        this.loadExposure();
      },
      error: error => this.handleError(error)
    });
  }

  private handleError(error: unknown): void {
    this.loading = false;
    const httpError = error as {
      error?: string | { detail?: string; title?: string; errors?: Record<string, string> };
      status?: number;
    };
    let problem: { detail?: string; title?: string; errors?: Record<string, string> } = {};
    if (typeof httpError.error === 'string') {
      try {
        problem = JSON.parse(httpError.error);
      } catch {
        problem = {};
      }
    } else if (httpError.error) {
      problem = httpError.error;
    }
    const detail = problem.detail;
    const validation = problem.errors;
    if (httpError.status === 404) {
      this.error = detail || 'Claim or information request not found. Check the claim number and request ID.';
      return;
    }
    this.error = validation
      ? Object.entries(validation).map(([field, text]) => `${field}: ${text}`).join('; ')
      : detail || `Request failed (${httpError.status || 'network error'}).`;
  }
}

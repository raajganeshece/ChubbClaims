export type Market = 'SG' | 'MY' | 'TH' | 'ID' | 'PH' | 'HK';
export type PolicyType = 'MOTOR' | 'PROPERTY';
export type ClaimStatus = 'SUBMITTED' | 'UNDER_REVIEW' | 'AWAITING_INFO' | 'SETTLED' | 'REJECTED';

export interface ClaimSubmitRequest {
  market: Market;
  policyType: PolicyType;
  claimantName: string;
  claimantEmail: string;
  incidentDate: string;
  estimatedAmount: number;
  description: string;
}

export interface TimelineView {
  eventType: string;
  actor: string;
  detail: string;
  createdAt: string;
}

export interface InfoRequestView {
  id: number;
  question: string;
  response: string | null;
  status: 'PENDING' | 'ANSWERED';
  createdAt: string;
}

export interface ClaimView {
  claimNumber: string;
  market: Market;
  policyType: PolicyType;
  claimantName: string;
  claimantEmail: string;
  incidentDate: string;
  estimatedAmount: number;
  settledAmount: number | null;
  description: string;
  status: ClaimStatus;
  assignedOfficerId: string | null;
  version: number;
  timeline: TimelineView[];
  pendingQuestions: InfoRequestView[];
}

export interface ClaimQueueView {
  claimNumber: string;
  market: Market;
  policyType: PolicyType;
  claimantName: string;
  incidentDate: string;
  estimatedAmount: number;
  status: ClaimStatus;
  assignedOfficerId: string | null;
  version: number;
}

export interface PolicyExposureView {
  policyType: PolicyType;
  openClaimsCount: number;
  reserveAmount: number;
  settledAmount: number;
}

export interface MarketExposureView {
  market: Market;
  policies: PolicyExposureView[];
  submittedCount: number;
  inReviewCount: number;
  awaitingInfoCount: number;
}

export interface ExposureSummary {
  markets: MarketExposureView[];
}

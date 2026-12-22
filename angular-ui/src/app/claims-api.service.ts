import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import {
  ClaimQueueView,
  ClaimSubmitRequest,
  ClaimView,
  ExposureSummary,
  InfoRequestView,
  Market,
  ClaimStatus
} from './models';

@Injectable({ providedIn: 'root' })
export class ClaimsApiService {
  private readonly baseUrl = '/api/v1';

  constructor(private readonly http: HttpClient) {}

  submitClaim(request: ClaimSubmitRequest): Observable<ClaimView> {
    return this.http.post<ClaimView>(`${this.baseUrl}/claims`, request);
  }

  getClaim(claimNumber: string): Observable<ClaimView> {
    return this.http.get<ClaimView>(`${this.baseUrl}/claims/${claimNumber}`);
  }

  getQueue(market?: Market, status?: ClaimStatus, assignedTo?: string): Observable<ClaimQueueView[]> {
    let params = new HttpParams();
    if (market) params = params.set('market', market);
    if (status) params = params.set('status', status);
    if (assignedTo) params = params.set('assignedTo', assignedTo);
    return this.http.get<ClaimQueueView[]>(`${this.baseUrl}/claims`, { params });
  }

  assign(claimNumber: string, officerId: string, version: number): Observable<ClaimView> {
    return this.http.patch<ClaimView>(`${this.baseUrl}/claims/${claimNumber}/assign`, {
      officerId,
      version
    });
  }

  requestInfo(claimNumber: string, officerId: string, question: string): Observable<InfoRequestView> {
    return this.http.post<InfoRequestView>(
      `${this.baseUrl}/claims/${claimNumber}/info-requests`,
      { officerId, question }
    );
  }

  answerInfo(claimNumber: string, requestId: number, response: string): Observable<ClaimView> {
    return this.http.post<ClaimView>(
      `${this.baseUrl}/claims/${claimNumber}/info-requests/${requestId}/answer`,
      { response }
    );
  }

  decide(
    claimNumber: string,
    officerId: string,
    decision: 'SETTLE' | 'REJECT',
    settledAmount: number | null,
    notes: string
  ): Observable<ClaimView> {
    return this.http.post<ClaimView>(`${this.baseUrl}/claims/${claimNumber}/decision`, {
      officerId,
      decision,
      settledAmount,
      notes
    });
  }

  getExposure(): Observable<ExposureSummary> {
    return this.http.get<ExposureSummary>(`${this.baseUrl}/exposure/summary`);
  }
}

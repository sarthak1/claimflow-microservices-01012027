import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

export interface Policy {
  policyNumber: string;
  holderName: string;
  type: 'HEALTH' | 'MOTOR' | 'HOME';
  status: 'ACTIVE' | 'LAPSED';
  sumInsured: number;
  remainingCover: number;
}

export interface Claim {
  id: string;
  policyNumber: string;
  description: string;
  amount: number;
  status: 'SUBMITTED' | 'APPROVED' | 'REJECTED';
  rejectionReason: string | null;
  submittedAt: string;
  decidedAt: string | null;
}

export interface NewClaim {
  policyNumber: string;
  description: string;
  amount: number;
}

@Injectable({ providedIn: 'root' })
export class ClaimsApi {
  private readonly http = inject(HttpClient);

  policies(): Observable<Policy[]> {
    return this.http.get<Policy[]>('/api/policies');
  }

  claims(): Observable<Claim[]> {
    return this.http.get<Claim[]>('/api/claims');
  }

  submit(claim: NewClaim): Observable<Claim> {
    return this.http.post<Claim>('/api/claims', claim);
  }

  approve(id: string): Observable<Claim> {
    return this.http.post<Claim>(`/api/claims/${id}/approve`, null);
  }

  reject(id: string, reason: string): Observable<Claim> {
    return this.http.post<Claim>(`/api/claims/${id}/reject`, { reason });
  }
}

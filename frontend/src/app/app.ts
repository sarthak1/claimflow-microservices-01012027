import { CurrencyPipe, DatePipe, TitleCasePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Observable } from 'rxjs';
import { Claim, ClaimsApi, Policy } from './claims-api';

@Component({
  imports: [CurrencyPipe, DatePipe, ReactiveFormsModule, TitleCasePipe],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {
  private readonly api = inject(ClaimsApi);

  protected readonly policies = signal<Policy[]>([]);
  protected readonly claims = signal<Claim[]>([]);
  protected readonly error = signal('');
  protected readonly busy = signal(false);
  protected readonly rejectingId = signal('');

  protected readonly activePolicies = computed(() =>
    this.policies().filter((policy) => policy.status === 'ACTIVE'),
  );
  protected readonly waiting = computed(
    () => this.claims().filter((claim) => claim.status === 'SUBMITTED').length,
  );

  protected readonly form = new FormGroup({
    policyNumber: new FormControl('', { nonNullable: true, validators: Validators.required }),
    description: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.maxLength(255)],
    }),
    amount: new FormControl<number | null>(null, [Validators.required, Validators.min(0.01)]),
  });
  protected readonly reason = new FormControl('', {
    nonNullable: true,
    validators: [Validators.required, Validators.maxLength(255)],
  });

  constructor() {
    this.loadPolicies();
    this.loadClaims();
  }

  protected submit(): void {
    const { policyNumber, description, amount } = this.form.getRawValue();
    if (this.form.invalid || amount === null) {
      this.form.markAllAsTouched();
      return;
    }
    this.run(this.api.submit({ policyNumber, description, amount }), () => this.form.reset());
  }

  protected approve(claim: Claim): void {
    this.run(this.api.approve(claim.id), () => {
      // policy-service updates the cover when the Kafka event arrives, a moment after this response.
      setTimeout(() => this.loadPolicies(), 1000);
    });
  }

  protected startRejecting(claim: Claim): void {
    this.reason.reset();
    this.rejectingId.set(claim.id);
  }

  protected reject(claim: Claim): void {
    if (this.reason.invalid) {
      return;
    }
    this.run(this.api.reject(claim.id, this.reason.value), () => this.rejectingId.set(''));
  }

  protected coverLeft(policy: Policy): number {
    return (policy.remainingCover / policy.sumInsured) * 100;
  }

  private run(request: Observable<Claim>, done: () => void): void {
    this.busy.set(true);
    this.error.set('');
    request.subscribe({
      next: () => {
        this.busy.set(false);
        done();
        this.loadClaims();
      },
      error: (response: HttpErrorResponse) => {
        this.busy.set(false);
        this.fail(response);
      },
    });
  }

  private loadPolicies(): void {
    this.api.policies().subscribe({
      next: (policies) => this.policies.set(policies),
      error: (response: HttpErrorResponse) => this.fail(response),
    });
  }

  private loadClaims(): void {
    this.api.claims().subscribe({
      next: (claims) => this.claims.set(claims),
      error: (response: HttpErrorResponse) => this.fail(response),
    });
  }

  private fail(response: HttpErrorResponse): void {
    this.error.set(
      response.error?.detail ?? 'The server did not respond. Check that it is running.',
    );
  }
}

import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { App } from './app';
import { Claim, Policy } from './claims-api';

const policies: Policy[] = [
  {
    policyNumber: 'POL-1001',
    holderName: 'Asha Demo',
    type: 'HEALTH',
    status: 'ACTIVE',
    sumInsured: 500000,
    remainingCover: 250000,
  },
  {
    policyNumber: 'POL-1003',
    holderName: 'Meera Demo',
    type: 'HOME',
    status: 'LAPSED',
    sumInsured: 900000,
    remainingCover: 900000,
  },
];

const claim: Claim = {
  id: 'c1',
  policyNumber: 'POL-1001',
  description: 'Hospital bill',
  amount: 20000,
  status: 'SUBMITTED',
  rejectionReason: null,
  submittedAt: '2027-01-01T06:00:00Z',
  decidedAt: null,
};

describe('App', () => {
  let fixture: ComponentFixture<App>;
  let http: HttpTestingController;
  let page: HTMLElement;

  beforeEach(async () => {
    TestBed.configureTestingModule({
      imports: [App],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    fixture = TestBed.createComponent(App);
    http = TestBed.inject(HttpTestingController);
    page = fixture.nativeElement;
    http.expectOne('/api/policies').flush(policies);
    http.expectOne('/api/claims').flush([claim]);
    await fixture.whenStable();
  });

  function button(text: string): HTMLButtonElement {
    const match = [...page.querySelectorAll('button')].find((b) => b.textContent?.trim() === text);
    if (!match) {
      throw new Error(`No button "${text}"`);
    }
    return match;
  }

  it('offers only active policies for a new claim', () => {
    const options = [...page.querySelectorAll('option:not([disabled])')].map((o) => o.textContent);

    expect(options.length).toBe(1);
    expect(options[0]).toContain('POL-1001');
  });

  it('shows the decision after approving', async () => {
    button('Approve').click();
    http.expectOne('/api/claims/c1/approve').flush({ ...claim, status: 'APPROVED' });
    http.expectOne('/api/claims').flush([{ ...claim, status: 'APPROVED' }]);
    await fixture.whenStable();

    expect(page.querySelector('.status')?.textContent).toContain('Approved');
  });

  it('shows why the server refused', async () => {
    button('Approve').click();
    http
      .expectOne('/api/claims/c1/approve')
      .flush(
        { detail: 'Policy POL-1001 has only 100.00 cover left' },
        { status: 422, statusText: 'Unprocessable Content' },
      );
    await fixture.whenStable();

    expect(page.querySelector('[role=alert]')?.textContent).toContain('only 100.00 cover left');
  });
});

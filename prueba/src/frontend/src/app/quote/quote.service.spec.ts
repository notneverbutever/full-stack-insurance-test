import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { firstValueFrom } from 'rxjs';
import { QuoteService } from './quote.service';
import { WORKSHOP_QUOTE } from './quote.fixtures';

describe('QuoteService', () => {
  let service: QuoteService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    service = TestBed.inject(QuoteService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('creates a quote with POST /api/quotes', async () => {
    const request = {
      businessName: 'Taller Ruiz',
      businessType: 'WORKSHOP' as const,
      insuredValue: '600000.00',
      startDate: '2027-03-15',
      createdBy: 'Ana López',
    };
    const result = firstValueFrom(service.create(request));
    const req = http.expectOne('/api/quotes');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(request);
    req.flush(WORKSHOP_QUOTE);
    expect(await result).toEqual(WORKSHOP_QUOTE);
  });

  it('lists quotes with GET /api/quotes?filter=&page=', async () => {
    const result = firstValueFrom(service.list(2));
    const req = http.expectOne('/api/quotes?filter=all&page=2');
    expect(req.request.method).toBe('GET');
    req.flush({ items: [], page: 2, size: 10, totalItems: 23, totalPages: 3 });
    expect((await result).totalItems).toBe(23);
  });

  it('asks for quotes needing review', () => {
    service.list(0, 'needs-review').subscribe();
    http.expectOne('/api/quotes?filter=needs-review&page=0').flush({ items: [], page: 0, size: 10, totalItems: 0, totalPages: 0 });
  });

  it('opens a quote with GET /api/quotes/{id}', async () => {
    const result = firstValueFrom(service.get(42));
    const req = http.expectOne('/api/quotes/42');
    expect(req.request.method).toBe('GET');
    req.flush(WORKSHOP_QUOTE);
    expect((await result).annualPremium).toBe('2970.00');
  });
});

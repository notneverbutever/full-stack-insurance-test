import { TestBed } from '@angular/core/testing';
import { HttpErrorResponse } from '@angular/common/http';
import { provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';
import { vi } from 'vitest';
import { QuoteDetail } from './quote-detail';
import { QuoteService } from './quote.service';
import { RETAIL_QUOTE, WORKSHOP_QUOTE } from './quote.fixtures';

describe('QuoteDetail', () => {
  const get = vi.fn();

  beforeEach(async () => {
    get.mockReset();
    await TestBed.configureTestingModule({
      imports: [QuoteDetail],
      providers: [provideRouter([]), { provide: QuoteService, useValue: { get } }],
    }).compileComponents();
  });

  async function render(id = '42') {
    const fixture = TestBed.createComponent(QuoteDetail);
    fixture.componentRef.setInput('id', id);
    await fixture.whenStable();
    return fixture.nativeElement as HTMLElement;
  }

  it('shows the premium, term and last valid date', async () => {
    get.mockReturnValue(of(WORKSHOP_QUOTE));
    const page = await render();

    expect(get).toHaveBeenCalledWith(42);
    expect(page.querySelector('h1')?.textContent).toContain('Taller Ruiz');
    expect(page.querySelector('.premium .amount')?.textContent).toContain('€2,970.00');
    const text = page.textContent ?? '';
    expect(text).toContain('Workshop');
    expect(text).toContain('€600,000.00');
    expect(text).toContain('15 Mar 2027 – 14 Mar 2028');
    expect(text).toContain('8 Apr 2027');
    expect(text).toContain('10 Mar 2027 by Ana López');
    expect(page.querySelector('.state')?.textContent).toContain('Open');
  });

  it('S1.6: marks a quote that needs review and gives the reason with the limit', async () => {
    get.mockReturnValue(of(WORKSHOP_QUOTE));
    const page = await render();

    expect(page.querySelector('.review-mark')?.textContent?.trim()).toBe('Needs review');
    expect(page.querySelector('.review-reason')?.textContent).toContain(
      'Insured value above 500,000.00 — must be approved by an agent other than its creator',
    );
  });

  it('says no review is needed at the limit, with no reason box', async () => {
    get.mockReturnValue(of(RETAIL_QUOTE));
    const page = await render('43');

    expect(page.querySelector('.review-mark')?.textContent?.trim()).toBe('No review needed');
    expect(page.querySelector('.review-reason')).toBeNull();
  });

  it('shows the saved reason as given, so an older limit stays visible (D21)', async () => {
    get.mockReturnValue(
      of({
        ...WORKSHOP_QUOTE,
        review: {
          status: 'NEEDS_REVIEW',
          limit: '750000.00',
          reason: 'Insured value above 750,000.00 — must be approved by an agent other than its creator',
          decision: null,
        },
      }),
    );
    const page = await render();
    expect(page.querySelector('.review-reason')?.textContent).toContain('above 750,000.00');
  });

  it('shows the refusal when the quote does not exist', async () => {
    get.mockReturnValue(
      throwError(
        () =>
          new HttpErrorResponse({
            status: 404,
            error: { code: 'QUOTE_NOT_FOUND', detail: 'Quote 9 does not exist.' },
          }),
      ),
    );
    const page = await render('9');
    expect(page.querySelector('[role=alert]')?.textContent).toContain('Quote 9 does not exist.');
  });
});

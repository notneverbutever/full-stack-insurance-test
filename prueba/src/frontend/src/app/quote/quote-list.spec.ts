import { TestBed } from '@angular/core/testing';
import { HttpErrorResponse } from '@angular/common/http';
import { provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';
import { vi } from 'vitest';
import { Page } from '../shared/page';
import { QuoteList } from './quote-list';
import { QuoteSummary } from './quote.model';
import { QuoteService } from './quote.service';

function row(id: number, overrides: Partial<QuoteSummary> = {}): QuoteSummary {
  return {
    id,
    businessName: `Business ${id}`,
    businessType: 'OFFICE',
    createdOn: '2027-03-10',
    lastValidDate: '2027-04-08',
    annualPremium: '150.00',
    reviewStatus: 'NOT_REQUIRED',
    state: 'OPEN',
    ...overrides,
  };
}

function page(items: QuoteSummary[], n: number, totalItems: number): Page<QuoteSummary> {
  return { items, page: n, size: 10, totalItems, totalPages: Math.ceil(totalItems / 10) };
}

describe('QuoteList', () => {
  const list = vi.fn();

  beforeEach(async () => {
    list.mockReset();
    await TestBed.configureTestingModule({
      imports: [QuoteList],
      providers: [provideRouter([]), { provide: QuoteService, useValue: { list } }],
    }).compileComponents();
  });

  async function render(pageParam?: string, filterParam?: string) {
    const fixture = TestBed.createComponent(QuoteList);
    if (pageParam !== undefined) {
      fixture.componentRef.setInput('page', pageParam);
    }
    if (filterParam !== undefined) {
      fixture.componentRef.setInput('filter', filterParam);
    }
    await fixture.whenStable();
    return fixture.nativeElement as HTMLElement;
  }

  it('shows each quote with its details, review status and state (S1.4 AC1)', async () => {
    list.mockReturnValue(
      of(
        page(
          [
            row(42, {
              businessName: 'Taller Ruiz',
              businessType: 'WORKSHOP',
              annualPremium: '2970.00',
              reviewStatus: 'NEEDS_REVIEW',
            }),
            row(7, { createdOn: '2027-02-08', lastValidDate: '2027-03-09', state: 'EXPIRED' }),
          ],
          0,
          2,
        ),
      ),
    );
    const pageEl = await render();

    const headers = Array.from(pageEl.querySelectorAll('th')).map((th) => th.textContent?.trim());
    expect(headers).toEqual(['Business', 'Created', 'Valid until', 'Annual premium', 'Review', 'State']);
    const cells = (r: number) =>
      Array.from(pageEl.querySelectorAll('tbody tr')[r].querySelectorAll('td')).map((td) =>
        td.textContent?.replace(/\s+/g, ' ').trim(),
      );
    const first = pageEl.querySelectorAll('tbody tr')[0];
    expect(first.querySelector('td a')?.textContent?.trim()).toBe('Taller Ruiz');
    expect(first.querySelector('td .type')?.textContent?.trim()).toBe('Workshop');
    expect(cells(0).slice(1)).toEqual([
      '10 Mar 2027',
      '8 Apr 2027',
      '€2,970.00',
      'Needs review',
      'Open',
    ]);
    expect(cells(1).slice(1)).toEqual(['8 Feb 2027', '9 Mar 2027', '€150.00', 'No review needed', 'Expired']);
  });

  it('each business name opens its quote (S1.4 AC4)', async () => {
    list.mockReturnValue(of(page([row(42)], 0, 1)));
    const pageEl = await render();
    expect(pageEl.querySelector('tbody a')?.getAttribute('href')).toBe('/quotes/42');
  });

  it('asks the API for the first page by default', async () => {
    list.mockReturnValue(of(page([row(1)], 0, 1)));
    await render();
    expect(list).toHaveBeenCalledWith(0, 'all');
  });

  it('asks for the page in the address, one-based for people, zero-based for the API (S1.4 AC3)', async () => {
    list.mockReturnValue(of(page([row(21), row(22), row(23)], 2, 23)));
    const pageEl = await render('3');
    expect(list).toHaveBeenCalledWith(2, 'all');
    expect(pageEl.querySelector('.pager')?.textContent).toContain('Page 3 of 3 · 23 quotes');
  });

  it('offers Next but not Previous on the first page, and the reverse on the last', async () => {
    list.mockReturnValue(of(page([row(1)], 0, 23)));
    let pageEl = await render('1');
    let links = Array.from(pageEl.querySelectorAll('.pager a')).map((a) => [a.textContent?.trim(), a.getAttribute('href')]);
    expect(links).toEqual([['Next →', '/?page=2']]);

    TestBed.resetTestingModule();
    await TestBed.configureTestingModule({
      imports: [QuoteList],
      providers: [provideRouter([]), { provide: QuoteService, useValue: { list } }],
    }).compileComponents();
    list.mockReturnValue(of(page([row(1)], 2, 23)));
    pageEl = await render('3');
    links = Array.from(pageEl.querySelectorAll('.pager a')).map((a) => [a.textContent?.trim(), a.getAttribute('href')]);
    expect(links).toEqual([['← Previous', '/?page=2']]);
  });

  it('treats a page that is not a positive number as page 1', async () => {
    list.mockReturnValue(of(page([row(1)], 0, 1)));
    await render('abc');
    expect(list).toHaveBeenCalledWith(0, 'all');
  });

  it('invites the agent to create a quote when there are none', async () => {
    list.mockReturnValue(of(page([], 0, 0)));
    const pageEl = await render();
    expect(pageEl.querySelector('table')).toBeNull();
    expect(pageEl.textContent).toContain('No quotes yet.');
  });

  it('shows a message when the list cannot be loaded', async () => {
    list.mockReturnValue(throwError(() => new HttpErrorResponse({ status: 0 })));
    const pageEl = await render();
    expect(pageEl.querySelector('[role=alert]')?.textContent).toContain('cannot be reached');
  });

  // ---- T1.8: "Needs review" filter (S1.4 AC2) ----

  it('offers All quotes and Needs review, with All selected by default', async () => {
    list.mockReturnValue(of(page([row(1)], 0, 1)));
    const pageEl = await render();
    const filters = Array.from(pageEl.querySelectorAll('.filters a')).map((a) => [
      a.textContent?.trim(),
      a.getAttribute('href'),
      a.classList.contains('active'),
    ]);
    expect(filters).toEqual([
      ['All quotes', '/', true],
      ['Needs review', '/?filter=needs-review', false],
    ]);
  });

  it('asks the API for quotes needing review when the filter is in the address', async () => {
    list.mockReturnValue(of(page([row(42, { reviewStatus: 'NEEDS_REVIEW' })], 0, 1)));
    const pageEl = await render(undefined, 'needs-review');
    expect(list).toHaveBeenCalledWith(0, 'needs-review');
    expect(pageEl.querySelector('.filters a.active')?.textContent?.trim()).toBe('Needs review');
    expect(pageEl.querySelector('.filters a.active')?.getAttribute('aria-current')).toBe('page');
    expect(pageEl.querySelector('tbody .review-mark')?.textContent?.trim()).toBe('Needs review');
  });

  it('combines the filter with the page', async () => {
    list.mockReturnValue(of(page([row(1)], 1, 15)));
    await render('2', 'needs-review');
    expect(list).toHaveBeenCalledWith(1, 'needs-review');
  });

  it('ignores an unknown filter and lists all quotes', async () => {
    list.mockReturnValue(of(page([row(1)], 0, 1)));
    await render(undefined, 'expired');
    expect(list).toHaveBeenCalledWith(0, 'all');
  });

  it('says so when no quote is waiting for review', async () => {
    list.mockReturnValue(of(page([], 0, 0)));
    const pageEl = await render(undefined, 'needs-review');
    expect(pageEl.textContent).toContain('No quotes are waiting for review.');
    expect(pageEl.textContent).not.toContain('No quotes yet.');
  });
});

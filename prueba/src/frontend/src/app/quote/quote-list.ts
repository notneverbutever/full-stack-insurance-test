import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, computed, inject, input } from '@angular/core';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { catchError, map, of, startWith, switchMap } from 'rxjs';
import { Page } from '../shared/page';
import { problemMessage } from '../shared/problem';
import {
  QUOTE_STATE_LABELS,
  QuoteFilter,
  QuoteSummary,
  REVIEW_STATUS_LABELS,
  businessTypeLabel,
} from './quote.model';
import { QuoteService } from './quote.service';

type ListState =
  | { kind: 'loading' }
  | { kind: 'loaded'; page: Page<QuoteSummary> }
  | { kind: 'error'; message: string };

/** Quote list (S1.4): 10 per page, newest first, optional "Needs review" filter; each row opens its quote. */
@Component({
  selector: 'app-quote-list',
  imports: [CurrencyPipe, DatePipe, RouterLink],
  templateUrl: './quote-list.html',
  styleUrl: './quote-list.css',
})
export class QuoteList {
  private readonly quotes = inject(QuoteService);

  /** Query parameter ?page=, one-based for people; the API is zero-based. */
  readonly pageParam = input<string | undefined>(undefined, { alias: 'page' });

  /** Query parameter ?filter=needs-review (S1.4 AC2); anything else lists all quotes. */
  readonly filterParam = input<string | undefined>(undefined, { alias: 'filter' });

  protected readonly pageNumber = computed(() => {
    const n = Number(this.pageParam());
    return Number.isInteger(n) && n >= 1 ? n : 1;
  });

  protected readonly filter = computed<QuoteFilter>(() =>
    this.filterParam() === 'needs-review' ? 'needs-review' : 'all',
  );

  private readonly query = computed(() => ({ page: this.pageNumber(), filter: this.filter() }));

  protected readonly state = toSignal(
    toObservable(this.query).pipe(
      switchMap(({ page: n, filter }) =>
        this.quotes.list(n - 1, filter).pipe(
          map((page): ListState => ({ kind: 'loaded', page })),
          catchError((err: unknown) =>
            of<ListState>({ kind: 'error', message: problemMessage(err) }),
          ),
          startWith<ListState>({ kind: 'loading' }),
        ),
      ),
    ),
    { initialValue: { kind: 'loading' } as ListState },
  );

  protected readonly typeLabel = businessTypeLabel;
  protected readonly stateLabels = QUOTE_STATE_LABELS;
  protected readonly reviewLabels = REVIEW_STATUS_LABELS;
}

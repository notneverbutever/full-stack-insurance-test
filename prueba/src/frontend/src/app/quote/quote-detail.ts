import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, inject, input, signal, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { problemMessage } from '../shared/problem';
import { QUOTE_STATE_LABELS, Quote, REVIEW_STATUS_LABELS, businessTypeLabel } from './quote.model';
import { QuoteService } from './quote.service';

/** Quote detail (S1.2 AC1, AC7, AC8): premium, term and last valid date; review mark and reason (S1.6). */
@Component({
  selector: 'app-quote-detail',
  imports: [CurrencyPipe, DatePipe, RouterLink],
  templateUrl: './quote-detail.html',
  styleUrl: './quote-detail.css',
})
export class QuoteDetail implements OnInit {
  private readonly quotes = inject(QuoteService);

  /** Route parameter :id (component input binding). */
  readonly id = input.required<string>();

  protected readonly quote = signal<Quote | null>(null);
  protected readonly error = signal<string | null>(null);
  protected readonly typeLabel = businessTypeLabel;
  protected readonly stateLabels = QUOTE_STATE_LABELS;
  protected readonly reviewLabels = REVIEW_STATUS_LABELS;

  ngOnInit(): void {
    this.quotes.get(Number(this.id())).subscribe({
      next: (quote) => this.quote.set(quote),
      error: (err: unknown) => this.error.set(problemMessage(err)),
    });
  }
}

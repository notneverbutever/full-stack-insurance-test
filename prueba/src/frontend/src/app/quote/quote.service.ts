import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Page } from '../shared/page';
import { CreateQuoteRequest, Quote, QuoteFilter, QuoteSummary } from './quote.model';

@Injectable({ providedIn: 'root' })
export class QuoteService {
  private readonly http = inject(HttpClient);

  create(request: CreateQuoteRequest): Observable<Quote> {
    return this.http.post<Quote>('/api/quotes', request);
  }

  /** `page` is zero-based, as in the API. */
  list(page: number, filter: QuoteFilter = 'all'): Observable<Page<QuoteSummary>> {
    return this.http.get<Page<QuoteSummary>>('/api/quotes', {
      params: new HttpParams().set('filter', filter).set('page', page),
    });
  }

  get(id: number): Observable<Quote> {
    return this.http.get<Quote>(`/api/quotes/${id}`);
  }
}

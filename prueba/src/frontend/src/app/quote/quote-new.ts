import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { problemMessage } from '../shared/problem';
import { BUSINESS_TYPES, BusinessType, CreateQuoteRequest } from './quote.model';
import { QuoteService } from './quote.service';

/** New quote form (S1.2). Refusals under each field arrive with T1.4. */
@Component({
  selector: 'app-quote-new',
  imports: [ReactiveFormsModule],
  templateUrl: './quote-new.html',
  styleUrl: './quote-form.css',
})
export class QuoteNew {
  private readonly quotes = inject(QuoteService);
  private readonly router = inject(Router);

  protected readonly businessTypes = BUSINESS_TYPES;
  protected readonly submitting = signal(false);
  protected readonly error = signal<string | null>(null);

  protected readonly form = inject(FormBuilder).nonNullable.group({
    businessName: '',
    businessType: '' as BusinessType | '',
    insuredValue: '',
    startDate: '',
    createdBy: '',
  });

  protected submit(): void {
    if (this.submitting()) {
      return;
    }
    const value = this.form.getRawValue();
    const request: CreateQuoteRequest = {
      ...value,
      businessType: value.businessType || null,
      insuredValue: value.insuredValue.trim(),
    };
    this.submitting.set(true);
    this.error.set(null);
    this.quotes.create(request).subscribe({
      next: (quote) => this.router.navigate(['/quotes', quote.id]),
      error: (err: unknown) => {
        this.error.set(problemMessage(err));
        this.submitting.set(false);
      },
    });
  }
}

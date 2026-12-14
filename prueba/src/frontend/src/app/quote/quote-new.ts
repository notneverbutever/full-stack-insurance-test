import { Component, inject, signal } from '@angular/core';
import { NgTemplateOutlet } from '@angular/common';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { FormErrors } from '../shared/form-errors';
import { BUSINESS_TYPES, BusinessType, CreateQuoteRequest } from './quote.model';
import { QuoteService } from './quote.service';

/** New quote form (S1.2). Every refusal shows under its field or at the top (S1.3). */
@Component({
  selector: 'app-quote-new',
  imports: [ReactiveFormsModule, NgTemplateOutlet],
  templateUrl: './quote-new.html',
  styleUrl: './quote-form.css',
})
export class QuoteNew {
  private readonly quotes = inject(QuoteService);
  private readonly router = inject(Router);

  protected readonly businessTypes = BUSINESS_TYPES;
  protected readonly submitting = signal(false);

  protected readonly form = inject(FormBuilder).nonNullable.group({
    businessName: '',
    businessType: '' as BusinessType | '',
    insuredValue: '',
    startDate: '',
    createdBy: '',
  });

  protected readonly errors = new FormErrors(this.form);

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
    this.errors.clear();
    this.quotes.create(request).subscribe({
      next: (quote) => this.router.navigate(['/quotes', quote.id]),
      error: (err: unknown) => {
        this.errors.apply(err);
        this.submitting.set(false);
      },
    });
  }
}

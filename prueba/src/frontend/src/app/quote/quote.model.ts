/** Types from the API contract (especificacion/api-contract.html §5). Amounts are 2-decimal strings. */

export type BusinessType = 'OFFICE' | 'RETAIL_SHOP' | 'RESTAURANT' | 'WORKSHOP';

export const BUSINESS_TYPES: ReadonlyArray<{ value: BusinessType; label: string }> = [
  { value: 'OFFICE', label: 'Office' },
  { value: 'RETAIL_SHOP', label: 'Retail shop' },
  { value: 'RESTAURANT', label: 'Restaurant' },
  { value: 'WORKSHOP', label: 'Workshop' },
];

export function businessTypeLabel(type: BusinessType): string {
  return BUSINESS_TYPES.find((t) => t.value === type)?.label ?? type;
}

export type QuoteState = 'OPEN' | 'ISSUED' | 'EXPIRED';

export type ReviewStatus = 'NOT_REQUIRED' | 'NEEDS_REVIEW' | 'APPROVED' | 'DECLINED';

/** Labels agents see (S1.4 AC1). */
export const REVIEW_STATUS_LABELS: Record<ReviewStatus, string> = {
  NOT_REQUIRED: 'No review needed',
  NEEDS_REVIEW: 'Needs review',
  APPROVED: 'Approved',
  DECLINED: 'Declined',
};

export interface QuoteReview {
  status: ReviewStatus;
  /** Limit in force when the quote was created (D21). */
  limit: string;
  /** Present when the quote needed review (S1.6 AC1). */
  reason: string | null;
  /** Filled in by Epic 6. */
  decision: unknown;
}

export interface CreateQuoteRequest {
  businessName: string;
  businessType: BusinessType | null;
  insuredValue: string;
  startDate: string;
  createdBy: string;
}

export interface Quote {
  id: number;
  businessName: string;
  businessType: BusinessType;
  insuredValue: string;
  startDate: string;
  termEnd: string;
  annualPremium: string;
  createdBy: string;
  createdOn: string;
  createdAt: string;
  lastValidDate: string;
  state: QuoteState;
  policyNumber: string | null;
  review: QuoteReview;
}

/** One row of the quote list (S1.4 AC1). */
export interface QuoteSummary {
  id: number;
  businessName: string;
  businessType: BusinessType;
  createdOn: string;
  lastValidDate: string;
  annualPremium: string;
  reviewStatus: ReviewStatus;
  state: QuoteState;
}

export const QUOTE_STATE_LABELS: Record<QuoteState, string> = { OPEN: 'Open', ISSUED: 'Issued', EXPIRED: 'Expired' };

/** Values of ?filter= on the quote list (api-contract.html §5). */
export type QuoteFilter = 'all' | 'needs-review';

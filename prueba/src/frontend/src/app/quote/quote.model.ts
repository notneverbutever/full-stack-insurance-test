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
}

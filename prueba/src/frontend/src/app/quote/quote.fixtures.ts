import { Quote } from './quote.model';

/** The contract's example quote (api-contract.html §5): Workshop 600,000.00 created 10 Mar 2027. */
export const WORKSHOP_QUOTE: Quote = {
  id: 42,
  businessName: 'Taller Ruiz',
  businessType: 'WORKSHOP',
  insuredValue: '600000.00',
  startDate: '2027-03-15',
  termEnd: '2028-03-14',
  annualPremium: '2970.00',
  createdBy: 'Ana López',
  createdOn: '2027-03-10',
  createdAt: '2027-03-10T09:12:44Z',
  lastValidDate: '2027-04-08',
  state: 'OPEN',
  policyNumber: null,
};

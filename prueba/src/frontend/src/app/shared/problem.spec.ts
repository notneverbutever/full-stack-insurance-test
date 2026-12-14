import { HttpErrorResponse } from '@angular/common/http';
import { toFormProblem } from './problem';

const CONTROLS = ['insuredValue', 'startDate'];

function refusal(status: number, error: unknown) {
  return new HttpErrorResponse({ status, error });
}

describe('toFormProblem', () => {
  it('puts each field error under its control, several at once', () => {
    const result = toFormProblem(
      refusal(400, {
        code: 'VALIDATION_FAILED',
        detail: 'Some details are not valid.',
        errors: [
          { field: 'insuredValue', message: 'Insured value must be between 10,000.00 and 2,000,000.00.' },
          { field: 'startDate', message: 'Start date must be between 10 Mar 2027 and 9 May 2027.' },
        ],
      }),
      CONTROLS,
    );
    expect(result.fields).toEqual({
      insuredValue: ['Insured value must be between 10,000.00 and 2,000,000.00.'],
      startDate: ['Start date must be between 10 Mar 2027 and 9 May 2027.'],
    });
    expect(result.form).toEqual([]);
  });

  it('keeps two messages for the same field', () => {
    const result = toFormProblem(
      refusal(400, {
        code: 'VALIDATION_FAILED',
        errors: [
          { field: 'insuredValue', message: 'A' },
          { field: 'insuredValue', message: 'B' },
        ],
      }),
      CONTROLS,
    );
    expect(result.fields['insuredValue']).toEqual(['A', 'B']);
  });

  it('sends errors without a field, or for a field the form lacks, to the top', () => {
    const result = toFormProblem(
      refusal(400, {
        code: 'VALIDATION_FAILED',
        errors: [
          { field: null, message: 'Whole request' },
          { field: 'unknownField', message: 'Not on this form' },
        ],
      }),
      CONTROLS,
    );
    expect(result.fields).toEqual({});
    expect(result.form).toEqual(['Whole request', 'Not on this form']);
  });

  it('shows a business refusal at the top with its detail', () => {
    const result = toFormProblem(
      refusal(409, { code: 'QUOTE_EXPIRED', detail: 'This quote expired on 9 Apr 2027.' }),
      CONTROLS,
    );
    expect(result.form).toEqual(['This quote expired on 9 Apr 2027.']);
  });

  it('says so when the system cannot be reached', () => {
    expect(toFormProblem(refusal(0, null), CONTROLS).form).toEqual([
      'The system cannot be reached. Please try again.',
    ]);
    expect(toFormProblem(refusal(504, '<html>Gateway Timeout</html>'), CONTROLS).form).toEqual([
      'The system cannot be reached. Please try again.',
    ]);
  });
});

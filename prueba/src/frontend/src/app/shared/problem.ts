import { HttpErrorResponse } from '@angular/common/http';

/** RFC 9457 Problem Details as the API returns them (api-contract.html §2). */
export interface Problem {
  status: number;
  title: string;
  detail: string;
  code: string;
  errors?: { field: string | null; message: string }[];
}

/** Where each message of a refusal goes on a form (refusal point 3). */
export interface FormProblem {
  /** Messages per form control, shown under the control. */
  fields: Record<string, string[]>;
  /** Messages for the form as a whole, shown at the top. */
  form: string[];
}

const UNREACHABLE = 'The system cannot be reached. Please try again.';
const UNKNOWN = 'Something went wrong. Please try again.';

function asProblem(error: unknown): Partial<Problem> | null {
  if (error instanceof HttpErrorResponse && error.error && typeof error.error === 'object') {
    return error.error as Partial<Problem>;
  }
  return null;
}

/** A readable message for the top of a page when a request fails. */
export function problemMessage(error: unknown): string {
  const problem = asProblem(error);
  if (problem?.detail) {
    return problem.detail;
  }
  if (error instanceof HttpErrorResponse && (error.status === 0 || error.status >= 502)) {
    return UNREACHABLE;
  }
  return UNKNOWN;
}

/**
 * The one error mapper (A11): field errors go under their control; errors without a field, errors for
 * a field the form does not have, and every other refusal go to the top of the form.
 */
export function toFormProblem(error: unknown, controls: readonly string[]): FormProblem {
  const problem = asProblem(error);
  const result: FormProblem = { fields: {}, form: [] };
  const fieldErrors = problem?.errors ?? [];
  if (fieldErrors.length === 0) {
    result.form.push(problemMessage(error));
    return result;
  }
  for (const { field, message } of fieldErrors) {
    if (field && controls.includes(field)) {
      (result.fields[field] ??= []).push(message);
    } else {
      result.form.push(message);
    }
  }
  return result;
}

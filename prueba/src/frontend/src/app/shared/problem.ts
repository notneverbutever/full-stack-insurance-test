import { HttpErrorResponse } from '@angular/common/http';

/** RFC 9457 Problem Details as the API returns them (api-contract.html §2). */
export interface Problem {
  status: number;
  title: string;
  detail: string;
  code: string;
  errors?: { field: string | null; message: string }[];
}

/** A readable message for the top of a page when a request fails. Field messages arrive with T1.4. */
export function problemMessage(error: unknown): string {
  if (error instanceof HttpErrorResponse) {
    const problem = error.error as Partial<Problem> | null;
    if (problem && typeof problem === 'object' && problem.detail) {
      return problem.detail;
    }
    if (error.status === 0 || error.status >= 502) {
      return 'The system cannot be reached. Please try again.';
    }
  }
  return 'Something went wrong. Please try again.';
}

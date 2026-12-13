import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, catchError, map, of, timeout } from 'rxjs';

/** Body of GET /api/status. */
export interface StatusResponse {
  status: 'UP' | 'DOWN';
  database: 'UP' | 'DOWN';
}

export type Connection = 'checking' | 'connected' | 'not-connected';

const REQUEST_TIMEOUT_MS = 5000;

@Injectable({ providedIn: 'root' })
export class StatusService {
  private readonly http = inject(HttpClient);

  /**
   * Connected only when the backend answers and reports itself and the database UP.
   * Any error, timeout or DOWN means not connected; it never errors itself.
   */
  check(): Observable<Exclude<Connection, 'checking'>> {
    return this.http.get<StatusResponse>('/api/status').pipe(
      timeout(REQUEST_TIMEOUT_MS),
      map((body) => (body.status === 'UP' && body.database === 'UP' ? 'connected' : 'not-connected')),
      catchError(() => of('not-connected' as const)),
    );
  }
}

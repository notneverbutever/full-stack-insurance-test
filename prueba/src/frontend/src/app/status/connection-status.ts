import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { interval, startWith, switchMap } from 'rxjs';
import { Connection, StatusService } from './status.service';

export const STATUS_REFRESH_MS = 10_000;

const LABELS: Record<Connection, string> = {
  checking: 'Checking…',
  connected: 'Connected',
  'not-connected': 'Not connected',
};

/** Shows whether the backend and database can be reached; checks again every 10 seconds. */
@Component({
  selector: 'app-connection-status',
  template: `
    <span class="status" [class]="connection()" role="status" aria-live="polite">
      <span class="dot" aria-hidden="true"></span>{{ label() }}
    </span>
  `,
  styleUrl: './connection-status.css',
})
export class ConnectionStatus {
  private readonly statusService = inject(StatusService);

  protected readonly connection = toSignal(
    interval(STATUS_REFRESH_MS).pipe(
      startWith(0), // first check right away, then every 10 seconds
      switchMap(() => this.statusService.check()),
      startWith<Connection>('checking'),
    ),
    { requireSync: true },
  );

  protected label(): string {
    return LABELS[this.connection()];
  }
}

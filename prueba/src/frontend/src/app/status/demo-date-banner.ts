import { DatePipe, DOCUMENT } from '@angular/common';
import { Component, DestroyRef, InjectionToken, OnInit, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { problemMessage, toFormProblem } from '../shared/problem';
import { StatusResponse, StatusService } from './status.service';

/** Reloads the page so every screen reads the new business date. A token so tests can replace it. */
export const PAGE_RELOAD = new InjectionToken<() => void>('PAGE_RELOAD', {
  factory: () => {
    const doc = inject(DOCUMENT);
    return () => doc.defaultView?.location.reload();
  },
});

/** The day after an ISO date, as an ISO date (no time zone involved). */
export function dayAfter(iso: string): string {
  const [y, m, d] = iso.split('-').map(Number);
  return new Date(Date.UTC(y, m - 1, d + 1)).toISOString().slice(0, 10);
}

/**
 * Demo date (D29): shown only when the backend allows it. Tells everyone the business date in use
 * and moves it forward, so expired quotes and policies can be shown without waiting.
 */
@Component({
  selector: 'app-demo-date-banner',
  imports: [DatePipe, ReactiveFormsModule],
  templateUrl: './demo-date-banner.html',
  styleUrl: './demo-date-banner.css',
})
export class DemoDateBanner implements OnInit {
  private readonly statusService = inject(StatusService);
  private readonly reload = inject(PAGE_RELOAD);
  private readonly destroyRef = inject(DestroyRef);

  protected readonly status = signal<StatusResponse | null>(null);
  protected readonly error = signal<string | null>(null);
  protected readonly saving = signal(false);
  protected readonly date = new FormControl('', { nonNullable: true });
  protected readonly form = new FormGroup({ today: this.date });
  protected readonly dayAfter = dayAfter;

  ngOnInit(): void {
    this.statusService
      .status()
      .subscribe({ next: (s) => this.status.set(s), error: () => this.status.set(null) });
    this.date.valueChanges
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(() => this.error.set(null));
  }

  protected move(): void {
    if (!this.date.value) {
      this.error.set('Demo date is required.');
      return;
    }
    this.saving.set(true);
    this.statusService.moveToday(this.date.value).subscribe({
      next: () => this.reload(),
      error: (err: unknown) => {
        this.saving.set(false);
        const problem = toFormProblem(err, ['today']);
        this.error.set(problem.fields['today']?.[0] ?? problem.form[0] ?? problemMessage(err));
      },
    });
  }
}

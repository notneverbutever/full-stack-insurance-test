import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { ActivatedRoute } from '@angular/router';
import { map } from 'rxjs';

/** Stand-in page for a section that a later Epic builds. */
@Component({
  selector: 'app-placeholder-page',
  template: `
    <h1>{{ heading() }}</h1>
    <p class="placeholder">This section is coming soon.</p>
  `,
  styles: `.placeholder { color: var(--muted); }`,
})
export class PlaceholderPage {
  protected readonly heading = toSignal(
    inject(ActivatedRoute).data.pipe(map((data) => data['heading'] as string)),
    { initialValue: '' },
  );
}

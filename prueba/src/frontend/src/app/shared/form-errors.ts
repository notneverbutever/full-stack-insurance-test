import { DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormGroup } from '@angular/forms';
import { FormProblem, toFormProblem } from './problem';

/**
 * Server refusals for one form. Messages stay until the agent edits that field (its message goes)
 * or submits again (all go). Values are never touched, so what the agent typed stays (refusal point 4).
 * Create it in a component field initializer (needs an injection context).
 */
export class FormErrors {
  private readonly problem = signal<FormProblem>({ fields: {}, form: [] });

  /** Messages for the top of the form. */
  readonly form = () => this.problem().form;

  constructor(private readonly group: FormGroup) {
    const destroyRef = inject(DestroyRef);
    for (const [name, control] of Object.entries(group.controls)) {
      control.valueChanges.pipe(takeUntilDestroyed(destroyRef)).subscribe(() => this.clearField(name));
    }
  }

  /** Messages under one control. */
  field(name: string): string[] {
    return this.problem().fields[name] ?? [];
  }

  has(name: string): boolean {
    return this.field(name).length > 0;
  }

  apply(error: unknown): void {
    this.problem.set(toFormProblem(error, Object.keys(this.group.controls)));
  }

  clear(): void {
    this.problem.set({ fields: {}, form: [] });
  }

  private clearField(name: string): void {
    const current = this.problem();
    if (current.fields[name]) {
      const { [name]: _removed, ...rest } = current.fields;
      this.problem.set({ ...current, fields: rest });
    }
  }
}

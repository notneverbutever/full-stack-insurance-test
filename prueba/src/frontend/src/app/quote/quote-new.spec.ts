import { TestBed } from '@angular/core/testing';
import { HttpErrorResponse } from '@angular/common/http';
import { provideRouter, Router } from '@angular/router';
import { of, throwError } from 'rxjs';
import { vi } from 'vitest';
import { QuoteNew } from './quote-new';
import { QuoteService } from './quote.service';
import { WORKSHOP_QUOTE } from './quote.fixtures';

describe('QuoteNew', () => {
  const create = vi.fn();

  beforeEach(async () => {
    create.mockReset();
    await TestBed.configureTestingModule({
      imports: [QuoteNew],
      providers: [provideRouter([]), { provide: QuoteService, useValue: { create } }],
    }).compileComponents();
  });

  async function render() {
    const fixture = TestBed.createComponent(QuoteNew);
    await fixture.whenStable();
    const page = fixture.nativeElement as HTMLElement;
    const type = (id: string, value: string) => {
      const el = page.querySelector<HTMLInputElement | HTMLSelectElement>(`#${id}`)!;
      el.value = value;
      el.dispatchEvent(new Event(el.tagName === 'SELECT' ? 'change' : 'input'));
    };
    const submit = async () => {
      page.querySelector<HTMLButtonElement>('button[type=submit]')!.click();
      await fixture.whenStable();
    };
    const stable = () => fixture.whenStable();
    return { page, type, submit, stable };
  }

  it('asks for the four quote details and the creator name', async () => {
    const { page } = await render();
    const labels = Array.from(page.querySelectorAll('label')).map((l) => l.textContent?.trim());
    expect(labels).toEqual(['Business name', 'Business type', 'Insured value (€)', 'Start date', 'Your name']);
    const options = Array.from(page.querySelectorAll('#businessType option:not([disabled])')).map((o) => o.textContent?.trim());
    expect(options).toEqual(['Office', 'Retail shop', 'Restaurant', 'Workshop']);
  });

  it('sends the quote and opens it', async () => {
    create.mockReturnValue(of(WORKSHOP_QUOTE));
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
    const { type, submit } = await render();

    type('businessName', 'Taller Ruiz');
    type('businessType', 'WORKSHOP');
    type('insuredValue', ' 600000.00 ');
    type('startDate', '2027-03-15');
    type('createdBy', 'Ana López');
    await submit();

    expect(create).toHaveBeenCalledWith({
      businessName: 'Taller Ruiz',
      businessType: 'WORKSHOP',
      insuredValue: '600000.00',
      startDate: '2027-03-15',
      createdBy: 'Ana López',
    });
    expect(navigate).toHaveBeenCalledWith(['/quotes', 42]);
  });

  it('shows the refusal at the top and keeps what was typed', async () => {
    create.mockReturnValue(
      throwError(() => new HttpErrorResponse({ status: 400, error: { detail: 'Some details are not valid.' } })),
    );
    const { page, type, submit } = await render();
    type('businessName', 'Taller Ruiz');
    await submit();

    expect(page.querySelector('[role=alert]')?.textContent).toContain('Some details are not valid.');
    expect(page.querySelector<HTMLInputElement>('#businessName')!.value).toBe('Taller Ruiz');
    expect(page.querySelector<HTMLButtonElement>('button[type=submit]')!.disabled).toBe(false);
  });

  it('S1.3 Try it: shows both messages under their fields at once and keeps the input', async () => {
    create.mockReturnValue(
      throwError(
        () =>
          new HttpErrorResponse({
            status: 400,
            error: {
              code: 'VALIDATION_FAILED',
              detail: 'Some details are not valid.',
              errors: [
                { field: 'insuredValue', message: 'Insured value must be between 10,000.00 and 2,000,000.00.' },
                { field: 'startDate', message: 'Start date must be between 10 Mar 2027 and 9 May 2027.' },
              ],
            },
          }),
      ),
    );
    const { page, type, submit } = await render();
    type('businessName', 'Taller Ruiz');
    type('insuredValue', '5000.00');
    type('startDate', '2027-05-10');
    await submit();

    expect(page.querySelector('#insuredValue-error')?.textContent).toContain(
      'Insured value must be between 10,000.00 and 2,000,000.00.',
    );
    expect(page.querySelector('#startDate-error')?.textContent).toContain(
      'Start date must be between 10 Mar 2027 and 9 May 2027.',
    );
    expect(page.querySelector('#businessName-error')?.textContent?.trim()).toBe('');
    expect(page.querySelector('#insuredValue')?.getAttribute('aria-invalid')).toBe('true');
    expect(page.querySelector('#businessName')?.getAttribute('aria-invalid')).toBe('false');
    // field problems are not repeated at the top (refusal point 3)
    expect(page.querySelector('[role=alert]')).toBeNull();
    // what the agent typed stays (refusal point 4)
    expect(page.querySelector<HTMLInputElement>('#insuredValue')!.value).toBe('5000.00');
    expect(page.querySelector<HTMLInputElement>('#startDate')!.value).toBe('2027-05-10');
    expect(page.querySelector<HTMLInputElement>('#businessName')!.value).toBe('Taller Ruiz');
  });

  it('removes a field message once the agent edits that field, and the others stay', async () => {
    create.mockReturnValue(
      throwError(
        () =>
          new HttpErrorResponse({
            status: 400,
            error: {
              code: 'VALIDATION_FAILED',
              errors: [
                { field: 'insuredValue', message: 'Insured value must be between 10,000.00 and 2,000,000.00.' },
                { field: 'startDate', message: 'Start date must be between 10 Mar 2027 and 9 May 2027.' },
              ],
            },
          }),
      ),
    );
    const { page, type, submit, stable } = await render();
    await submit();
    type('insuredValue', '50000.00');
    await stable();

    const messageUnder = (id: string) => page.querySelector(`#${id}-error`)?.textContent?.trim();
    expect(messageUnder('insuredValue')).toBe('');
    expect(page.querySelector('#insuredValue')?.getAttribute('aria-invalid')).toBe('false');
    expect(messageUnder('startDate')).toContain('Start date must be between');
  });

  it('says so when the system cannot be reached', async () => {
    create.mockReturnValue(throwError(() => new HttpErrorResponse({ status: 0 })));
    const { page, submit } = await render();
    await submit();
    expect(page.querySelector('[role=alert]')?.textContent).toContain('cannot be reached');
  });
});

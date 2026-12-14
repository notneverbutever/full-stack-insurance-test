import { TestBed } from '@angular/core/testing';
import { HttpErrorResponse } from '@angular/common/http';
import { of, throwError } from 'rxjs';
import { vi } from 'vitest';
import { DemoDateBanner, PAGE_RELOAD, dayAfter } from './demo-date-banner';
import { StatusResponse, StatusService } from './status.service';

const STATUS: StatusResponse = {
  status: 'UP',
  database: 'UP',
  today: '2027-03-10',
  demoClockEnabled: true,
  reviewLimit: '500000.00',
};

describe('DemoDateBanner', () => {
  const status = vi.fn();
  const moveToday = vi.fn();
  const reload = vi.fn();

  beforeEach(async () => {
    status.mockReset();
    moveToday.mockReset();
    reload.mockReset();
    await TestBed.configureTestingModule({
      imports: [DemoDateBanner],
      providers: [
        { provide: StatusService, useValue: { status, moveToday } },
        { provide: PAGE_RELOAD, useValue: reload },
      ],
    }).compileComponents();
  });

  async function render(body: StatusResponse | Error = STATUS) {
    status.mockReturnValue(body instanceof Error ? throwError(() => body) : of(body));
    const fixture = TestBed.createComponent(DemoDateBanner);
    await fixture.whenStable();
    return fixture;
  }

  async function submit(fixture: Awaited<ReturnType<typeof render>>, value: string) {
    const el = fixture.nativeElement as HTMLElement;
    const input = el.querySelector<HTMLInputElement>('#demo-today')!;
    input.value = value;
    input.dispatchEvent(new Event('input'));
    el.querySelector<HTMLButtonElement>('button[type=submit]')!.click();
    await fixture.whenStable();
    return el;
  }

  it('shows the business date in use and the earliest date it can move to', async () => {
    const el = (await render()).nativeElement as HTMLElement;
    expect(el.querySelector('.demo')?.textContent).toContain('business date is 10 Mar 2027');
    expect(el.querySelector('#demo-today')?.getAttribute('min')).toBe('2027-03-11');
  });

  it('is not shown when the demo clock is off', async () => {
    const el = (await render({ ...STATUS, demoClockEnabled: false })).nativeElement as HTMLElement;
    expect(el.querySelector('.demo')).toBeNull();
  });

  it('is not shown when the status cannot be read', async () => {
    const el = (await render(new Error('down'))).nativeElement as HTMLElement;
    expect(el.querySelector('.demo')).toBeNull();
  });

  it('moves the date forward, then reloads so every page uses it', async () => {
    moveToday.mockReturnValue(of({ ...STATUS, today: '2027-04-09' }));
    await submit(await render(), '2027-04-09');
    expect(moveToday).toHaveBeenCalledWith('2027-04-09');
    expect(reload).toHaveBeenCalledOnce();
  });

  it('shows the refusal next to the date and does not reload', async () => {
    moveToday.mockReturnValue(
      throwError(
        () =>
          new HttpErrorResponse({
            status: 400,
            error: {
              code: 'VALIDATION_FAILED',
              errors: [{ field: 'today', message: 'Demo date must be after 10 Mar 2027.' }],
            },
          }),
      ),
    );
    const el = await submit(await render(), '2027-03-01');
    expect(el.querySelector('#demo-today-error')?.textContent).toBe(
      'Demo date must be after 10 Mar 2027.',
    );
    expect(el.querySelector('#demo-today')?.getAttribute('aria-invalid')).toBe('true');
    expect(reload).not.toHaveBeenCalled();
  });

  it('asks for a date before calling the API', async () => {
    const el = await submit(await render(), '');
    expect(el.querySelector('#demo-today-error')?.textContent).toBe('Demo date is required.');
    expect(moveToday).not.toHaveBeenCalled();
  });

  it('works out the day after across month and year ends', () => {
    expect(dayAfter('2027-02-28')).toBe('2027-03-01');
    expect(dayAfter('2028-02-28')).toBe('2028-02-29');
    expect(dayAfter('2027-12-31')).toBe('2028-01-01');
  });
});

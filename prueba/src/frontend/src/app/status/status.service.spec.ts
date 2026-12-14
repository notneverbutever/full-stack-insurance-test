import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { firstValueFrom } from 'rxjs';
import { StatusService } from './status.service';

describe('StatusService', () => {
  let service: StatusService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(StatusService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  async function checkWith(respond: (req: ReturnType<HttpTestingController['expectOne']>) => void) {
    const result = firstValueFrom(service.check());
    respond(http.expectOne('/api/status'));
    return result;
  }

  it('is connected when backend and database are UP', async () => {
    expect(await checkWith((req) => req.flush({ status: 'UP', database: 'UP' }))).toBe('connected');
  });

  it('is not connected when the database is DOWN', async () => {
    expect(await checkWith((req) => req.flush({ status: 'DOWN', database: 'DOWN' }))).toBe(
      'not-connected',
    );
  });

  it('is not connected when the backend cannot be reached', async () => {
    expect(await checkWith((req) => req.error(new ProgressEvent('error')))).toBe('not-connected');
  });

  it('is not connected when the backend answers with an error', async () => {
    expect(
      await checkWith((req) =>
        req.flush('Bad Gateway', { status: 502, statusText: 'Bad Gateway' }),
      ),
    ).toBe('not-connected');
  });

  it('reads the status with GET /api/status', async () => {
    const result = firstValueFrom(service.status());
    http
      .expectOne('/api/status')
      .flush({
        status: 'UP',
        database: 'UP',
        today: '2027-03-10',
        demoClockEnabled: true,
        reviewLimit: '500000.00',
      });
    expect((await result).demoClockEnabled).toBe(true);
  });

  it('moves the demo date with PUT /api/demo/today', async () => {
    const result = firstValueFrom(service.moveToday('2027-04-09'));
    const req = http.expectOne('/api/demo/today');
    expect(req.request.method).toBe('PUT');
    expect(req.request.body).toEqual({ today: '2027-04-09' });
    req.flush({
      status: 'UP',
      database: 'UP',
      today: '2027-04-09',
      demoClockEnabled: true,
      reviewLimit: '500000.00',
    });
    expect((await result).today).toBe('2027-04-09');
  });
});

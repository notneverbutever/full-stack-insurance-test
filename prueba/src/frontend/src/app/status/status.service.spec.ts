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
    expect(await checkWith((req) => req.flush({ status: 'DOWN', database: 'DOWN' }))).toBe('not-connected');
  });

  it('is not connected when the backend cannot be reached', async () => {
    expect(await checkWith((req) => req.error(new ProgressEvent('error')))).toBe('not-connected');
  });

  it('is not connected when the backend answers with an error', async () => {
    expect(
      await checkWith((req) => req.flush('Bad Gateway', { status: 502, statusText: 'Bad Gateway' })),
    ).toBe('not-connected');
  });
});

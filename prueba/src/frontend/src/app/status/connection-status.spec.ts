import { TestBed } from '@angular/core/testing';
import { Subject } from 'rxjs';
import { ConnectionStatus } from './connection-status';
import { StatusService } from './status.service';

describe('ConnectionStatus', () => {
  let answers: Subject<'connected' | 'not-connected'>;

  beforeEach(async () => {
    answers = new Subject();
    await TestBed.configureTestingModule({
      imports: [ConnectionStatus],
      providers: [{ provide: StatusService, useValue: { check: () => answers } }],
    }).compileComponents();
  });

  async function render() {
    const fixture = TestBed.createComponent(ConnectionStatus);
    await fixture.whenStable();
    const text = () => (fixture.nativeElement as HTMLElement).textContent?.trim();
    const emit = async (value: 'connected' | 'not-connected') => {
      answers.next(value);
      await fixture.whenStable();
    };
    return { text, emit };
  }

  it('shows "Checking…" before the backend answers', async () => {
    const { text } = await render();
    expect(text()).toBe('Checking…');
  });

  it('shows "Connected" when everything is up', async () => {
    const { text, emit } = await render();
    await emit('connected');
    expect(text()).toBe('Connected');
  });

  it('shows "Not connected" when the backend is down', async () => {
    const { text, emit } = await render();
    await emit('not-connected');
    expect(text()).toBe('Not connected');
  });
});

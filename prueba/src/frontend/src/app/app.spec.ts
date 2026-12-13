import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { App } from './app';
import { routes } from './app.routes';

describe('App', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideRouter(routes)],
    }).compileComponents();
  });

  async function renderAt(url: string): Promise<HTMLElement> {
    const fixture = TestBed.createComponent(App);
    await TestBed.inject(Router).navigateByUrl(url);
    await fixture.whenStable();
    return fixture.nativeElement as HTMLElement;
  }

  it('shows the Northgate Cover name and navigation', async () => {
    const page = await renderAt('/');
    expect(page.querySelector('.brand')?.textContent).toContain('Northgate Cover');
    const links = Array.from(page.querySelectorAll('nav a')).map((a) => a.textContent?.trim());
    expect(links).toEqual(['Home', 'Quotes', 'Policies']);
  });

  it('home page shows placeholders for Quotes and Policies', async () => {
    const page = await renderAt('/');
    expect(page.querySelector('h1')?.textContent).toContain('Northgate Cover');
    const sections = Array.from(page.querySelectorAll('.card h2')).map((h) => h.textContent?.trim());
    expect(sections).toEqual(['Quotes', 'Policies']);
  });

  it.each([
    ['/quotes', 'Quotes'],
    ['/policies', 'Policies'],
  ])('%s opens its placeholder page', async (url, heading) => {
    const page = await renderAt(url);
    expect(page.querySelector('h1')?.textContent).toContain(heading);
    expect(page.textContent).toContain('coming soon');
  });
});

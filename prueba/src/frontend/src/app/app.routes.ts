import { Routes } from '@angular/router';
import { Home } from './home/home';
import { PlaceholderPage } from './shared/placeholder-page';

export const routes: Routes = [
  { path: '', component: Home, title: 'Northgate Cover' },
  // Placeholders until Epic 1 (quotes) and Epic 3 (policies) replace them
  { path: 'quotes', component: PlaceholderPage, title: 'Quotes · Northgate Cover', data: { heading: 'Quotes' } },
  { path: 'policies', component: PlaceholderPage, title: 'Policies · Northgate Cover', data: { heading: 'Policies' } },
  { path: '**', redirectTo: '' },
];

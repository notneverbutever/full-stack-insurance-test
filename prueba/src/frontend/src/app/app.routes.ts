import { Routes } from '@angular/router';
import { Home } from './home/home';
import { QuoteDetail } from './quote/quote-detail';
import { QuoteNew } from './quote/quote-new';
import { PlaceholderPage } from './shared/placeholder-page';

export const routes: Routes = [
  { path: '', component: Home, title: 'Northgate Cover' },
  { path: 'quotes/new', component: QuoteNew, title: 'New quote · Northgate Cover' },
  { path: 'quotes/:id', component: QuoteDetail, title: 'Quote · Northgate Cover' },
  // Placeholders until T1.7 (quote list) and Epic 3 (policies) replace them
  { path: 'quotes', component: PlaceholderPage, title: 'Quotes · Northgate Cover', data: { heading: 'Quotes' } },
  { path: 'policies', component: PlaceholderPage, title: 'Policies · Northgate Cover', data: { heading: 'Policies' } },
  { path: '**', redirectTo: '' },
];

import { Routes } from '@angular/router';
import { Home } from './home/home';
import { QuoteDetail } from './quote/quote-detail';
import { QuoteList } from './quote/quote-list';
import { QuoteNew } from './quote/quote-new';
import { PlaceholderPage } from './shared/placeholder-page';

export const routes: Routes = [
  { path: '', component: Home, title: 'Northgate Cover' },
  { path: 'quotes/new', component: QuoteNew, title: 'New quote · Northgate Cover' },
  { path: 'quotes/:id', component: QuoteDetail, title: 'Quote · Northgate Cover' },
  { path: 'quotes', component: QuoteList, title: 'Quotes · Northgate Cover' },
  // Placeholder until Epic 3 replaces it
  { path: 'policies', component: PlaceholderPage, title: 'Policies · Northgate Cover', data: { heading: 'Policies' } },
  { path: '**', redirectTo: '' },
];

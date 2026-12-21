import { Routes } from '@angular/router';
import { AuthPage } from './auth-page';

import { authGuard, menuGuard } from './guards';

const workspace = () => import('./workspace/routes').then((m) => m.workspace);

export const routes: Routes = [
  { path: 'register', loadComponent: () => import('./registration').then((m) => m.RegistrationPage) },
  { path: 'login', component: AuthPage, data: { mode: 'login' } },
  { path: 'forgot', component: AuthPage, data: { mode: 'forgot' } },
  { path: 'reset', component: AuthPage, data: { mode: 'reset' } },
  { path: 'welcome', loadChildren: workspace, canActivate: [authGuard] },
  { path: 'section/:name', loadChildren: workspace, canActivate: [authGuard, menuGuard] },
  { path: '', pathMatch: 'full', redirectTo: 'welcome' },
  { path: '**', redirectTo: 'welcome' },
];

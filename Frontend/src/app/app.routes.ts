import { Routes } from '@angular/router';

import { authGuard, menuGuard } from './guards';

const publicPage = () => import('./auth-page').then((m) => m.AuthPage);
const workspace = () => import('./workspace/routes').then((m) => m.workspace);

export const routes: Routes = [
  {
    path: 'register',
    loadComponent: () => import('./registration').then((m) => m.RegistrationPage),
  },
  { path: 'login', loadComponent: publicPage, data: { mode: 'login' } },
  { path: 'forgot', loadComponent: publicPage, data: { mode: 'forgot' } },
  { path: 'reset', loadComponent: publicPage, data: { mode: 'reset' } },
  { path: 'welcome', loadChildren: workspace, canActivate: [authGuard] },
  { path: 'section/:name', loadChildren: workspace, canActivate: [authGuard, menuGuard] },
  { path: '', pathMatch: 'full', redirectTo: 'welcome' },
  { path: '**', redirectTo: 'welcome' },
];

import { Routes } from '@angular/router';
import { sessionGuard } from '@core/session/session.guards';

export const routes: Routes = [
  // Both layouts have an empty path, so without this the public one would match the root with no page.
  { path: '', pathMatch: 'full', redirectTo: 'home' },
  {
    path: '',
    loadComponent: () => import('@layout/access-layout').then((m) => m.AccessLayout),
    loadChildren: () => import('@features/access/access.routes').then((m) => m.accessRoutes),
  },
  {
    path: '',
    loadComponent: () => import('@layout/workspace-layout').then((m) => m.WorkspaceLayout),
    loadChildren: () => import('@features/workspace.routes').then((m) => m.workspaceRoutes),
    canActivate: [sessionGuard],
  },
  { path: '**', redirectTo: 'home' },
];

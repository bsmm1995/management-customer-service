import { Routes } from '@angular/router';
import { menuGuard } from '@core/session/session.guards';

/** The path of each section matches the menu entry that the server returns for the role. */
export const workspaceRoutes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'home' },
  {
    path: 'home',
    title: 'Inicio',
    loadComponent: () => import('./home/pages/home.page').then((m) => m.HomePage),
  },
  {
    path: 'dashboard',
    title: 'Indicadores',
    canActivate: [menuGuard],
    loadComponent: () => import('./dashboard/pages/dashboard.page').then((m) => m.DashboardPage),
  },
  {
    path: 'users',
    title: 'Usuarios',
    canActivate: [menuGuard],
    loadComponent: () => import('./users/pages/users.page').then((m) => m.UsersPage),
  },
  {
    path: 'cashiers',
    title: 'Cajeros',
    canActivate: [menuGuard],
    loadComponent: () => import('./users/pages/cashiers.page').then((m) => m.CashiersPage),
  },
  {
    path: 'registers',
    title: 'Cajas',
    canActivate: [menuGuard],
    loadComponent: () => import('./registers/pages/registers.page').then((m) => m.RegistersPage),
  },
  {
    path: 'tickets',
    title: 'Turnos',
    canActivate: [menuGuard],
    loadComponent: () => import('./tickets/pages/tickets.page').then((m) => m.TicketsPage),
  },
  {
    path: 'customers',
    title: 'Clientes',
    canActivate: [menuGuard],
    loadComponent: () => import('./customers/pages/customers.page').then((m) => m.CustomersPage),
  },
  {
    path: 'contracts',
    title: 'Contratos',
    canActivate: [menuGuard],
    loadComponent: () => import('./billing/pages/contracts.page').then((m) => m.ContractsPage),
  },
  {
    path: 'payments',
    title: 'Pagos',
    canActivate: [menuGuard],
    loadComponent: () => import('./billing/pages/payments.page').then((m) => m.PaymentsPage),
  },
  {
    path: 'services',
    title: 'Planes',
    canActivate: [menuGuard],
    loadComponent: () => import('./billing/pages/plans.page').then((m) => m.PlansPage),
  },
  {
    path: 'payment-methods',
    title: 'Formas de pago',
    canActivate: [menuGuard],
    loadComponent: () =>
      import('./billing/pages/payment-methods.page').then((m) => m.PaymentMethodsPage),
  },
];

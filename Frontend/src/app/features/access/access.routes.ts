import { Routes } from '@angular/router';

export const accessRoutes: Routes = [
  {
    path: 'login',
    title: 'Iniciar sesión',
    loadComponent: () => import('./pages/sign-in.page').then((m) => m.SignInPage),
  },
  {
    path: 'forgot-password',
    title: 'Recuperar contraseña',
    loadComponent: () => import('./pages/forgot-password.page').then((m) => m.ForgotPasswordPage),
  },
  {
    path: 'reset',
    title: 'Nueva contraseña',
    loadComponent: () => import('./pages/reset-password.page').then((m) => m.ResetPasswordPage),
  },
  {
    path: 'register',
    title: 'Crear cuenta',
    loadComponent: () => import('./pages/registration.page').then((m) => m.RegistrationPage),
  },
];

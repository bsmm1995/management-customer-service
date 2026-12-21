import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { SessionStore } from './session';

export const authGuard: CanActivateFn = () => {
  const session = inject(SessionStore);
  return session.token && session.profile() ? true : inject(Router).parseUrl('/login');
};

export const menuGuard: CanActivateFn = (route) => {
  return inject(SessionStore)
    .menu()
    .includes(route.paramMap.get('name') ?? '')
    ? true
    : inject(Router).parseUrl('/welcome');
};

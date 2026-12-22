import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { paths } from '@core/navigation/navigation';
import { SessionStore } from './session.store';

export const sessionGuard: CanActivateFn = () =>
  inject(SessionStore).active() || inject(Router).createUrlTree([paths.login]);

/** The server decides which sections each role sees. The API enforces the same limits on every call. */
export const menuGuard: CanActivateFn = (route) =>
  inject(SessionStore)
    .menu()
    .includes(route.routeConfig?.path ?? '') || inject(Router).createUrlTree([paths.home]);

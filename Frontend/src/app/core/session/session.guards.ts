import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { map } from 'rxjs';
import { paths } from '@core/navigation/navigation';
import { SessionService } from './session.service';
import { SessionStore } from './session.store';

/** A reload empties the memory, so the guard tries to restore the session before asking for a new login. */
export const sessionGuard: CanActivateFn = () => {
  if (inject(SessionStore).active()) return true;
  const login = inject(Router).createUrlTree([paths.login]);
  return inject(SessionService)
    .restore()
    .pipe(map((restored) => restored || login));
};

/** The server decides which sections each role sees. The API enforces the same limits on every call. */
export const menuGuard: CanActivateFn = (route) =>
  inject(SessionStore)
    .menu()
    .includes(route.routeConfig?.path ?? '') || inject(Router).createUrlTree([paths.home]);

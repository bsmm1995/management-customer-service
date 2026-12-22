import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { tap } from 'rxjs';
import { paths } from '@core/navigation/navigation';
import { SessionStore } from './session.store';

const API = '/api/v1/';

/** Returns to the login page when the server no longer accepts the token that was sent. */
export const sessionInterceptor: HttpInterceptorFn = (request, next) => {
  const session = inject(SessionStore);
  const router = inject(Router);
  const token = session.token();
  return next(request).pipe(
    tap({
      error: (failure: HttpErrorResponse) => {
        const expired = failure.status === 401 && !!session.profile() && token === session.token();
        if (!expired || !request.url.startsWith(API)) return;
        session.clear();
        void router.navigate([paths.login], { queryParams: { expired: true } });
      },
    }),
  );
};

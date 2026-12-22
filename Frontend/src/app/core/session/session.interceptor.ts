import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { tap } from 'rxjs';
import { paths } from '@core/navigation/navigation';
import { SessionStore } from './session.store';

const API = '/api/v1/';

/** Adds the token to every call to the API and returns to the login page when the server no longer accepts the token that was sent. */
export const sessionInterceptor: HttpInterceptorFn = (request, next) => {
  const session = inject(SessionStore);
  const router = inject(Router);
  const token = session.token();
  const toApi = request.url.startsWith(API);
  const outgoing =
    toApi && token ? request.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : request;
  return next(outgoing).pipe(
    tap({
      error: (failure: HttpErrorResponse) => {
        const expired = failure.status === 401 && !!session.profile() && token === session.token();
        if (!expired || !toApi) return;
        session.clear();
        void router.navigate([paths.login], { queryParams: { expired: true } });
      },
    }),
  );
};

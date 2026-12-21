import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { tap } from 'rxjs';
import { SessionStore } from './session';

export const sessionInterceptor: HttpInterceptorFn = (request, next) => {
  const session = inject(SessionStore);
  const router = inject(Router);
  const token = session.token;
  return next(request).pipe(
    tap({
      error: (err: HttpErrorResponse) => {
        if (
          err.status === 401 &&
          token &&
          token === session.token &&
          request.url.startsWith('/api/v1/')
        ) {
          session.clear();
          void router.navigateByUrl('/login');
        }
      },
    }),
  );
};

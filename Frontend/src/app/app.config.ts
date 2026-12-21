import { sessionInterceptor } from './session-interceptor';
import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { provideRouter } from '@angular/router';
import { providePrimeNG } from 'primeng/config';
import { spanish } from './translation';
import { theme } from './theme';
import { routes } from './app.routes';
import { Configuration } from '../api/configuration';
import { SessionStore } from './session';

/** Set at build time. PrimeNG shows a notice while the key is missing. */
declare const PRIMEUI_LICENSE: string;

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideHttpClient(withInterceptors([sessionInterceptor])),
    {
      provide: Configuration,
      useFactory: (session: SessionStore) =>
        new Configuration({
          basePath: '',
          credentials: { bearer: () => session.token || undefined },
        }),
      deps: [SessionStore],
    },
    provideRouter(routes),
    providePrimeNG({
      license: PRIMEUI_LICENSE || undefined,
      theme: { preset: theme },
      translation: spanish,
    }),
  ],
};

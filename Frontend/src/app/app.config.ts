import { sessionInterceptor } from './session-interceptor';
import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { provideRouter } from '@angular/router';
import { routes } from './app.routes';
import { Configuration } from '../api/configuration';
import { SessionStore } from './session';

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideHttpClient(withInterceptors([sessionInterceptor])),
    {
      provide: Configuration,
      useFactory: (session: SessionStore) =>
        new Configuration({ basePath: '', credentials: { bearer: () => session.token || undefined } }),
      deps: [SessionStore],
    },
    provideRouter(routes),
  ],
};

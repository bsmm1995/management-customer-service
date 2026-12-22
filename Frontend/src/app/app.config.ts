import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideRouter, TitleStrategy, withComponentInputBinding } from '@angular/router';
import { provideApi } from '@core/http/provide-api';
import { providePrimeNG } from 'primeng/config';
import { PageTitleStrategy } from '@core/navigation/page-title.strategy';
import { sessionInterceptor } from '@core/session/session.interceptor';
import { theme } from '@core/theme/theme';
import { spanish } from '@core/theme/translation';
import { routes } from './app.routes';

/** Set at build time. PrimeNG shows a notice while the key is missing. */
declare const PRIMEUI_LICENSE: string;

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideHttpClient(withInterceptors([sessionInterceptor])),
    provideApi(),
    provideRouter(routes, withComponentInputBinding()),
    { provide: TitleStrategy, useClass: PageTitleStrategy },
    providePrimeNG({
      license: PRIMEUI_LICENSE || undefined,
      theme: { preset: theme },
      translation: spanish,
    }),
  ],
};

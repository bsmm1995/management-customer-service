import { Provider } from '@angular/core';
import { Configuration } from '@api/configuration';
import { SessionStore } from '@core/session/session.store';

/** Points the generated client to the same origin and adds the token of the session. */
export const provideApi = (): Provider => ({
  provide: Configuration,
  useFactory: (session: SessionStore) =>
    new Configuration({
      basePath: '',
      credentials: { bearer: () => session.token() || undefined },
    }),
  deps: [SessionStore],
});

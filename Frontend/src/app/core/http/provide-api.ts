import { Provider } from '@angular/core';
import { Configuration } from '@api/configuration';

/** Points the generated client to the same origin. The interceptor adds the token. */
export const provideApi = (): Provider => ({
  provide: Configuration,
  useFactory: () => new Configuration({ basePath: '' }),
});

import { BreakpointObserver } from '@angular/cdk/layout';
import { inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { map } from 'rxjs';

const TABLE_WIDTH = '(min-width: 992px)';

/** Whether a table fits on the screen. Call it from an injection context. */
export const wideScreen = () =>
  toSignal(
    inject(BreakpointObserver)
      .observe(TABLE_WIDTH)
      .pipe(map(({ matches }) => matches)),
    { initialValue: true },
  );

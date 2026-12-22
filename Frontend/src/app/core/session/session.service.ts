import { inject, Injectable } from '@angular/core';
import { AuthenticationService } from '@api/api/authentication.service';
import { ProfileService } from '@api/api/profile.service';
import { AccessTokenResponse } from '@api/model/accessTokenResponse';
import { LoginRequest } from '@api/model/loginRequest';
import { catchError, forkJoin, map, Observable, of, switchMap, tap, throwError } from 'rxjs';
import { ApiFailure } from '@core/http/api-failure';
import { SessionStore } from './session.store';

const MENU_LIMIT = 100;

@Injectable({ providedIn: 'root' })
export class SessionService {
  private readonly authentication = inject(AuthenticationService);
  private readonly profiles = inject(ProfileService);
  private readonly store = inject(SessionStore);

  signIn(credentials: LoginRequest): Observable<void> {
    return this.open(this.authentication.login(credentials));
  }

  /** Recovers the session after a reload. The browser sends the cookie, which this code cannot read. */
  restore(): Observable<boolean> {
    return this.open(this.authentication.restoreSession()).pipe(
      map(() => true),
      catchError(() => of(false)),
    );
  }

  private open(access: Observable<AccessTokenResponse>): Observable<void> {
    return access.pipe(
      tap(({ data }) => this.store.authorize(data.token)),
      switchMap(() =>
        forkJoin({
          profile: this.profiles.getProfile(),
          menu: this.profiles.listMenuEntries(0, MENU_LIMIT),
        }),
      ),
      map(({ profile, menu }) => {
        this.store.menu.set(menu.data.map((entry) => entry.path));
        this.store.profile.set(profile.data);
      }),
      catchError((failure: ApiFailure) => {
        this.store.clear();
        return throwError(() => failure);
      }),
    );
  }

  refreshProfile(): Observable<void> {
    return this.profiles.getProfile().pipe(map(({ data }) => this.store.profile.set(data)));
  }

  signOut(): Observable<void> {
    return this.authentication.logout().pipe(
      catchError((failure: ApiFailure) =>
        failure.status === 401 ? of(undefined) : throwError(() => failure),
      ),
      map(() => this.store.clear()),
    );
  }
}

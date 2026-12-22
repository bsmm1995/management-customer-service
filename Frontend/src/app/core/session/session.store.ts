import { computed, Injectable, signal } from '@angular/core';
import { Profile } from '@api/model/profile';

/** The token stays in memory, out of the storage that scripts can read. SessionService recovers it after a reload. */
@Injectable({ providedIn: 'root' })
export class SessionStore {
  private readonly bearer = signal('');
  readonly profile = signal<Profile | null>(null);
  readonly menu = signal<string[]>([]);
  readonly token = this.bearer.asReadonly();
  readonly active = computed(() => !!this.bearer() && !!this.profile());
  readonly admin = computed(() => this.profile()?.role === 'ADMIN');

  authorize(token: string) {
    this.bearer.set(token);
  }

  clear() {
    this.bearer.set('');
    this.profile.set(null);
    this.menu.set([]);
  }
}

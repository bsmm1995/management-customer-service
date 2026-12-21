import { Injectable, signal } from '@angular/core';
import { Profile } from '../api/model/profile';

@Injectable({ providedIn: 'root' })
export class SessionStore {
  token = '';
  profile = signal<Profile | null>(null);
  menu = signal<string[]>([]);

  clear() {
    this.token = '';
    this.profile.set(null);
    this.menu.set([]);
  }
}

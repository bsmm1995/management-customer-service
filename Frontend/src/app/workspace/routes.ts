import { Routes } from '@angular/router';
import Aura from '@primeuix/themes/aura';
import { providePrimeNG } from 'primeng/config';
import { WelcomePage } from '../welcome-page';

export const workspace: Routes = [
  {
    path: '',
    providers: [providePrimeNG({ theme: { preset: Aura } })],
    component: WelcomePage,
  },
];

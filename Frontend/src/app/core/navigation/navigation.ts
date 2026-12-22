export const APP_NAME = 'Atención al cliente';

export const paths = {
  home: '/home',
  login: '/login',
  forgotPassword: '/forgot-password',
  register: '/register',
} as const;

export interface Section {
  label: string;
  icon: string;
}

export const homeSection: Section = { label: 'Inicio', icon: 'pi pi-home' };

/** Presentation of the sections that the server returns in the menu of each role. */
export const sections: Record<string, Section> = {
  dashboard: { label: 'Indicadores', icon: 'pi pi-chart-bar' },
  users: { label: 'Usuarios', icon: 'pi pi-id-card' },
  cashiers: { label: 'Cajeros', icon: 'pi pi-users' },
  registers: { label: 'Cajas', icon: 'pi pi-desktop' },
  tickets: { label: 'Turnos', icon: 'pi pi-ticket' },
  customers: { label: 'Clientes', icon: 'pi pi-address-book' },
  contracts: { label: 'Contratos', icon: 'pi pi-file-edit' },
  payments: { label: 'Pagos', icon: 'pi pi-wallet' },
  services: { label: 'Planes', icon: 'pi pi-wifi' },
  'payment-methods': { label: 'Formas de pago', icon: 'pi pi-credit-card' },
};

import { FormControl, FormRecord, Validators } from '@angular/forms';

export type Row = Record<string, string | number | boolean>;
export const labels: Record<string, string> = {
  welcome: 'Inicio',
  users: 'Usuarios',
  customers: 'Clientes',
  registers: 'Cajas',
  tickets: 'Turnos',
  contracts: 'Contratos',
  payments: 'Pagos',
  dashboard: 'Indicadores',
  methods: 'Formas de pago',
  services: 'Planes',
  username: 'Usuario',
  email: 'Correo electrónico',
  password: 'Contraseña',
  role: 'Rol',
  status: 'Estado',
  firstName: 'Nombres',
  lastName: 'Apellidos',
  identification: 'Identificación',
  address: 'Dirección',
  addressReference: 'Referencia',
  phone: 'Teléfono',
  cashierId: 'N.º de cajero',
  registerId: 'N.º de caja',
  type: 'Trámite',
  customerId: 'N.º de cliente',
  contractId: 'N.º de contrato',
  ticketId: 'N.º de turno',
  serviceId: 'N.º de plan',
  methodId: 'N.º de forma de pago',
  endDate: 'Fin del contrato',
  amount: 'Valor (USD)',
  code: 'Código',
  id: 'N.º',
  name: 'Nombre',
  occupied: 'En uso',
  price: 'Precio (USD)',
  description: 'Descripción',
  equipment: 'Equipo',
  speedMbps: 'Velocidad (Mbps)',
  attended: 'Turnos atendidos',
  pending: 'Por aprobar',
  active: 'Con sesión',
  inactive: 'Sin sesión',
  blocked: 'Bloqueados',
  cashiers: 'Cajeros',
  managers: 'Gestores',
  ADMIN: 'Administrador',
  MANAGER: 'Gestor',
  CASHIER: 'Cajero',
  CUSTOMER: 'Cliente',
  PENDING: 'Pendiente',
  ACTIVE: 'Activo', INACTIVE:'Inactivo',
  BLOCKED: 'Bloqueado',
  WAITING: 'En espera',
  IN_PROGRESS: 'En atención',
  COMPLETED: 'Atendido',
  SUBSCRIPTION: 'Contratación',
  PAYMENT: 'Pago',
  CHANGE_PLAN: 'Cambio de plan',
  CHANGE_METHOD: 'Cambio de pago',
  CANCELLATION: 'Cancelación',
  RENEWED: 'Renovado',
  REPLACED: 'Sustituido',
  CANCELLED: 'Cancelado',
  CASH: 'Efectivo',
  CARD: 'Tarjeta',
  BANK_TRANSFER: 'Transferencia',
  true: 'Sí',
  false: 'No',
};
export const options: Record<string, string[]> = {
  type: ['SUBSCRIPTION', 'PAYMENT', 'CHANGE_PLAN', 'CHANGE_METHOD', 'CANCELLATION'],
  status: ['ACTIVE', 'BLOCKED'],
  role: ['MANAGER', 'CASHIER'],
};
export const customerFields = [
  'firstName',
  'lastName',
  'identification',
  'email',
  'phone',
  'address',
  'addressReference',
];
export const userFields = ['username', 'email', 'role', 'password'];
export const hints: Record<string, string> = {
  username: '8 a 20 letras y números. Incluye al menos uno de cada tipo.',
  password: '8 a 30 caracteres con mayúscula y número.',
  identification: '10 a 13 dígitos.',
  phone: '10 a 15 dígitos. Debe comenzar con 09.',
  address: '20 a 100 caracteres.',
  addressReference: '20 a 100 caracteres.',
};
export function inputType(key: string) {
  if (key.endsWith('Id') || key === 'amount') return 'number';
  if (key === 'endDate') return 'date';
  return ['email', 'password'].includes(key) ? key : 'text';
}

const person = Validators.pattern(/^[\p{L}\p{M}]+(?:[ '’-][\p{L}\p{M}]+)*$/u);
const address = [Validators.minLength(20), Validators.maxLength(100), Validators.pattern(/^\S.*$/)];
const constraints: Record<string, ReturnType<typeof Validators.pattern>[]> = {
  username: [Validators.pattern(/^(?=.*[a-zA-Z])(?=.*\d)[a-zA-Z0-9]{8,20}$/)],
  password: [Validators.pattern(/^(?=.*[A-Z])(?=.*\d).{8,30}$/)],
  email: [Validators.email, Validators.maxLength(254)],
  identification: [Validators.pattern(/^\d{10,13}$/)],
  firstName: [person, Validators.maxLength(80)],
  lastName: [person, Validators.maxLength(80)],
  phone: [Validators.pattern(/^09\d{8,13}$/)],
  address,
  addressReference: address,
  amount: [Validators.min(0.01), Validators.max(9999999.99), Validators.pattern(/^\d+(\.\d{1,2})?$/)],
};

export function buildForm(fields: string[], initial: Row = {}) {
  const form = new FormRecord<FormControl<string | number>>({});
  for (const key of fields) {
    const rules =
      constraints[key] ?? (key.endsWith('Id') ? [Validators.min(1), Validators.pattern(/^\d+$/)] : []);
    const value = initial[key] ?? options[key]?.[0] ?? '';
    form.addControl(
      key,
      new FormControl<string | number>(String(value), {
        nonNullable: true,
        validators: [Validators.required, ...rules],
      }),
    );
  }
  return form;
}

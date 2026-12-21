import { FormControl, FormRecord, Validators } from '@angular/forms';

export type Row = Record<string, unknown>;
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
  cashierId: 'Cajero',
  registerId: 'Caja',
  type: 'Trámite',
  customerId: 'Cliente',
  contractId: 'Contrato',
  serviceId: 'Plan',
  methodId: 'Forma de pago',
  endDate: 'Fin del contrato',
  amount: 'Valor (USD)',
  code: 'Código',
  id: 'N.º',
  session: 'Sesión',
  customerName: 'Cliente',
  registerName: 'Caja',
  cashierName: 'Cajero',
  serviceName: 'Plan',
  methodName: 'Forma de pago',
  startDate: 'Inicio',
  paidAt: 'Fecha de pago',
  approvedBy: 'Aprobado por',
  approvedAt: 'Fecha de aprobación',
  name: 'Nombre',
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
  ACTIVE: 'Activo',
  INACTIVE: 'Inactivo',
  AVAILABLE: 'Disponible',
  CURRENT: 'Abierta por ti',
  PREVIOUS: 'Sesión anterior',
  OCCUPIED: 'Ocupada',
  REGISTER: 'Cajas',
  BLOCKED: 'Bloqueado',
  WAITING: 'En espera',
  IN_PROGRESS: 'En atención',
  COMPLETED: 'Atendido',
  SUBSCRIPTION: 'Contratación',
  PAYMENT: 'Pago',
  CHANGE_PLAN: 'Cambio de plan',
  CHANGE_METHOD: 'Cambio de forma de pago',
  CANCELLATION: 'Cancelación',
  RENEWED: 'Renovado',
  REPLACED: 'Sustituido',
  CANCELLED: 'Cancelado',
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
  endDate: 'Selecciona una fecha posterior a hoy.',
  amount: 'Valor mayor que cero, con dos decimales como máximo.',
  price: 'Valor mayor que cero, con dos decimales como máximo.',
  speedMbps: 'Número entero mayor que cero.',
};
export const serviceFields = ['name', 'description', 'equipment', 'speedMbps', 'price'];

export type FieldKind = 'choice' | 'lookup' | 'money' | 'number' | 'date' | 'password' | 'text';

export function fieldKind(key: string): FieldKind {
  if (options[key]) return 'choice';
  if (key.endsWith('Id')) return 'lookup';
  if (key === 'amount' || key === 'price') return 'money';
  if (key === 'speedMbps') return 'number';
  if (key === 'endDate') return 'date';
  return key === 'password' ? 'password' : 'text';
}

const person = Validators.pattern(/^[\p{L}\p{M}]+(?:[ '’-][\p{L}\p{M}]+)*$/u);
const address = [Validators.minLength(20), Validators.maxLength(100), Validators.pattern(/^\S.*$/)];
const trimmed = Validators.pattern(/^\S.*$/);
const money = [
  Validators.min(0.01),
  Validators.max(9999999.99),
  Validators.pattern(/^\d+(\.\d{1,2})?$/),
];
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
  amount: money,
  price: money,
  speedMbps: [Validators.min(1), Validators.pattern(/^\d+$/)],
  name: [Validators.maxLength(80), trimmed],
  description: [Validators.maxLength(256), trimmed],
  equipment: [Validators.maxLength(256), trimmed],
};

export function buildForm(fields: string[], initial: Row = {}) {
  const form = new FormRecord<FormControl<string | number | null>>({});
  for (const key of fields) {
    const rules =
      constraints[key] ??
      (key.endsWith('Id') ? [Validators.min(1), Validators.pattern(/^\d+$/)] : []);
    const numeric = !['choice', 'text', 'password', 'date'].includes(fieldKind(key));
    const value = initial[key] ?? options[key]?.[0] ?? '';
    form.addControl(
      key,
      new FormControl<string | number | null>(
        numeric ? (value === '' ? null : Number(value)) : String(value),
        {
          validators: [Validators.required, ...rules],
        },
      ),
    );
  }
  return form;
}

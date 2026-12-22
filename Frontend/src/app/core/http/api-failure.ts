import { Problem } from '@api/model/problem';

/** Shape shared by HttpErrorResponse and the envelope that the API sends with every failure. */
export interface ApiFailure {
  status: number;
  error?: { error?: Partial<Problem> } | null;
}

export const messages = {
  loginRejected: 'Usuario o contraseña incorrectos, o cuenta no disponible.',
  sessionExpired: 'Tu sesión terminó. Ingresa nuevamente para continuar.',
  recoveryRequested:
    'Si existe una cuenta activa con ese correo, recibirás un enlace que vence en 15 minutos.',
  passwordUpdated: 'Tu contraseña fue actualizada. Ya puedes iniciar sesión.',
  resetLinkMalformed: 'El enlace de recuperación no es válido. Solicita uno nuevo.',
  passwordMismatch: 'Las contraseñas no coinciden.',
  operationCompleted: 'Listo, el cambio se guardó.',
  operationFailed: 'No se pudo completar la operación. Inténtalo nuevamente.',
  offline: 'No hay conexión con el servicio. Revisa tu red e inténtalo nuevamente.',
  invalidField: 'Revisa este campo.',
  requiredField: 'Este campo es obligatorio.',
} as const;

const byCode: Record<string, string> = {
  INVALID_CREDENTIALS: messages.loginRejected,
  INVALID_RESET_TOKEN: 'El enlace no es válido o ya venció. Solicita uno nuevo.',
  INVALID_ACCOUNT_STATE: 'El estado de la cuenta no permite este cambio.',
  CASHIER_UNAVAILABLE: 'El cajero no está activo.',
  CASHIER_ALREADY_ASSIGNED: 'El cajero ya está asignado a esta caja.',
  CASHIER_NOT_ASSIGNED: 'El cajero no está asignado a esta caja.',
  CASH_REGISTER_CAPACITY_EXCEEDED: 'La caja ya tiene dos cajeros.',
  CASH_REGISTER_ALREADY_IN_USE: 'La caja está en uso.',
  CASH_REGISTER_NOT_OPEN: 'Abre tu caja antes de continuar.',
  SERVICE_IN_PROGRESS: 'Finaliza la atención en curso antes de continuar.',
  TICKET_NOT_WAITING: 'El turno ya no está en espera.',
  TICKET_MISMATCH: 'El turno no corresponde a este trámite, cliente o caja.',
  DAILY_TICKETS_EXHAUSTED: 'No quedan turnos de este trámite para hoy.',
  AMOUNT_MISMATCH: 'El valor debe cubrir uno o más meses completos del precio acordado.',
  CONTRACT_REQUIRED: 'El cliente necesita un contrato vigente.',
  CONTRACT_NOT_CURRENT: 'El contrato ya no está vigente.',
  OPEN_TICKETS: 'Todavía hay turnos sin terminar.',
  ACTIVE_CONTRACT: 'El cliente tiene un contrato vigente.',
  CATALOG_IN_USE: 'No se puede dar de baja porque un contrato vigente lo usa.',
  SAME_SERVICE: 'Selecciona un plan diferente.',
  SAME_PAYMENT_METHOD: 'Selecciona una forma de pago diferente.',
  INVALID_END_DATE: 'La fecha de fin debe ser posterior a hoy.',
  INVALID_RANGE: 'La fecha inicial no puede ser posterior a la final.',
};

const byStatus: Record<number, string> = {
  0: messages.offline,
  400: 'Revisa los campos ingresados.',
  403: 'No tienes permisos para esta acción.',
  404: 'No encontramos ese registro.',
  409: 'El registro está duplicado o cambió de estado.',
  429: 'Demasiados intentos. Espera un minuto antes de continuar.',
  502: messages.offline,
  503: messages.offline,
  504: messages.offline,
};

export function describeFailure({ status, error }: ApiFailure): string {
  return byCode[error?.error?.code ?? ''] ?? byStatus[status] ?? messages.operationFailed;
}

/** Fields that the server rejected, so each form can mark them. */
export function rejectedFields({ error }: ApiFailure): string[] {
  return error?.error?.errors?.map((violation) => violation.field) ?? [];
}

export interface ApiError {
  status: number;
  error?: { error?: { code?: string } };
}

const RETRY = 'Inténtalo nuevamente.';

export const messages = {
  loginRejected: 'Usuario o contraseña incorrectos, o cuenta no disponible.',
  loginFailed: `No fue posible iniciar sesión. ${RETRY}`,
  logoutFailed: `No fue posible cerrar sesión. ${RETRY}`,
  requestFailed: `No fue posible procesar la solicitud. ${RETRY}`,
  resetFailed: `No fue posible actualizar la contraseña. ${RETRY}`,
  resetLinkMalformed: 'El enlace de recuperación no es válido. Solicita uno nuevo.',
  resetLinkExpired: 'El enlace no es válido o ha caducado.',
  passwordMismatch: 'Verifica la contraseña y su confirmación.',
  registrationFailed: 'No se pudo registrar la cuenta. Comprueba los datos.',
  operationFailed: 'No se pudo completar la operación.',
  operationCompleted: 'Operación completada.',
  recoveryRequested:
    'Si existe una cuenta activa con ese correo, recibirás instrucciones de recuperación.',
  passwordUpdated: 'Contraseña actualizada. Ya puedes iniciar sesión.',
  csvRejected: 'Selecciona un CSV de hasta 1 MB.',
  csvMalformed: 'Revisa el encabezado y el límite de 500 filas del CSV.',
  invalidField: 'Revisa este campo.',
} as const;

const byCode: Record<string, string> = {
  CASH_REGISTER_CAPACITY_EXCEEDED: 'La caja ya tiene dos cajeros.',
  CASH_REGISTER_ALREADY_IN_USE: 'La caja está en uso.',
  SERVICE_IN_PROGRESS: 'Finaliza la atención antes de cerrar la caja.',
  CONTRACT_REQUIRED: 'El cliente necesita un contrato vigente.',
  OPEN_TICKETS: 'Existen turnos sin finalizar.',
  ACTIVE_CONTRACT: 'El cliente tiene un contrato vigente.',
  CATALOG_IN_USE: 'Un contrato vigente utiliza este registro.',
  TICKET_MISMATCH: 'Comprueba el trámite, la caja, el cliente y el turno.',
  SAME_SERVICE: 'Selecciona un plan diferente.',
  INVALID_END_DATE: 'La fecha de fin debe ser posterior a hoy.',
  INVALID_RANGE: 'La fecha inicial no puede ser posterior a la final.',
};

const byStatus: Record<number, string> = {
  400: 'Revisa los campos ingresados.',
  403: 'No tienes permisos para esta acción.',
  404: 'No se encontró un registro disponible.',
  409: 'El registro está duplicado o cambió de estado.',
};

export function describeError(failure: ApiError): string {
  return (
    byCode[failure.error?.error?.code ?? ''] ?? byStatus[failure.status] ?? messages.operationFailed
  );
}

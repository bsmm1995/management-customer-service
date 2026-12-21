import { describeError, messages } from './messages';

it('prefers the business code, then the HTTP status, then a generic message', () => {
  const failure = (status: number, code: string) => ({ status, error: { error: { code } } });
  expect(describeError(failure(409, 'OPEN_TICKETS'))).toBe('Existen turnos sin finalizar.');
  expect(describeError(failure(404, 'UNKNOWN'))).toBe('No se encontró un registro disponible.');
  expect(describeError({ status: 0 })).toBe(messages.operationFailed);
});

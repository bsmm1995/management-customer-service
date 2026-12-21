import { describeFailure, messages, rejectedFields } from './api-failure';

describe('API failures', () => {
  it('prefers the business code, then the HTTP status, then a generic message', () => {
    expect(describeFailure({ status: 409, error: { code: 'OPEN_TICKETS' } })).toBe(
      'Existen turnos sin finalizar.',
    );
    expect(describeFailure({ status: 404, error: { code: 'UNKNOWN' } })).toBe(
      'No se encontró un registro disponible.',
    );
    expect(describeFailure({ status: 500 })).toBe(messages.operationFailed);
    expect(describeFailure({ status: 0 })).toBe(messages.offline);
  });

  it('lists the fields that the server rejected', () => {
    const errors = [{ field: 'email', message: 'must be an email' }];
    expect(rejectedFields({ status: 400, error: { errors } as never })).toEqual(['email']);
    expect(rejectedFields({ status: 409 })).toEqual([]);
  });
});

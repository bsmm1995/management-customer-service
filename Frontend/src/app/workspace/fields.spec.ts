import { buildForm, customerFields, userFields } from './fields';

describe('counter inputs', () => {
  it('preserves leading zeroes when validating a customer file', () => {
    const form = buildForm(customerFields, {
      firstName: 'María José',
      lastName: 'Díaz',
      identification: '0912345678',
      phone: '0991234567',
      email: 'maria@example.org',
      address: 'Avenida Central 124, Quito',
      addressReference: 'Frente al parque central',
    });
    expect(form.valid).toBe(true);
    expect(form.value['identification']).toBe('0912345678');
    form.controls['phone'].setValue('0812345678');
    expect(form.valid).toBe(false);
  });

  it('requires credentials before submitting staff', () => {
    const form = buildForm(userFields);
    expect(form.invalid).toBe(true);
    form.patchValue({ username: 'operator2', password: 'Testpass1', email: 'user@example.org' });
    expect(form.valid).toBe(true);
  });

  it('rejects nonpositive references and fractional cents', () => {
    const form = buildForm(['contractId', 'amount']);
    form.patchValue({ contractId: 0, amount: 4.003 });
    expect(form.controls['contractId'].invalid).toBe(true);
    expect(form.controls['amount'].invalid).toBe(true);
  });
});

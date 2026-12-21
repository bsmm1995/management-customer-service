import { buildForm } from './field';
import { amountField, contactGroup, newPasswordField, personGroup, planGroup } from './fields';

describe('field rules', () => {
  it('preserves leading zeroes of identifiers and phones', () => {
    const form = buildForm([...personGroup.fields, ...contactGroup.fields], {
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

  it('rejects amounts that are not positive or have fractions of a cent', () => {
    const { amount } = buildForm([amountField]).controls;
    for (const value of [null, 0, -1, 4.003]) {
      amount.setValue(value);
      expect(amount.invalid).toBe(true);
    }
    amount.setValue(19.99);
    expect(amount.valid).toBe(true);
  });

  it('requires whole megabits', () => {
    const { speedMbps } = buildForm(planGroup.fields).controls;
    speedMbps.setValue(99.5);
    expect(speedMbps.invalid).toBe(true);
  });

  it.each(['short1A', 'lowercase1', 'WithoutDigits', 'A1'.padEnd(31, 'a')])(
    'rejects the password %s',
    (value) => {
      const { password } = buildForm([newPasswordField]).controls;
      password.setValue(value);
      expect(password.invalid).toBe(true);
    },
  );
});

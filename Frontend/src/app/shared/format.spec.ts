import { businessDay, formatDate, formatMoment, maskIdentifier } from './format';

describe('formats', () => {
  it('shows calendar dates without shifting the day', () => {
    expect(formatDate('2030-01-01')).toMatch(/^1 .*2030$/);
    expect(formatMoment(null)).toBe('—');
  });

  it('uses the business day of Ecuador', () => {
    const lateEvening = Date.parse('2026-03-02T04:30:00Z');
    expect(businessDay(0, lateEvening)).toBe('2026-03-01');
    expect(businessDay(6, lateEvening)).toBe('2026-02-23');
  });

  it('shows only the end of an identifier', () => {
    expect(maskIdentifier('0912345678')).toBe('••••••5678');
  });
});

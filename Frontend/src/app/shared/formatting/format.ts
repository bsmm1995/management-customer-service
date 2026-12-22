export const EMPTY = '—';
const LOCALE = 'es-EC';
const BUSINESS_ZONE = 'America/Guayaquil';
const VISIBLE_DIGITS = 4;
export const DAY_MS = 86_400_000;

const usd = new Intl.NumberFormat(LOCALE, { style: 'currency', currency: 'USD' });
const whole = new Intl.NumberFormat(LOCALE);
const calendarDate = new Intl.DateTimeFormat(LOCALE, { dateStyle: 'medium', timeZone: 'UTC' });
const moment = new Intl.DateTimeFormat(LOCALE, {
  dateStyle: 'medium',
  timeStyle: 'short',
  timeZone: BUSINESS_ZONE,
});
const isoDate = new Intl.DateTimeFormat('en-CA', { dateStyle: 'short', timeZone: BUSINESS_ZONE });

export const formatMoney = (amount: number) => usd.format(amount);
export const formatNumber = (value: number) => whole.format(value);
/** Calendar dates have no time zone. Formatting them in UTC keeps the day. */
export const formatDate = (date: string) => calendarDate.format(new Date(date));
export const formatMoment = (instant: string | null | undefined) =>
  instant ? moment.format(new Date(instant)) : EMPTY;

/** Shows only the last digits of a personal identifier in lists. */
export const maskIdentifier = (value: string) =>
  '•'.repeat(Math.max(0, value.length - VISIBLE_DIGITS)) + value.slice(-VISIBLE_DIGITS);

/** Business day in Ecuador as yyyy-MM-dd, optionally some days before today. */
export const businessDay = (daysAgo = 0, now = Date.now()) =>
  isoDate.format(new Date(now - daysAgo * DAY_MS));

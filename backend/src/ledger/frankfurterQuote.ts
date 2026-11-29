import { isHistoricalDate } from '../dates';
import { LedgerServiceError, type ExchangeQuote } from './providerTypes';
import { object } from './providerUtils';

export function parseFrankfurterQuote(payload: Record<string, unknown>, from: string, to: string, date: string): ExchangeQuote {
  const value = new Map(Object.entries(object(payload.rates))).get(to);
  const rate = typeof value === 'number' && value > 0 ? String(value) : '';
  const rateDate = payload.date;
  if (payload.base !== from || !/^(?:\d+|\d+\.\d{1,12})$/.test(rate) ||
      !isHistoricalDate(rateDate) || rateDate > date || Date.parse(date) - Date.parse(rateDate) > 7 * 86400000) {
    throw new LedgerServiceError(502, 'The exchange-rate service returned an invalid or stale rate. Please retry.');
  }
  return { rate, date: rateDate, source: 'Frankfurter / ECB' };
}

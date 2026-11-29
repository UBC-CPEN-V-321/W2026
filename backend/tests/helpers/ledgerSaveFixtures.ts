import type { LedgerSave, LedgerSaveRecord, LedgerSaveSummary } from '../../src/ledgerSaveStore';

export const saveSummary = ({ name, slot, revision, savedAt, deviceName, baseCurrency, recordCount }: LedgerSave): LedgerSaveSummary =>
  ({ ...(name === undefined ? {} : { name }), slot, revision, savedAt, deviceName, baseCurrency, recordCount });

/** A valid saved USD expense reported in CAD: 12.50 USD x 1.36 = 17.00 CAD. */
export function savedRecord(overrides: Partial<LedgerSaveRecord> = {}): LedgerSaveRecord {
  return {
    id: '7b0c2f3e-4d55-4b1a-9a43-0a6c2d7e9f10',
    input: { kind: 'expense', amount: '12.50', currency: 'USD', date: '2026-10-01', merchant: 'Corner Cafe', category: 'Food', notes: '' },
    amountMinor: 1250,
    fx: { baseCurrency: 'CAD', rate: '1.36', rateDate: '2026-10-01', source: 'Frankfurter (ECB)', convertedMinor: 1700 },
    source: 'manual', sourceFileName: '', revision: 1,
    createdAt: '2026-10-01T12:00:00.123456Z', updatedAt: '2026-10-01T12:00:00Z',
    ...overrides,
  };
}

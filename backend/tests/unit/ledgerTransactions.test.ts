import { LedgerValidationError, TransactionInput, validateInput } from '../../src/ledger/domain';

const today = new Date('2026-10-16T01:00:00.000Z');
const transaction: TransactionInput = {
  kind: 'expense', amount: '12.30', currency: 'CAD', date: '2026-10-10',
  merchant: 'Cafe Artigiano', category: 'Food', notes: '',
};

describe('Ledger transaction validation', () => {
  test('normalizes user fields and omits storage-controlled fields', () => {
    expect(validateInput({ ...transaction, amount: '0012.3', currency: ' cad ', merchant: '  Café   Artigiano  ', category: 'food', notes: '  breakfast  ' }, today))
      .toEqual({ ...transaction, amountMinor: 1230, merchant: 'Café Artigiano', notes: 'breakfast' });
    const withoutNotes: Partial<typeof transaction> = { ...transaction };
    delete withoutNotes.notes;
    expect(validateInput(withoutNotes, today).notes).toBe('');
    expect(() => validateInput({ ...transaction, userId: 'somebody-else' }, today)).toThrow('Unsupported transaction fields');
  });

  test.each(['2025-02-29', '2026-04-31', '2026-13-01', '1999-01-03', '2026-10-17', '10/10/2026'])('rejects invalid or unsupported date %s', date => {
    expect(() => validateInput({ ...transaction, date }, today)).toThrow(LedgerValidationError);
  });

  test('accepts real leap days and inclusive date limits', () => {
    for (const date of ['2024-02-29', '1999-01-04', '2026-10-16']) {
      expect(validateInput({ ...transaction, date }, today).date).toBe(date);
    }
  });

  test('reports all editable problems together', () => {
    try {
      validateInput({ ...transaction, amount: 12, merchant: 'x'.repeat(121), kind: 'refund', category: 'Invalid', notes: 'x'.repeat(1001) }, today);
      throw new Error('Expected validation to fail');
    } catch (error) {
      expect(error).toBeInstanceOf(LedgerValidationError);
      expect((error as LedgerValidationError).issues).toEqual(expect.objectContaining({
        amount: expect.any(String), merchant: expect.any(String), kind: expect.any(String),
        category: expect.any(String), notes: expect.any(String),
      }));
    }
    expect(() => validateInput(null, today)).toThrow('object');
    expect(() => validateInput([], today)).toThrow('object');
  });
});

test('blank merchants normalize and validate; overlong merchants remain invalid', () => {
  expect(validateInput({ ...transaction, merchant: '   ' }, today).merchant).toBe('');
  expect(() => validateInput({ ...transaction, merchant: 'x'.repeat(121) }, today)).toThrow(LedgerValidationError);
});

import { convertMinor, formatMinor, LedgerValidationError, parseMinor } from '../../src/ledger/domain';

describe('Ledger monetary arithmetic', () => {
  test('keeps decimal amounts exact and formats currencies with their own precision', () => {
    expect(parseMinor('00012.30', 'CAD')).toBe(1230);
    expect(parseMinor('0.29', 'USD')).toBe(29);
    expect(parseMinor('1200', 'JPY')).toBe(1200);
    expect(formatMinor(29, 'EUR')).toBe('0.29');
    expect(formatMinor(-1, 'CAD')).toBe('-0.01');
    expect(formatMinor(1200, 'JPY')).toBe('1200');
    expect(formatMinor(0, 'CAD')).toBe('0.00');
    expect(parseMinor('10000000000.00', 'CAD')).toBe(1_000_000_000_000);
  });

  test.each(['0', '-1', '1e3', '1,000', 'NaN', 'Infinity', '0.001', '10000000000.01'])('rejects invalid CAD amount %s', amount => {
    expect(() => parseMinor(amount, 'CAD')).toThrow(LedgerValidationError);
  });

  test('rejects fractional yen and unsafe values', () => {
    expect(() => parseMinor('1.0', 'JPY')).toThrow('0 decimal places');
    expect(() => formatMinor(Number.MAX_SAFE_INTEGER + 1, 'CAD')).toThrow('integer range');
    expect(() => parseMinor('1', 'BTC')).toThrow('Currency');
  });

  test('rounds at exact half boundaries and converts across currency scales', () => {
    expect(convertMinor(1, 'USD', 'CAD', '1.5')).toBe(2);
    expect(convertMinor(1, 'USD', 'CAD', '1.499999999999')).toBe(1);
    expect(convertMinor(100, 'CAD', 'JPY', '109.5')).toBe(110);
    expect(convertMinor(1, 'JPY', 'CAD', '0.005')).toBe(1);
    expect(convertMinor(1000, 'JPY', 'CAD', '0.0091')).toBe(910);
    expect(convertMinor(101, 'CAD', 'CAD', '1')).toBe(101);
    expect(convertMinor(0, 'JPY', 'USD', '0.01')).toBe(0);
  });

  test.each(['0', '-1', '1e-2', '0.1234567890123', 'NaN'])('rejects invalid rate %s', rate => {
    expect(() => convertMinor(100, 'USD', 'CAD', rate)).toThrow(LedgerValidationError);
  });

  test('rejects unsafe conversion results and fractional minor-unit inputs', () => {
    expect(() => convertMinor(Number.MAX_SAFE_INTEGER, 'CAD', 'USD', '2')).toThrow('integer range');
    expect(() => convertMinor(1.5, 'CAD', 'USD', '1')).toThrow('safe integer');
  });
});

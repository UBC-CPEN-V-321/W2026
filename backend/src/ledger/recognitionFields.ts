import { LedgerServiceError, type ReceiptDetail } from './providerTypes';
import { object } from './providerUtils';

export function boundedList(value: unknown, maximum: number, problem: string): unknown[] {
  if (!Array.isArray(value) || value.length > maximum) throw new LedgerServiceError(502, problem);
  return value;
}

export function textField(value: unknown, maximum: number, problem: string): string {
  if (typeof value !== 'string' || value.length > maximum) throw new LedgerServiceError(502, problem);
  return value;
}

export function warnings(value: unknown): string[] {
  const problem = 'The recognition service returned invalid warnings. Please retry.';
  return boundedList(value, 30, problem).map(item => textField(item, 500, problem));
}

export function receiptDetail(value: unknown): ReceiptDetail | undefined {
  if (value == null) return undefined;
  const receipt = object(value);
  const problem = 'Recognition returned an invalid receipt. Please retry.';
  const items = boundedList(receipt.items, 100, problem).map(raw => {
    const item = object(raw);
    return { name: textField(item.name, 100, problem), quantity: textField(item.quantity, 32, problem),
      unitPrice: textField(item.unitPrice, 32, problem) };
  });
  return { subtotal: textField(receipt.subtotal, 32, problem), tax: textField(receipt.tax, 32, problem),
    tip: textField(receipt.tip, 32, problem), items };
}

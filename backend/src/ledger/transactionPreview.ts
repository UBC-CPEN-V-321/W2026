import { randomUUID } from 'node:crypto';
import type { TransactionInput } from './domain';
import { isCardRepayment } from './importPolicy';
import type { Extraction } from './providerTypes';
import { boundedList, receiptDetail, textField, warnings } from './recognitionFields';
import { object } from './providerUtils';

export function transactionPreview(result: Record<string, unknown>): Extraction {
  const rows = boundedList(result.transactions, 200, 'Recognition returned too many or invalid transactions. Try a shorter document.');
  const candidates = rows.map(raw => {
    const row = object(raw);
    // Preserve incomplete drafts for review, and expose only the seven ledger fields.
    const field = (value: unknown) => textField(value, 1000, 'Recognition returned an invalid transaction. Please retry.');
    const input = {
      kind: field(row.kind) as TransactionInput['kind'], amount: field(row.amount), currency: field(row.currency),
      date: field(row.date), merchant: field(row.merchant), category: field(row.category), notes: field(row.notes),
    };
    return { rowId: randomUUID(), input, warnings: warnings(row.warnings) };
  });
  const kept = candidates.filter(row => row.input.kind !== 'income' || !isCardRepayment(row.input.merchant));
  const skipped = candidates.length - kept.length;
  const resultWarnings = warnings(result.warnings);
  if (skipped) resultWarnings.push('Skipped ' + skipped + ' credit-card repayments; repayments are transfers, not income.');
  const receipt = kept.length === 1 ? receiptDetail(result.receipt) : undefined;
  return { candidates: kept, warnings: resultWarnings, ...(receipt ? { receipt } : {}) };
}

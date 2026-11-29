import { LedgerServiceError, type Extraction } from './providerTypes';
import { object } from './providerUtils';
import { transactionPreview } from './transactionPreview';

export function recognitionResult(envelope: Record<string, unknown>): Extraction {
  if (envelope.status !== 'completed' || envelope.error) {
    throw new LedgerServiceError(502, 'Recognition did not finish. Try fewer pages or a clearer image; nothing has been saved.');
  }
  const output = Array.isArray(envelope.output) ? envelope.output : [];
  const content = output.flatMap(item => {
    const message = object(item);
    return message.type === 'message' && Array.isArray(message.content) ? message.content.map(object) : [];
  });
  if (content.some(item => item.type === 'refusal')) throw new LedgerServiceError(422, 'This document could not be processed. Try another document or enter the transaction manually.');
  const text = content.filter(item => item.type === 'output_text').map(item => typeof item.text === 'string' ? item.text : '').join('');
  let result: Record<string, unknown>;
  try { result = object(JSON.parse(text)); }
  catch { throw new LedgerServiceError(502, 'Recognition returned unreadable data. Please retry.'); }
  return transactionPreview(result);
}

import { splitSessionJson } from './splitSessionEvents';
import type { Response } from 'express';
import { MoneyInputError } from './money';
import { isRequestId } from './validation';
import type { SplitSessionRecord } from './splitSessionStore';

export const UNIT_ID = /^[A-Za-z0-9_.:-]{1,80}$/;

export interface SplitSessionOperation {
  operationKey: string;
  sessionId: string;
  groupId: string;
  actorId: string;
  type: 'claim' | 'unclaim' | 'finalize';
  payload: Record<string, unknown>;
  state: 'pending' | 'complete';
  version: number;
  sequence: number;
  expenseId?: string;
  createdAt: string;
}

export function operationJson(session: SplitSessionRecord, operation: SplitSessionRecord['operations'][number]): SplitSessionOperation {
  return {
    operationKey: operation.operationKey, sessionId: session._id.toString(), groupId: session.groupId.toString(),
    actorId: operation.actorId.toString(), type: operation.type, payload: operation.payload,
    state: operation.state, version: operation.version, sequence: operation.sequence,
    ...(operation.expenseId ? { expenseId: operation.expenseId.toString() } : {}), createdAt: operation.createdAt.toISOString(),
  };
}

export function parseVersion(value: unknown): number {
  if (typeof value !== 'number' || !Number.isSafeInteger(value) || value < 0) {
    throw new MoneyInputError('Refresh the split session to load its current version.');
  }
  return value;
}

export function parseOperationKey(value: unknown): string {
  if (!isRequestId(value)) throw new MoneyInputError('A valid operation key is required.');
  return value;
}

export function sameOperationPayload(existing: SplitSessionRecord['operations'][number], type: 'claim' | 'unclaim' | 'finalize', payload: Record<string, unknown>) {
  return existing.type === type && JSON.stringify(existing.payload) === JSON.stringify(payload);
}

export class SplitOperationError extends Error {
  constructor(readonly status: number, message: string, readonly session?: SplitSessionRecord) {
    super(message);
  }
}

export function sendOperationError(res: Response, error: unknown): void {
  if (error instanceof SplitOperationError) {
    const body = error.session ? { error: error.message, session: splitSessionJson(error.session) } : { error: error.message };
    res.status(error.status).json(body);
    return;
  }
  if (!(error instanceof MoneyInputError)) throw error;
  res.status(400).json({ error: error.message });
}

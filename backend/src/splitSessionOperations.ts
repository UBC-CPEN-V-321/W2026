import { EventEmitter } from 'node:events';
import type { Response } from 'express';
import { Types } from 'mongoose';
import { MoneyInputError } from './money';
import { isRequestId } from './validation';
import { SplitSessionModel, type SplitSessionRecord } from './splitSessionStore';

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

export interface SplitSessionUpdate {
  groupId: string;
  sequence: number;
  event: { groupId: string; sessionId: string; sequence: number; type: 'created' | 'claim' | 'unclaim' | 'finalized'; operationKey?: string; actorId: string };
  session: ReturnType<typeof splitSessionJson>;
}

/** Post-commit feed for the Socket.IO adapter. Listeners receive persisted state only. */
export const splitSessionEvents = new EventEmitter();

export function publishSplitSessionUpdate(session: SplitSessionRecord, type: SplitSessionUpdate['event']['type'],
  operationKey?: string, actorId?: string): void {
  const persisted = session.events.find(event => event.sequence === session.sequence);
  try {
    splitSessionEvents.emit('onGroupUpdated', {
      groupId: session.groupId.toString(), sequence: session.sequence,
      event: {
        groupId: session.groupId.toString(), sessionId: session._id.toString(), sequence: session.sequence,
        type, ...(operationKey ? { operationKey } : persisted?.operationKey ? { operationKey: persisted.operationKey } : {}),
        actorId: (actorId ? new Types.ObjectId(actorId) : persisted?.actorId)?.toString() ?? session.createdBy.toString(),
      },
      session: splitSessionJson(session),
    } satisfies SplitSessionUpdate);
  } catch {
    // Delivery is best-effort; the committed snapshot and operation lookup remain authoritative.
  }
}

export function splitSessionJson(session: SplitSessionRecord) {
  return {
    id: session._id.toString(), groupId: session.groupId.toString(), description: session.description,
    amountCents: session.amountCents, taxCents: session.taxCents ?? 0, tipCents: session.tipCents ?? 0,
    currency: session.currency, paidBy: session.paidBy.toString(),
    units: session.units.map(unit => ({ unitId: unit.unitId, description: unit.description, amountCents: unit.amountCents,
      ownerId: unit.ownerId?.toString() ?? null })),
    status: session.status, version: session.version, sequence: session.sequence,
    finalizedExpenseId: session.finalizedExpenseId?.toString() ?? null,
    createdAt: session.createdAt.toISOString(), updatedAt: session.updatedAt.toISOString(),
  };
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

export function currentOperation(session: SplitSessionRecord, operationKey: string, actorId: string) {
  return session.operations.find(operation => operation.operationKey === operationKey && operation.actorId.toString() === actorId);
}

export function findSessionByOperationKey(operationKey: string) {
  return SplitSessionModel.findOne().setOptions({ sanitizeFilter: true })
    .where('operations.operationKey').equals(operationKey).lean<SplitSessionRecord>();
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

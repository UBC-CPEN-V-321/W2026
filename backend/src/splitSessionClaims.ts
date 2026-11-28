import { Types } from 'mongoose';
import { MoneyInputError } from './money';
import { SplitSessionModel, type SplitSessionRecord } from './splitSessionStore';
import {
  currentOperation, findSessionByOperationKey, operationJson, parseOperationKey, parseVersion,
  publishSplitSessionUpdate, sameOperationPayload, splitSessionJson, SplitOperationError, UNIT_ID,
} from './splitSessionOperations';

// While open, each accepted claim/release advances version once. Stop releases
// after this many mutations, leaving at most MAX_UNITS claims and finalization.
export const MAX_REASSIGNMENT_MUTATIONS = 2_000;

interface ClaimPayload extends Record<string, unknown> {
  unitId: string;
  action: 'claim' | 'unclaim';
  version: number;
}

function validateClaim(session: SplitSessionRecord, actorId: string, payload: ClaimPayload) {
  if (session.status !== 'open') throw new SplitOperationError(409, 'This split session is no longer open for claims.', session);
  if (payload.version !== session.version) throw new SplitOperationError(409, 'The split session has changed. Refresh before claiming.', session);
  const unit = session.units.find(item => item.unitId === payload.unitId);
  if (!unit) throw new SplitOperationError(404, 'Receipt item not found.');
  const owner = unit.ownerId?.toString();
  if (payload.action === 'claim') {
    if (owner) throw new SplitOperationError(409, 'This receipt item is already claimed.', session);
    return;
  }
  if (!owner) throw new SplitOperationError(409, 'This receipt item is not claimed.', session);
  if (owner !== actorId) throw new SplitOperationError(403, 'You can only unclaim an item you own.', session);
  if (session.version >= MAX_REASSIGNMENT_MUTATIONS) {
    throw new SplitOperationError(409, 'This split session has reached its reassignment limit. Existing claims can no longer be released; claim the remaining items and finalize the split.', session);
  }
}

function writeClaim(session: SplitSessionRecord, actorId: string, operationKey: string, payload: ClaimPayload) {
  const { version, action: type, unitId } = payload;
  const nextVersion = version + 1;
  const nextSequence = session.sequence + 1;
  const now = new Date();
  return SplitSessionModel.findOneAndUpdate({
    _id: session._id, groupId: session.groupId, status: 'open', version,
    units: { $elemMatch: { unitId: { $eq: unitId }, ownerId: { $eq: type === 'claim' ? null : new Types.ObjectId(actorId) } } },
    'operations.operationKey': { $ne: operationKey },
  }, {
    $set: { 'units.$.ownerId': type === 'claim' ? actorId : null },
    $inc: { version: 1, sequence: 1 },
    $push: {
      operations: { operationKey, actorId, type, payload, state: 'complete', version: nextVersion,
        sequence: nextSequence, createdAt: now },
      events: { sequence: nextSequence, type, operationKey, actorId, occurredAt: now },
    },
  }, { returnDocument: 'after', runValidators: true }).lean<SplitSessionRecord>();
}

function claimResult(session: SplitSessionRecord, operation: SplitSessionRecord['operations'][number]) {
  return { session: splitSessionJson(session), operation: operationJson(session, operation) };
}

async function recoverClaim(session: SplitSessionRecord, actorId: string, operationKey: string, payload: ClaimPayload) {
  const latest = await SplitSessionModel.findById(session._id).lean<SplitSessionRecord>();
  const replay = latest && currentOperation(latest, operationKey, actorId);
  if (latest && replay && sameOperationPayload(replay, payload.action, payload)) return claimResult(latest, replay);
  throw new SplitOperationError(409, 'The split session changed. Refresh before claiming.', latest ?? session);
}

function parseClaim(body: unknown) {
  const fields = body && typeof body === 'object' ? body as Record<string, unknown> : {};
  const version = parseVersion(fields.version);
  const operationKey = parseOperationKey(fields.operationKey);
  const { unitId, action } = fields;
  if (typeof unitId !== 'string' || !UNIT_ID.test(unitId) || (action !== 'claim' && action !== 'unclaim')) {
    throw new MoneyInputError('Choose a valid receipt item and claim or unclaim action.');
  }
  const payload = { unitId, action, version } satisfies ClaimPayload;
  return { operationKey, payload };
}

export async function claimUnit(session: SplitSessionRecord, actorId: string, body: unknown) {
  const { operationKey, payload } = parseClaim(body);
  const { action } = payload;
  const prior = currentOperation(session, operationKey, actorId);
  if (prior) {
    if (!sameOperationPayload(prior, action, payload)) throw new SplitOperationError(409, 'This operation key was already used for different details.', session);
    return claimResult(session, prior);
  }
  if (await findSessionByOperationKey(operationKey)) throw new SplitOperationError(409, 'This operation key has already been used.', session);
  validateClaim(session, actorId, payload);
  const updated = await writeClaim(session, actorId, operationKey, payload);
  if (!updated) return recoverClaim(session, actorId, operationKey, payload);

  publishSplitSessionUpdate(updated, action, operationKey, actorId);
  const operation = currentOperation(updated, operationKey, actorId);
  if (!operation) throw new Error('The recorded claim operation is missing.');
  return claimResult(updated, operation);
}

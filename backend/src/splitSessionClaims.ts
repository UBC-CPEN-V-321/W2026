import { Types } from 'mongoose';
import { parseClaim, validateClaim, type ClaimPayload } from './splitSessionClaimInput';
import { publishSplitSessionUpdate, splitSessionJson } from './splitSessionEvents';
import { currentOperation, findSessionByOperationKey, SplitSessionModel, type SplitSessionRecord } from './splitSessionStore';
import {
  operationJson, sameOperationPayload, SplitOperationError,
} from './splitSessionOperations';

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

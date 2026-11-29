import { MoneyInputError } from './money';
import { parseOperationKey, parseVersion, SplitOperationError, UNIT_ID } from './splitSessionOperations';
import type { SplitSessionRecord } from './splitSessionStore';

// While open, each accepted claim/release advances version once. Stop releases
// after this many mutations, leaving at most MAX_UNITS claims and finalization.
export const MAX_REASSIGNMENT_MUTATIONS = 2_000;

export interface ClaimPayload extends Record<string, unknown> {
  unitId: string;
  action: 'claim' | 'unclaim';
  version: number;
}

export function validateClaim(session: SplitSessionRecord, actorId: string, payload: ClaimPayload) {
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

export function parseClaim(body: unknown) {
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

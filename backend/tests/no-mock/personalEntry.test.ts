import { requiredString } from '../helpers/required';
import request from 'supertest';
import { ExpenseModel, GroupModel } from '../../src/groupStore';
import { useGroupApiFixture } from '../helpers/groupApiFixture';
import { testsRejectInvalidSessions } from '../helpers/sessionRejection';

// Real HTTP routing, session verification and MongoDB. No mocked components.
const f = useGroupApiFixture();
const input = { kind: 'expense', amount: '10.01', currency: 'CAD', date: '2026-01-15', merchant: 'Dinner', category: 'Food', notes: 'Shared receipt' };
const sourceId = 'personal-record-00000001';
function share(auth = f.memberAuth, groupId = f.groupId, body: object = { sourceId, input }): request.Test {
  return request(f.app).post(`/api/groups/${groupId}/shared-entries`).set('Authorization', auth).send(body);
}
function mine(expenseId = f.expenseId, auth = f.memberAuth, groupId = f.groupId): request.Test {
  return request(f.app).get(`/api/groups/${groupId}/expenses/${expenseId}/personal-entry`).set('Authorization', auth);
}
const expenses = () => ExpenseModel.find().sort({ _id: 1 }).lean();
const otherGroup = () => GroupModel.create({ name: 'Other', currency: 'CAD', ownerId: f.ownerId, memberIds: [f.ownerId, f.memberId] });

// Interface GET /api/groups/:groupId/expenses/:expenseId/personal-entry
describe('Unmocked: GET /api/groups/:groupId/expenses/:expenseId/personal-entry', () => {
  testsRejectInvalidSessions((): request.Test => request(f.app).get(`/api/groups/${f.groupId}/expenses/${f.expenseId}/personal-entry`),
    () => f.memberAuth, expenses);

  // Input: the sharing member and the owner each request their personal entry for a shared bill
  // Expected status code: 200
  // Expected behavior: each user gets only their own share; the source ID is returned only to its sharer
  // Expected output: { input } with the member's share as amount and sourcePersonalId; null sourcePersonalId for the owner
  test('Returns only the caller\'s share with preserved metadata', async () => {
    const shared = await share();
    const exported = await mine(requiredString(shared.body.expense.id));
    expect(exported.status).toBe(200);
    const amount = shared.body.expense.shares.find((s: { userId: string }) => s.userId === f.memberId).amountCents;
    expect(exported.body).toMatchObject({ input: { ...input, amount: (amount / 100).toFixed(2) }, sourcePersonalId: sourceId });
    expect((await mine(requiredString(shared.body.expense.id), f.ownerAuth)).body.sourcePersonalId).toBeNull();
  });

  // Input: a member whose allocated share is zero, and a member not in the shares
  // Expected status code: 400; 200 for the payer with the whole share
  // Expected behavior: import uses allocated shares, never payer totals
  // Expected output: error message; amount "10.00" for the owner
  test('Uses allocated shares, never payer totals', async () => {
    await ExpenseModel.updateOne({ _id: f.expenseId }, { $set: { shares: [
      { userId: f.ownerId, amountCents: 1000 }, { userId: f.memberId, amountCents: 0 },
    ] } });
    expect((await mine()).status).toBe(400);
    expect((await mine(f.expenseId, f.ownerAuth)).body.input.amount).toBe('10.00');
    await ExpenseModel.updateOne({ _id: f.expenseId }, { $set: { shares: [{ userId: f.ownerId, amountCents: 1000 }] } });
    expect((await mine()).status).toBe(400);
  });

  // Input: JPY entry with a 120-character merchant, an old bill without a personal entry, and a finalized item split
  // Expected status code: 200
  // Expected behavior: whole-yen shares, long merchants, legacy bills and item allocations keep correct values
  // Expected output: { input } with merchant kept, JPY amount 50 or 51, legacy category "Other"
  test('Keeps correct values for zero-decimal, long, legacy and itemized bills', async () => {
    await GroupModel.updateOne({ _id: f.groupId }, { $set: { currency: 'JPY' } });
    const longMerchant = 'M'.repeat(120);
    const response = await share(f.memberAuth, f.groupId, { sourceId, input: { ...input, amount: '101', currency: 'JPY', merchant: longMerchant } });
    expect(response.status).toBe(201);
    const exported = await mine(requiredString(response.body.expense.id));
    expect(exported.body.input.merchant).toBe(longMerchant);
    expect(exported.body.input.amount).toMatch(/^5[01]$/);
    const legacy = await mine(f.expenseId);
    expect(legacy.body.input).toMatchObject({ amount: '5.00', currency: 'CAD', category: 'Other' });
    expect(legacy.body.input.date).toMatch(/^\d{4}-\d{2}-\d{2}$/);
    await ExpenseModel.updateOne({ _id: f.expenseId }, { $set: { splitSessionId: f.groupId } });
    expect((await mine(f.expenseId)).body.input.amount).toBe('5.00');
  });

  // Input: request by a nonmember, through another group, with invalid or operator-shaped expense IDs, and after removal
  // Expected status code: 404 (an operator in the query string is ignored: 200)
  // Expected behavior: lookups are scoped to the route group and current membership
  // Expected output: error message
  test('Protects the lookup with membership and group scope', async () => {
    expect((await mine(f.expenseId, f.inviteeAuth)).status).toBe(404);
    const other = await otherGroup();
    expect((await mine(f.expenseId, f.memberAuth, requiredString(other.id))).status).toBe(404);
    expect((await mine('invalid')).status).toBe(404);
    expect((await mine(encodeURIComponent('{"$ne":null}'))).status).toBe(404);
    expect((await mine().query({ expenseId: { $ne: null } })).status).toBe(200);
    await GroupModel.updateOne({ _id: f.groupId }, { $pull: { memberIds: f.memberId } });
    expect((await mine()).status).toBe(404);
  });
});

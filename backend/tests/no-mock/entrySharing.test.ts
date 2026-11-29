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
const expenses = () => ExpenseModel.find().sort({ _id: 1 }).lean();
const otherGroup = () => GroupModel.create({ name: 'Other', currency: 'CAD', ownerId: f.ownerId, memberIds: [f.ownerId, f.memberId] });

// Interface POST /api/groups/:groupId/shared-entries
describe('Unmocked: POST /api/groups/:groupId/shared-entries', () => {
  testsRejectInvalidSessions((): request.Test => request(f.app).post(`/api/groups/${f.groupId}/shared-entries`).send({ sourceId, input }),
    () => f.memberAuth, expenses);

  // Input: a member shares a personal CAD 10.01 expense
  // Expected status code: 201
  // Expected behavior: a group bill paid by the member is created and split equally to the cent
  // Expected output: { expense } with createdBy/paidBy = member and personalEntry = { id, input }
  test('Creates an equally split group bill from a personal expense', async () => {
    const response = await share();
    expect(response.status).toBe(201);
    expect(response.body.expense).toMatchObject({ createdBy: f.memberId, paidBy: f.memberId, amountCents: 1001,
      splitMode: 'equal', personalEntry: { id: sourceId, input } });
    expect(response.body.expense.shares.reduce((sum: number, s: { amountCents: number }) => sum + s.amountCents, 0)).toBe(1001);
  });

  // Input: the same entry shared into two groups by the member, and once by the owner
  // Expected status code: 201 for each
  // Expected behavior: an entry is shared once per designated group and per user
  // Expected output: three stored copies
  test('Shares the same entry once per group and per user', async () => {
    const second = await GroupModel.create({ name: 'Second', currency: 'CAD', ownerId: f.ownerId, memberIds: [f.ownerId, f.memberId] });
    expect((await share()).status).toBe(201);
    expect((await share(f.memberAuth, requiredString(second.id))).status).toBe(201);
    expect((await share(f.ownerAuth)).status).toBe(201);
    expect(await ExpenseModel.countDocuments({ 'personalEntry.id': sourceId })).toBe(3);
  });

  // Input: two simultaneous shares, a later retry, then a retry whose amount was edited
  // Expected status code: 201 and 200, 200, then 409
  // Expected behavior: retries are idempotent and an edited source never duplicates or overwrites the copy
  // Expected output: { alreadyShared: true } for the retry
  test('Concurrent and restarted retries are idempotent', async () => {
    const replies = await Promise.all([share(), share()]);
    expect(replies.map(({ status }: { status: number }) => status).sort()).toEqual([200, 201]);
    expect(replies[0].body.expense.id).toBe(replies[1].body.expense.id);
    const replay = await share();
    expect(replay.body.alreadyShared).toBe(true);
    expect((await share(f.memberAuth, f.groupId, { sourceId, input: { ...input, amount: '12.00' } })).status).toBe(409);
    expect(await ExpenseModel.countDocuments({ 'personalEntry.id': sourceId })).toBe(1);
  });

  // Input: share by a nonmember, by a removed member, and into a deleted group
  // Expected status code: 404
  // Expected behavior: nothing is shared
  // Expected output: { error: "Group not found." }
  test('Requires current membership of an active group', async () => {
    expect((await share(f.inviteeAuth)).status).toBe(404);
    const other = await otherGroup();
    await GroupModel.updateOne({ _id: other.id }, { $set: { deletedAt: new Date() } });
    expect((await share(f.memberAuth, requiredString(other.id))).status).toBe(404);
    await GroupModel.updateOne({ _id: f.groupId }, { $pull: { memberIds: f.memberId } });
    expect((await share()).status).toBe(404);
    expect(await ExpenseModel.countDocuments({ 'personalEntry.id': sourceId })).toBe(0);
  });

  // Input: income, a different currency, zero/negative/sub-cent/oversized amount, invalid or future date, unknown category, long notes
  // Expected status code: 400
  // Expected behavior: nothing is shared
  // Expected output: error message
  test.each([
    { kind: 'income' }, { currency: 'USD' }, { amount: '0' }, { amount: '-1' }, { amount: '0.001' },
    { amount: '10000000000.01' }, { date: '2026-02-30' }, { date: '2099-01-01' },
    { category: 'Invalid' }, { notes: 'x'.repeat(1001) },
  ])('Rejects invalid or unsupported personal data: %o', async overrides => {
    expect((await share(f.memberAuth, f.groupId, { sourceId, input: { ...input, ...overrides } })).status).toBe(400);
    expect(await ExpenseModel.countDocuments({ 'personalEntry.id': sourceId })).toBe(0);
  });

  // Input: operator-shaped sourceId, a body that tries to set createdBy/paidBy, and a manual bill using the reserved prefix
  // Expected status code: 400, 201, then 400
  // Expected behavior: identity always comes from the session; the retry namespace is reserved
  // Expected output: { expense } with createdBy/paidBy = member
  test('Rejects invalid identifiers and ignores forged identity', async () => {
    expect((await share(f.memberAuth, f.groupId, { sourceId: { $ne: null }, input })).status).toBe(400);
    const response = await share(f.memberAuth, f.groupId, { sourceId, input, createdBy: f.ownerId, paidBy: f.ownerId });
    expect(response.body.expense.createdBy).toBe(f.memberId);
    expect(response.body.expense.paidBy).toBe(f.memberId);
    const forged = await request(f.app).post(`/api/groups/${f.groupId}/expenses`).set('Authorization', f.ownerAuth).send({
      description: 'Fake', amount: '1', paidBy: f.ownerId, splitMode: 'equal', shares: [{ userId: f.ownerId }], requestId: 'personal-entry-reserved',
    });
    expect(forged.status).toBe(400);
  });

  // Input: personal entry with an empty merchant
  // Expected status code: 201
  // Expected behavior: the blank merchant is stored as blank
  // Expected output: stored personalEntry.input.merchant = ""
  test('Shares an entry with a blank merchant without inventing one', async () => {
    const result = await share(f.memberAuth, f.groupId, { sourceId, input: { ...input, merchant: '' } });
    expect(result.status).toBe(201);
    const stored = await ExpenseModel.findOne({ 'personalEntry.id': sourceId }).lean();
    expect(stored?.personalEntry?.input.merchant).toBe('');
  });
});

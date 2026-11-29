import { requiredString } from '../helpers/required';
import request from 'supertest';
import { ExpenseModel, GroupModel } from '../../src/groupStore';
import { useGroupApiFixture } from '../helpers/groupApiFixture';
import { testsRejectInvalidSessions } from '../helpers/sessionRejection';

// Real HTTP routing, session verification and MongoDB. No mocked components.
const f = useGroupApiFixture();
function mine(expenseId = f.expenseId, auth = f.memberAuth, groupId = f.groupId): request.Test {
  return request(f.app).get(`/api/groups/${groupId}/expenses/${expenseId}/personal-entry`).set('Authorization', auth);
}
function markImported(expenseId = f.expenseId, auth = f.memberAuth, groupId = f.groupId): request.Test {
  return request(f.app).post(`/api/groups/${groupId}/expenses/${expenseId}/personal-entry/imported`).set('Authorization', auth).send({});
}
async function importedInSummary(auth: string) {
  const summary = await request(f.app).get(`/api/groups/${f.groupId}/summary`).set('Authorization', auth);
  return summary.body.expenses[0] as Record<string, unknown>;
}
const expenses = () => ExpenseModel.find().sort({ _id: 1 }).lean();
const otherGroup = () => GroupModel.create({ name: 'Other', currency: 'CAD', ownerId: f.ownerId, memberIds: [f.ownerId, f.memberId] });

// Interface POST /api/groups/:groupId/expenses/:expenseId/personal-entry/imported
describe('Unmocked: POST /api/groups/:groupId/expenses/:expenseId/personal-entry/imported', () => {
  testsRejectInvalidSessions((): request.Test => request(f.app).post(`/api/groups/${f.groupId}/expenses/${f.expenseId}/personal-entry/imported`).send({}),
    () => f.memberAuth, expenses);

  // Input: a member marks their share imported twice
  // Expected status code: 200 for both
  // Expected behavior: the mark is stored once and shown only to that member
  // Expected output: { importedByMe: true }; summary shows importedByMe true for the member and false for the owner
  test('Marks a share imported repeatably and only for that member', async () => {
    expect((await importedInSummary(f.memberAuth)).importedByMe).toBe(false);
    expect((await mine()).body.importedByMe).toBe(false);
    expect((await markImported()).body).toEqual({ importedByMe: true });
    expect((await markImported()).status).toBe(200);
    const stored = await ExpenseModel.findById(f.expenseId).lean();
    expect(stored?.importedBy).toHaveLength(1);
    expect((await mine()).body.importedByMe).toBe(true);
    const own = await importedInSummary(f.memberAuth);
    expect(own.importedByMe).toBe(true);
    expect(own).not.toHaveProperty('importedBy');
    expect((await importedInSummary(f.ownerAuth)).importedByMe).toBe(false);
  });

  // Input: mark imported, then change the bill directly in storage
  // Expected status code: 200
  // Expected behavior: marking does not change the expense revision, and later edits keep the mark
  // Expected output: the same revision before and after
  test('Leaves the expense revision and later edits alone', async () => {
    const before = await importedInSummary(f.memberAuth);
    await markImported();
    const after = await importedInSummary(f.memberAuth);
    expect(after.revision).toBe(before.revision);
    await ExpenseModel.updateOne({ _id: f.expenseId }, { $set: { description: 'Changed' } });
    expect((await importedInSummary(f.memberAuth)).importedByMe).toBe(true);
  });

  // Input: mark by a nonmember, with an invalid ID, through another group, and when the member's share is zero
  // Expected status code: 404, 404, 404, then 400
  // Expected behavior: only a member with a positive share in this group can mark it
  // Expected output: error message
  test('Requires a positive share in this group', async () => {
    expect((await markImported(f.expenseId, f.inviteeAuth)).status).toBe(404);
    expect((await markImported('invalid')).status).toBe(404);
    const other = await otherGroup();
    expect((await markImported(f.expenseId, f.memberAuth, requiredString(other.id))).status).toBe(404);
    await ExpenseModel.updateOne({ _id: f.expenseId }, { $set: { 'shares.$[].amountCents': 0 } });
    expect((await markImported()).status).toBe(400);
  });
});

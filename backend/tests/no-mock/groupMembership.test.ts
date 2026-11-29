import request from 'supertest';
import { ExpenseModel, GroupModel } from '../../src/groupStore';
import { groupState, useMembershipFixture } from '../helpers/groupMembershipFixture';
import { testsRejectInvalidSessions } from '../helpers/sessionRejection';

const { fixture, leave, expectNoAccess } = useMembershipFixture();

// Interface POST /api/groups/:groupId/leave
describe('Unmocked: POST /api/groups/:groupId/leave', () => {
  testsRejectInvalidSessions((): request.Test => request(fixture.app).post(`/api/groups/${fixture.groupId}/leave`), () => fixture.ownerAuth, groupState);

  // Input: a regular member leaves; a second group also contains that member
  // Expected status code: 200, then 404 on a second attempt
  // Expected behavior: only this membership is removed; owner, history and the other group are unchanged
  // Expected output: { deleted: false }
  test('A member leaves without changing ownership, history or another group', async () => {
    const before = await ExpenseModel.findById(fixture.expenseId).lean();
    const other = await GroupModel.create({ name: 'Other group', currency: 'CAD', ownerId: fixture.ownerId,
      memberIds: [fixture.ownerId, fixture.memberId] });
    const result = await leave(fixture.memberAuth);
    expect(result.status).toBe(200);
    expect(result.body).toEqual({ deleted: false });
    const stored = await GroupModel.findById(fixture.groupId).lean();
    expect(stored?.memberIds.map(String)).toEqual([fixture.ownerId]);
    expect(stored?.ownerId.toString()).toBe(fixture.ownerId);
    expect(stored?.deletedAt).toBeUndefined();
    expect(await ExpenseModel.findById(fixture.expenseId).lean()).toEqual(before);
    expect((await GroupModel.findById(other.id))?.memberIds.map(String)).toContain(fixture.memberId);
    await GroupModel.deleteOne({ _id: other._id });
    await expectNoAccess(fixture.memberAuth);
    const summary = await request(fixture.app).get(`/api/groups/${fixture.groupId}/summary`).set('Authorization', fixture.ownerAuth);
    expect(summary.body.totalCents).toBe(1000);
    expect(summary.body.memberShares).toEqual(expect.arrayContaining([{ userId: fixture.memberId, amountCents: 500 }]));
    expect((await leave(fixture.memberAuth)).status).toBe(404);
  });

  // Input: the owner leaves
  // Expected status code: 200
  // Expected behavior: the group is deleted for every member; all invitation paths stop working; expenses are kept
  // Expected output: { deleted: true }
  test('An owner leaving deletes the group and disables its invitations', async () => {
    expect((await leave(fixture.ownerAuth)).body).toEqual({ deleted: true });
    expect((await GroupModel.findById(fixture.groupId))?.deletedAt).toBeTruthy();
    await expectNoAccess(fixture.ownerAuth);
    await expectNoAccess(fixture.memberAuth);
    const invitation = `/api/groups/invitations/${fixture.invitationToken}`;
    expect((await request(fixture.app).get(invitation).set('Authorization', fixture.inviteeAuth)).status).toBe(404);
    expect((await request(fixture.app).post(`${invitation}/accept`).set('Authorization', fixture.inviteeAuth)).status).toBe(404);
    expect((await request(fixture.app).get(`/invite/${fixture.invitationToken}`)).status).toBe(404);
    expect(await ExpenseModel.countDocuments({ groupId: fixture.groupId })).toBe(1);
  });

  // Input: a nonmember tries to leave
  // Expected status code: 404
  // Expected behavior: membership and the group are unchanged
  // Expected output: { error: "Group not found." }
  test('A nonmember cannot leave or delete the group', async () => {
    expect((await leave(fixture.inviteeAuth)).status).toBe(404);
    expect((await GroupModel.findById(fixture.groupId))?.memberIds).toHaveLength(2);
    expect((await GroupModel.findById(fixture.groupId))?.deletedAt).toBeUndefined();
  });

  // Input: a former member accepts an invitation that is still active
  // Expected status code: 200
  // Expected behavior: the former member joins again
  // Expected output: { group } with memberCount 2
  test('A former member can join again through an active invitation', async () => {
    await leave(fixture.memberAuth);
    const joined = await request(fixture.app).post(`/api/groups/invitations/${fixture.invitationToken}/accept`)
      .set('Authorization', fixture.memberAuth);
    expect(joined.status).toBe(200);
    expect(joined.body.group.memberCount).toBe(2);
  });
});

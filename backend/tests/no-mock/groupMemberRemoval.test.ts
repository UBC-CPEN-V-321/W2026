import request from 'supertest';
import { ExpenseModel, GroupInvitationModel, GroupModel } from '../../src/groupStore';
import { hashToken } from '../../src/session';
import { groupState, useMembershipFixture } from '../helpers/groupMembershipFixture';
import { testsRejectInvalidSessions } from '../helpers/sessionRejection';

const { fixture, leave, remove, expectNoAccess } = useMembershipFixture();

// Interface DELETE /api/groups/:groupId/members/:memberId
describe('Unmocked: DELETE /api/groups/:groupId/members/:memberId', () => {
  testsRejectInvalidSessions((): request.Test => request(fixture.app).delete(`/api/groups/${fixture.groupId}/members/${fixture.memberId}`),
    () => fixture.ownerAuth, groupState);

  // Input: the owner removes a member, then retries
  // Expected status code: 204 for both
  // Expected behavior: the member loses access; expenses and the owner are unchanged
  // Expected output: empty body
  test('Only the owner removes a member and retries are harmless', async () => {
    const before = await ExpenseModel.findById(fixture.expenseId).lean();
    expect((await remove(fixture.ownerAuth)).status).toBe(204);
    expect((await remove(fixture.ownerAuth)).status).toBe(204);
    expect((await GroupModel.findById(fixture.groupId))?.memberIds.map(String)).toEqual([fixture.ownerId]);
    expect(await ExpenseModel.findById(fixture.expenseId).lean()).toEqual(before);
    await expectNoAccess(fixture.memberAuth);
  });

  // Input: a regular member tries to remove the owner and themselves
  // Expected status code: 403
  // Expected behavior: the roster is unchanged
  // Expected output: error message
  test('A regular member cannot remove anyone', async () => {
    for (const id of [fixture.ownerId, fixture.memberId]) expect((await remove(fixture.memberAuth, id)).status).toBe(403);
    expect((await GroupModel.findById(fixture.groupId))?.memberIds).toHaveLength(2);
  });

  // Input: a nonmember tries to remove a member
  // Expected status code: 404
  // Expected behavior: the roster is not disclosed or changed
  // Expected output: { error: "Group not found." }
  test('A nonmember cannot probe or modify the roster', async () => {
    expect((await remove(fixture.inviteeAuth)).status).toBe(404);
    expect((await GroupModel.findById(fixture.groupId))?.memberIds).toHaveLength(2);
  });

  // Input: malformed member ID
  // Expected status code: 400
  // Expected behavior: the roster is unchanged
  // Expected output: error message
  test.each(['invalid', '00000000000000000000000g'])('Rejects malformed member ID %s', async id => {
    expect((await remove(fixture.ownerAuth, id)).status).toBe(400);
    expect((await GroupModel.findById(fixture.groupId))?.memberIds).toHaveLength(2);
  });

  // Input: the owner names their own ID
  // Expected status code: 400
  // Expected behavior: the owner cannot leave through this endpoint; the group stays active
  // Expected output: error message
  test('The owner cannot remove themselves', async () => {
    expect((await remove(fixture.ownerAuth, fixture.ownerId)).status).toBe(400);
    expect((await GroupModel.findById(fixture.groupId))?.deletedAt).toBeUndefined();
  });

  // Input: remove a member who created an invitation
  // Expected status code: 204
  // Expected behavior: that member's invitations stop working; the owner's invitation still works
  // Expected output: preview of the member's token returns 404, owner's token returns 200
  test('Removing an inviter invalidates only their invitations', async () => {
    const token = 'm'.repeat(43);
    await GroupInvitationModel.create({ groupId: fixture.groupId, inviterId: fixture.memberId,
      tokenHash: hashToken(token), expiresAt: new Date(Date.now() + 86400000) });
    expect((await remove(fixture.ownerAuth)).status).toBe(204);
    expect((await request(fixture.app).get(`/api/groups/invitations/${token}`).set('Authorization', fixture.inviteeAuth)).status).toBe(404);
    expect((await request(fixture.app).post(`/api/groups/invitations/${token}/accept`).set('Authorization', fixture.inviteeAuth)).status).toBe(404);
    expect((await request(fixture.app).get(`/api/groups/invitations/${fixture.invitationToken}`).set('Authorization', fixture.inviteeAuth)).status).toBe(200);
  });

  // Input: owner removes a member while that member leaves at the same time
  // Expected status code: 204 for removal; 200 or 404 for the departure
  // Expected behavior: the owner is never removed and the member is not restored
  // Expected output: the group keeps only the owner
  test('Concurrent removal and departure never remove the owner', async () => {
    const responses = await Promise.all([remove(fixture.ownerAuth), leave(fixture.memberAuth)]);
    expect(responses[0].status).toBe(204);
    expect([200, 404]).toContain(responses[1].status);
    expect((await GroupModel.findById(fixture.groupId))?.memberIds.map(String)).toEqual([fixture.ownerId]);
    expect((await GroupModel.findById(fixture.groupId))?.deletedAt).toBeUndefined();
  });
});

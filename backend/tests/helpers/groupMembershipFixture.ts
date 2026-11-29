import request from 'supertest';
import { ExpenseModel, GroupInvitationModel, GroupModel } from '../../src/groupStore';
import { useGroupApiFixture } from './groupApiFixture';

export const groupState = () => Promise.all([
  GroupModel.find().lean(), GroupInvitationModel.find().lean(), ExpenseModel.find().lean(),
]);

export function useMembershipFixture() {
  const fixture = useGroupApiFixture();
  const leave = (auth: string): request.Test => request(fixture.app)
    .post(`/api/groups/${fixture.groupId}/leave`).set('Authorization', auth);
  const remove = (auth: string, memberId = fixture.memberId): request.Test => request(fixture.app)
    .delete(`/api/groups/${fixture.groupId}/members/${memberId}`).set('Authorization', auth);

  async function expectNoAccess(auth: string) {
    expect((await request(fixture.app).get('/api/groups').set('Authorization', auth)).body.groups).toEqual([]);
    for (const path of ['summary', 'snapshot']) {
      expect((await request(fixture.app).get(`/api/groups/${fixture.groupId}/${path}`).set('Authorization', auth)).status).toBe(404);
    }
    expect((await request(fixture.app).post(`/api/groups/${fixture.groupId}/invitations`).set('Authorization', auth)).status).toBe(404);
    expect((await request(fixture.app).put(`/api/groups/${fixture.groupId}/name`).set('Authorization', auth).send({ name: 'Not allowed' })).status).toBe(404);
    expect((await request(fixture.app).post(`/api/groups/${fixture.groupId}/expenses`).set('Authorization', auth).send({})).status).toBe(404);
    expect((await remove(auth)).status).toBe(404);
  }

  return { fixture, leave, remove, expectNoAccess };
}

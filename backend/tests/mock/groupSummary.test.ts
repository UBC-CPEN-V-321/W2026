import request from 'supertest';
import { ExpenseModel, GroupModel } from '../../src/groupStore';
import { databaseFailure, expectDatabaseError, useGroupApiFixture } from '../helpers/groupApiFixture';

// Mocked component: MongoDB group and expense model calls are replaced with jest spies that reject or return null.
const fixture = useGroupApiFixture();

beforeEach(() => {
  jest.spyOn(console, 'error').mockImplementation(() => undefined);
});

// Interface GET /api/groups
describe('Mocked: GET /api/groups', () => {
  // Input: valid session; mock: the group list query rejects
  // Expected status code: 500
  // Expected behavior: a failure is not reported as an empty list
  // Expected output: { error: "Something went wrong. Please try again." } without a groups field
  test('Reports a database failure instead of an empty list', async () => {
    const query = GroupModel.find();
    jest.spyOn(query, 'exec').mockRejectedValueOnce(databaseFailure());
    const find = jest.spyOn(GroupModel, 'find').mockReturnValueOnce(query);
    const response = await request(fixture.app).get('/api/groups').set('Authorization', fixture.ownerAuth);
    expectDatabaseError(response);
    expect(find).toHaveBeenCalledTimes(1);
    expect(response.body).not.toHaveProperty('groups');
  });
});

// Interface GET /api/groups/:groupId/summary
describe('Mocked: GET /api/groups/:groupId/summary', () => {

  // Input: MongoDB returns an empty facet result or an unrepresentable total.
  // Expected status code: 200 or 422.
  // Expected behavior: provide empty collections for an empty group and reject unsafe totals.
  // Expected output: a zero summary or a range diagnostic.
  test.each([false, true])('validates the aggregate result; overflow=%s', async overflow => {
    const query = ExpenseModel.aggregate();
    jest.spyOn(query, 'exec').mockResolvedValueOnce(overflow ? [{ totals: [{ totalCents: 2 ** 53 }] }] : []);
    jest.spyOn(ExpenseModel, 'aggregate').mockReturnValueOnce(query);
    const response = await request(fixture.app).get(`/api/groups/${fixture.groupId}/summary`).set('Authorization', fixture.ownerAuth);
    expect(response.status).toBe(overflow ? 422 : 200);
    if (overflow) expect(response.body.error).toContain('integer range');
    else expect(response.body).toMatchObject({ totalCents: 0, memberShares: [], expenses: [] });
  });

  // Input: a group member; mock: the membership lookup rejects
  // Expected status code: 500
  // Expected behavior: no aggregation is attempted and no summary is disclosed
  // Expected output: { error: "Something went wrong. Please try again." }
  test('Does not read expenses when membership cannot be established', async () => {
    const query = GroupModel.findOne();
    jest.spyOn(query, 'exec').mockRejectedValueOnce(databaseFailure());
    jest.spyOn(GroupModel, 'findOne').mockReturnValueOnce(query);
    const aggregate = jest.spyOn(ExpenseModel, 'aggregate');
    const response = await request(fixture.app).get(`/api/groups/${fixture.groupId}/summary`).set('Authorization', fixture.ownerAuth);
    expectDatabaseError(response);
    expect(aggregate).not.toHaveBeenCalled();
    expect(response.body).not.toHaveProperty('expenses');
  });

  // Input: a group member; mock: the totals aggregation rejects
  // Expected status code: 500
  // Expected behavior: zero totals are never substituted; the stored bill is unchanged
  // Expected output: { error: "Something went wrong. Please try again." } without totalCents
  test('Does not substitute zero totals for a failed aggregation', async () => {
    const query = ExpenseModel.aggregate();
    jest.spyOn(query, 'exec').mockRejectedValueOnce(databaseFailure());
    const aggregate = jest.spyOn(ExpenseModel, 'aggregate').mockReturnValueOnce(query);
    const response = await request(fixture.app).get(`/api/groups/${fixture.groupId}/summary`).set('Authorization', fixture.memberAuth);
    expectDatabaseError(response);
    expect(aggregate).toHaveBeenCalledTimes(1);
    expect(response.body).not.toHaveProperty('totalCents');
    expect((await ExpenseModel.findById(fixture.expenseId))?.amountCents).toBe(1000);
  });

  // Input: malformed or operator-shaped group IDs; mock: a spy on the group lookup
  // Expected status code: 404
  // Expected behavior: invalid IDs are rejected without any database query
  // Expected output: { error: "Group not found." }
  test.each(['invalid', encodeURIComponent('{"$ne":null}'), '000000000000000000000000x'])('Rejects group ID %s without a query', async id => {
    const query = jest.spyOn(GroupModel, 'findOne');
    const response = await request(fixture.app).get(`/api/groups/${id}/summary`).set('Authorization', fixture.ownerAuth);
    expect(response.status).toBe(404);
    expect(query).not.toHaveBeenCalled();
  });
});

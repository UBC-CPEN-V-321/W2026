import request from 'supertest';
import { ExpenseModel } from '../../src/groupStore';
import { databaseFailure, expectDatabaseError, useGroupApiFixture } from '../helpers/groupApiFixture';

// Mocked component: MongoDB group and expense model calls are replaced with jest spies that reject or return null.
const fixture = useGroupApiFixture();

beforeEach(() => {
  jest.spyOn(console, 'error').mockImplementation(() => undefined);
});

function bill() {
  return {
    description: 'New dinner', amount: '12.00', paidBy: fixture.ownerId, splitMode: 'equal',
    shares: [{ userId: fixture.ownerId }, { userId: fixture.memberId }], requestId: 'new-expense-api-request',
  };
}
const editUrl = () => `/api/groups/${fixture.groupId}/expenses/${fixture.expenseId}`;

// Interface POST /api/groups/:groupId/expenses
describe('Mocked: POST /api/groups/:groupId/expenses', () => {
  // Input: valid equal-split bill submitted twice; mock: the first insert rejects
  // Expected status code: 500, then 201
  // Expected behavior: the failed attempt saves nothing; the retry saves one bill
  // Expected output: { expense } with amountCents 1200 split 600/600
  test('Persists one bill when a failed save is retried', async () => {
    const create = jest.spyOn(ExpenseModel, 'create').mockRejectedValueOnce(databaseFailure());
    const submit = (): request.Test => request(fixture.app).post(`/api/groups/${fixture.groupId}/expenses`).set('Authorization', fixture.ownerAuth).send(bill());
    expectDatabaseError(await submit());
    expect(await ExpenseModel.countDocuments()).toBe(1);
    const retry = await submit();
    expect(retry.status).toBe(201);
    expect(retry.body.expense).toMatchObject({ amountCents: 1200, currency: 'CAD', createdBy: fixture.ownerId });
    expect(retry.body.expense.shares).toEqual(expect.arrayContaining([
      { userId: fixture.ownerId, amountCents: 600 }, { userId: fixture.memberId, amountCents: 600 },
    ]));
    expect(create).toHaveBeenCalledTimes(2);
    expect(await ExpenseModel.countDocuments()).toBe(2);
  });

  // Input: valid bill; mock: the insert reports a duplicate key but the replay lookup finds nothing
  // Expected status code: 500
  // Expected behavior: no successful replay is invented and nothing is saved
  // Expected output: { error: "Something went wrong. Please try again." } without an expense
  test('Does not acknowledge a duplicate without a stored result', async () => {
    jest.spyOn(ExpenseModel, 'create').mockRejectedValueOnce(Object.assign(databaseFailure(), { code: 11000 }));
    const response = await request(fixture.app).post(`/api/groups/${fixture.groupId}/expenses`).set('Authorization', fixture.ownerAuth).send(bill());
    expectDatabaseError(response);
    expect(response.body).not.toHaveProperty('expense');
    expect(await ExpenseModel.countDocuments()).toBe(1);
  });

  // Input: custom split that does not add up; mock: the insert would reject if reached
  // Expected status code: 400
  // Expected behavior: validation happens before any write
  // Expected output: error mentioning "add up exactly"
  test('Validates allocations before attempting a write', async () => {
    const create = jest.spyOn(ExpenseModel, 'create').mockRejectedValueOnce(databaseFailure());
    const response = await request(fixture.app).post(`/api/groups/${fixture.groupId}/expenses`).set('Authorization', fixture.ownerAuth)
      .send({ ...bill(), splitMode: 'custom', shares: [{ userId: fixture.ownerId, amount: '11.99' }] });
    expect(response.status).toBe(400);
    expect(response.body.error).toContain('add up exactly');
    expect(create).not.toHaveBeenCalled();
    expect(await ExpenseModel.countDocuments()).toBe(1);
  });
});

// Interface PUT /api/groups/:groupId/expenses/:expenseId
describe('Mocked: PUT /api/groups/:groupId/expenses/:expenseId', () => {
  // Input: owner edits the stored bill at revision 0; mock: the conditional write rejects
  // Expected status code: 500
  // Expected behavior: amount, shares, creator, revision and timestamps are unchanged
  // Expected output: { error: "Something went wrong. Please try again." }
  test('Preserves the entire expense when an edit fails', async () => {
    const before = await ExpenseModel.findById(fixture.expenseId).lean();
    const update = jest.spyOn(ExpenseModel, 'findOneAndUpdate').mockRejectedValueOnce(databaseFailure());
    const response = await request(fixture.app).put(editUrl()).set('Authorization', fixture.ownerAuth).send({ ...bill(), revision: 0 });
    expectDatabaseError(response);
    expect(update).toHaveBeenCalledTimes(1);
    expect(await ExpenseModel.findById(fixture.expenseId).lean()).toEqual(before);
  });

  // Input: authorized edit at revision 0; mock: the conditional write matches no current revision
  // Expected status code: 409
  // Expected behavior: a concurrent change is reported instead of being overwritten
  // Expected output: error mentioning "changed since you opened" without an expense
  test('Reports a concurrent modification instead of overwriting it', async () => {
    jest.spyOn(ExpenseModel, 'findOneAndUpdate').mockResolvedValueOnce(null);
    const response = await request(fixture.app).put(editUrl()).set('Authorization', fixture.ownerAuth).send({ ...bill(), revision: 0 });
    expect(response.status).toBe(409);
    expect(response.body.error).toContain('changed since you opened');
    expect(response.body).not.toHaveProperty('expense');
    const stored = await ExpenseModel.findById(fixture.expenseId);
    expect(stored?.amountCents).toBe(1000);
    expect(stored?.__v).toBe(0);
  });

  // Input: a member edits the owner's bill; mock: the write would reject if reached
  // Expected status code: 403
  // Expected behavior: permission is checked before any write
  // Expected output: error mentioning "creator or group owner"
  test('Checks edit permission before attempting a write', async () => {
    const update = jest.spyOn(ExpenseModel, 'findOneAndUpdate').mockRejectedValueOnce(databaseFailure());
    const response = await request(fixture.app).put(editUrl()).set('Authorization', fixture.memberAuth).send({ ...bill(), revision: 0 });
    expect(response.status).toBe(403);
    expect(response.body.error).toContain('creator or group owner');
    expect(update).not.toHaveBeenCalled();
    expect((await ExpenseModel.findById(fixture.expenseId))?.amountCents).toBe(1000);
  });
});

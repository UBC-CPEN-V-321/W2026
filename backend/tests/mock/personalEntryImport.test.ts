import request from 'supertest';
import { ExpenseModel, GroupModel } from '../../src/groupStore';
import { databaseFailure, expectDatabaseError, failNextFindOne, useGroupApiFixture } from '../helpers/groupApiFixture';

// Mocked component: MongoDB group and expense model calls are replaced with jest spies that reject.
const f = useGroupApiFixture();
const mine = (): request.Test => request(f.app).get(`/api/groups/${f.groupId}/expenses/${f.expenseId}/personal-entry`).set('Authorization', f.memberAuth);
const markImported = (): request.Test => request(f.app).post(`/api/groups/${f.groupId}/expenses/${f.expenseId}/personal-entry/imported`)
  .set('Authorization', f.memberAuth).send({});

beforeEach(() => { jest.spyOn(console, 'error').mockImplementation(() => undefined); });

// Interface GET /api/groups/:groupId/expenses/:expenseId/personal-entry
describe('Mocked: GET /api/groups/:groupId/expenses/:expenseId/personal-entry', () => {
  // Input: a member with a share requests their entry; mock: the expense lookup rejects
  // Expected status code: 500
  // Expected behavior: a failure is not reported as a missing expense
  // Expected output: { error: "Something went wrong. Please try again." } without an input field
  test('Reports a failed expense lookup', async () => {
    failNextFindOne(ExpenseModel);
    const response = await mine();
    expectDatabaseError(response);
    expect(response.body).not.toHaveProperty('input');
  });

  // Input: a member requests their entry; mock: the group membership lookup rejects
  // Expected status code: 500
  // Expected behavior: no expense data is read
  // Expected output: { error: "Something went wrong. Please try again." }
  test('Reads no expense when membership cannot be read', async () => {
    failNextFindOne(GroupModel);
    const lookup = jest.spyOn(ExpenseModel, 'findOne');
    expectDatabaseError(await mine());
    expect(lookup).not.toHaveBeenCalled();
  });
});

// Interface POST /api/groups/:groupId/expenses/:expenseId/personal-entry/imported
describe('Mocked: POST /api/groups/:groupId/expenses/:expenseId/personal-entry/imported', () => {
  // Input: a member with a positive share; mock: the importedBy write rejects
  // Expected status code: 500
  // Expected behavior: the share is not reported as imported
  // Expected output: { error: "Something went wrong. Please try again." }; importedBy stays empty
  test('Does not report an import mark that was not stored', async () => {
    jest.spyOn(ExpenseModel, 'updateOne').mockRejectedValueOnce(databaseFailure());
    const response = await markImported();
    expectDatabaseError(response);
    expect(response.body).not.toHaveProperty('importedByMe');
    expect((await ExpenseModel.findById(f.expenseId).lean())?.importedBy ?? []).toHaveLength(0);
  });

  // Input: a member with a positive share; mock: the expense lookup rejects
  // Expected status code: 500
  // Expected behavior: no write is attempted
  // Expected output: { error: "Something went wrong. Please try again." }
  test('Writes nothing when the expense cannot be read', async () => {
    failNextFindOne(ExpenseModel);
    const write = jest.spyOn(ExpenseModel, 'updateOne');
    expectDatabaseError(await markImported());
    expect(write).not.toHaveBeenCalled();
  });
});

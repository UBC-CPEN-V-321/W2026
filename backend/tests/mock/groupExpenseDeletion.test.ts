import request from 'supertest';
import { ExpenseModel } from '../../src/groupStore';
import { databaseFailure, expectDatabaseError, useGroupApiFixture } from '../helpers/groupApiFixture';

// Mocked component: MongoDB group and expense model calls are replaced with jest spies that reject or return null.
const fixture = useGroupApiFixture();

beforeEach(() => {
  jest.spyOn(console, 'error').mockImplementation(() => undefined);
});

const editUrl = () => `/api/groups/${fixture.groupId}/expenses/${fixture.expenseId}`;

// Interface DELETE /api/groups/:groupId/expenses/:expenseId
describe('Mocked: DELETE /api/groups/:groupId/expenses/:expenseId', () => {
  // Input: owner deletes at revision 0; mock: the delete write rejects
  // Expected status code: 500
  // Expected behavior: the bill remains and deletion is not reported
  // Expected output: { error: "Something went wrong. Please try again." }
  test('Keeps the expense when deletion fails', async () => {
    jest.spyOn(ExpenseModel, 'deleteOne').mockRejectedValueOnce(databaseFailure());
    const response = await request(fixture.app).delete(`${editUrl()}?revision=0`).set('Authorization', fixture.ownerAuth);
    expectDatabaseError(response);
    expect(await ExpenseModel.findById(fixture.expenseId)).not.toBeNull();
  });

  // Input: owner deletes at revision 0; mock: the conditional delete removes nothing (changed concurrently)
  // Expected status code: 409
  // Expected behavior: a concurrent change is reported instead of a silent success
  // Expected output: error mentioning "changed"
  test('Reports a concurrent change instead of a deletion', async () => {
    jest.spyOn(ExpenseModel, 'deleteOne').mockResolvedValueOnce({ acknowledged: true, deletedCount: 0 });
    const response = await request(fixture.app).delete(`${editUrl()}?revision=0`).set('Authorization', fixture.ownerAuth);
    expect(response.status).toBe(409);
    expect(response.body.error).toContain('changed');
    expect(await ExpenseModel.findById(fixture.expenseId)).not.toBeNull();
  });

  // Input: owner deletes at revision 0; mock: the expense lookup rejects
  // Expected status code: 500
  // Expected behavior: no delete is attempted
  // Expected output: { error: "Something went wrong. Please try again." }
  test('Does not delete when the expense cannot be read', async () => {
    const query = ExpenseModel.findOne();
    jest.spyOn(query, 'exec').mockRejectedValueOnce(databaseFailure());
    jest.spyOn(ExpenseModel, 'findOne').mockReturnValueOnce(query);
    const remove = jest.spyOn(ExpenseModel, 'deleteOne');
    expectDatabaseError(await request(fixture.app).delete(`${editUrl()}?revision=0`).set('Authorization', fixture.ownerAuth));
    expect(remove).not.toHaveBeenCalled();
  });
});

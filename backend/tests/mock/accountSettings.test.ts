import { original, login, patch, setup } from '../helpers/mockAccountSettings';
import { required } from '../helpers/required';
import request from 'supertest';
import { createApp } from '../../src/app';
import { mongoUserStore, UserModel } from '../../src/userStore';

describe('Mocked: DELETE /api/users/me', () => {
  // Input: a signed-in caller supplies a different user ID; the user store rejects deletion.
  // Expected: 500 with a generic error. Only the caller's ID reaches the store and the session remains usable.
  test('reports deletion failure for the authenticated account', async () => {
    const { app, auth, stores } = await setup();
    const caller = required(stores.userList[0]);
    const remove = jest.spyOn(stores.users, 'deleteAccount').mockRejectedValueOnce(new Error('write failed'));
    const response = await request(app).delete('/api/users/me').set('Authorization', auth).send({ userId: 'other' });
    expect(response.status).toBe(500);
    expect(response.body).toEqual({ error: 'Something went wrong. Please try again.' });
    expect(remove.mock.calls).toEqual([[caller.id]]);
    const profile = await request(app).get('/api/users/me').set('Authorization', auth).expect(200);
    expect(profile.body.user.id).toBe(caller.id);
  });
});

// Mocked components: the user and session stores, including injected write failures.
describe('Mocked: PATCH /api/users/me profile', () => {
  // Input: a valid profile update with an invalid stored ID or a failed MongoDB conditional write.
  // Expected status code: 401, 409 or 500.
  // Expected behavior: preserve the existing profile when its update fails.
  // Expected output: error without user data.
  test.each([
    { outcome: 'bad ID', code: undefined, status: 401 },
    { outcome: 'duplicate', code: 11000, status: 409 },
    { outcome: 'unavailable', code: 42, status: 500 },
  ])('handles a MongoDB update failure: $outcome', async ({ code, status }) => {
    const { stores, auth } = await setup();
    const persisted = required(stores.userList[0]);
    const id = code === undefined ? persisted.id : '000000000000000000000001';
    const app = createApp({ sessions: stores.sessions, users: { ...mongoUserStore, findById: () => Promise.resolve({ ...persisted, id }) } });
    if (code !== undefined) {
      const query = UserModel.findByIdAndUpdate();
      jest.spyOn(query, 'exec').mockRejectedValueOnce(Object.assign(new Error('write failed'), { code }));
      jest.spyOn(UserModel, 'findByIdAndUpdate').mockReturnValueOnce(query);
    }
    try {
      const response = await patch(app, auth, { displayName: 'Changed' });
      expect(response.status).toBe(status);
      expect(response.body).not.toHaveProperty('user');
    } finally { jest.restoreAllMocks(); }
  });

  // Input: a confirmation without edits, a disappearing account or a legacy account without sign-in credentials.
  // Expected status code: 400, 401 and 403.
  // Expected behavior: refuse an empty edit or an edit that cannot be authorized.
  // Expected output: diagnostic and no profile changes.
  test('rejects no-op edits and unavailable accounts', async () => {
    const { stores, app, auth } = await setup();
    expect((await patch(app, auth, { currentPassword: original.password })).status).toBe(400);
    jest.spyOn(stores.users, 'update').mockResolvedValueOnce(null);
    expect((await patch(app, auth, { displayName: 'Updated' })).status).toBe(401);
    delete required(stores.userList[0]).passwordHash;
    expect((await patch(app, auth, { newPassword: 'another password', currentPassword: original.password })).status).toBe(403);
    expect(stores.userList[0]?.displayName).toBe(original.username);
  });

  // Input: display name with extra spaces and a phone number
  // Expected status code: 200
  // Expected behavior: fields are normalized and a refresh returns the same account; credentials are never exposed
  // Expected output: { user } with displayName "Updated Name"
  test('Saves normalized profile fields', async () => {
    const { app, auth } = await setup();
    const changes = { displayName: '  Updated   Name ', phoneNumber: '+852 6123 4567' };
    const updated = await patch(app, auth, changes);
    expect(updated.status).toBe(200);
    expect(updated.body.user).toMatchObject({ ...changes, displayName: 'Updated Name' });
    const refreshed = await request(app).get('/api/users/me').set('Authorization', auth);
    expect(refreshed.body).toEqual(updated.body);
    expect(JSON.stringify(updated.body)).not.toContain('passwordHash');
  });

  // Input: empty body, another user's ID, blank name, bad email/phone, external or malformed avatar, short password
  // Expected status code: 400
  // Expected behavior: the account is unchanged
  // Expected output: error message
  test.each([{}, { id: 'another-user' }, { displayName: '' }, { email: 'bad' }, { phoneNumber: '123' },
    { phoneNumber: 123456789 }, { phoneNumber: '1234567890123456' }, { phoneNumber: '(123) 45A-6789' },
    { displayName: 'invalid\u007fname' },
    { avatarDataUrl: 'https://external.example/photo.jpg' }, { avatarDataUrl: 'data:image/jpeg;base64,YWJj' },
    { avatarDataUrl: 'data:image/jpeg;base64,/9j/' }, { avatarDataUrl: 'data:image/jpeg;base64,ANj/2Q==' },
    { avatarDataUrl: 'data:image/jpeg;base64,/9j/2R==' }, { avatarDataUrl: 'a'.repeat(180001) },
    { newPassword: 'short' }])('Rejects invalid updates %#', async changes => {
    const { app, auth, stores } = await setup();
    const before = JSON.stringify(stores.userList);
    const res = await patch(app, auth, changes);
    expect(res.status).toBe(400);
    expect(JSON.stringify(stores.userList)).toBe(before);
  });

  // Input: retired timeZone or defaultCurrency together with a valid display name
  // Expected status code: 400
  // Expected behavior: the whole update is rejected atomically
  // Expected output: error message
  test.each([{ timeZone: 'Asia/Hong_Kong' }, { defaultCurrency: 'USD' }])('Rejects retired account settings: %j', async retired => {
    const { app, auth, stores } = await setup();
    const before = structuredClone(stores.userList);
    const res = await patch(app, auth, { displayName: 'Must not be saved', ...retired });
    expect(res.status).toBe(400);
    expect(stores.userList).toEqual(before);
  });

  // Input: update without a session, then with one while another account exists
  // Expected status code: 401, then 200
  // Expected behavior: only the session's own account can change
  // Expected output: the other account keeps its name
  test('Requires a session and never changes another user', async () => {
    const { app, auth, stores } = await setup();
    const other = await stores.users.create({ email: 'other@example.com', displayName: 'Other' });
    expect((await request(app).patch('/api/users/me').send({ displayName: 'Changed' })).status).toBe(401);
    expect((await patch(app, auth, { displayName: 'Changed' })).status).toBe(200);
    expect((await stores.users.findById(other.id))?.displayName).toBe('Other');
  });

  // Input: a display-name change while another session exists
  // Expected status code: 200
  // Expected behavior: ordinary profile changes keep other sessions
  // Expected output: the other session still reads the account
  test('Ordinary profile changes preserve other sessions', async () => {
    const { app, auth } = await setup();
    const otherToken = (await login(app)).body.token as string;
    expect((await patch(app, auth, { displayName: 'New Name' })).status).toBe(200);
    expect((await request(app).get('/api/users/me').set('Authorization', `Bearer ${otherToken}`)).status).toBe(200);
  });

  // Input: an 18 KB JPEG photo, an empty photo, then a 200 KB payload
  // Expected status code: 200, 200, then 413
  // Expected behavior: photos are bounded and can be cleared
  // Expected output: stored avatarDataUrl equals the photo, then ""
  test('Bounds avatar payloads and permits clearing a photo', async () => {
    const { app, auth, stores } = await setup();
    // Only the transport envelope and JPEG boundary validation are under test here.
    const jpeg = Buffer.concat([Buffer.from([0xff, 0xd8]), Buffer.alloc(18000), Buffer.from([0xff, 0xd9])]);
    const photo = `data:image/jpeg;base64,${jpeg.toString('base64')}`;
    expect((await patch(app, auth, { avatarDataUrl: photo })).status).toBe(200);
    expect(required(stores.userList[0]).avatarDataUrl).toBe(photo);
    expect((await patch(app, auth, { avatarDataUrl: '' })).status).toBe(200);
    expect(required(stores.userList[0]).avatarDataUrl).toBe('');
    expect((await patch(app, auth, { avatarDataUrl: 'x'.repeat(200000) })).status).toBe(413);
  });
});

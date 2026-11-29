import { original, login, patch, setup } from '../helpers/mockAccountSettings';
import { required } from '../helpers/required';
import request from 'supertest';
import { createApp } from '../../src/app';
import { memoryStores } from '../helpers/memoryStores';
import { startSession } from '../../src/session';
import { DuplicateAccountError } from '../../src/userStore';
import { verifyPassword } from '../../src/password';

// Mocked components: the user and session stores and Google token verification.
describe('Mocked: PATCH /api/users/me credentials', () => {
  // Input: email or password change without the current password, or with a wrong one
  // Expected status code: 403
  // Expected behavior: credentials are unchanged
  // Expected output: error message; the original password still logs in
  test('Requires the current password before changing email or password', async () => {
    const { app, auth } = await setup();
    for (const changes of [{ email: 'changed@example.com' }, { newPassword: 'new password' }, { email: 'changed@example.com', currentPassword: 'wrong' }]) {
      expect((await patch(app, auth, changes)).status).toBe(403);
    }
    expect((await login(app)).status).toBe(200);
  });

  // Input: new email and password with the correct current password while another session exists
  // Expected status code: 200
  // Expected behavior: both change together; this session stays valid; other sessions are revoked
  // Expected output: { user } with email "new@example.com"
  test('Changes credentials together and revokes other sessions', async () => {
    const { app, auth, stores } = await setup();
    const otherToken = (await login(app)).body.token as string;
    const updated = await patch(app, auth, { email: ' NEW@example.com ', newPassword: 'new passphrase', currentPassword: original.password });
    expect(updated.status).toBe(200);
    expect(updated.body.user.email).toBe('new@example.com');
    expect((await request(app).get('/api/users/me').set('Authorization', auth)).status).toBe(200);
    expect((await request(app).get('/api/users/me').set('Authorization', `Bearer ${otherToken}`)).status).toBe(401);
    expect((await login(app)).status).toBe(401);
    expect((await login(app, { username: original.username, password: 'new passphrase' })).status).toBe(200);
    expect(await verifyPassword('new passphrase', required(required(stores.userList[0]).passwordHash))).toBe(true);
  });

  // Input: an email used by another account; mock: then the store reports a concurrent duplicate
  // Expected status code: 409 for both
  // Expected behavior: no duplicate email is saved
  // Expected output: error message
  test('Duplicate email and concurrent duplicate both return conflict', async () => {
    const { app, auth, stores } = await setup();
    await stores.users.create({ email: 'other@example.com', displayName: 'Other' });
    expect((await patch(app, auth, { email: 'OTHER@example.com', currentPassword: original.password })).status).toBe(409);
    stores.users.update = () => Promise.reject(new DuplicateAccountError());
    expect((await patch(app, auth, { email: 'unique@example.com', currentPassword: original.password })).status).toBe(409);
  });

  // Input: credential change; mock: the user store write throws
  // Expected status code: 500
  // Expected behavior: the account and every session are unchanged
  // Expected output: { error: "Something went wrong. Please try again." }
  test('A failed credential write leaves the account and sessions unchanged', async () => {
    const { app, auth, stores } = await setup();
    const otherToken = (await login(app)).body.token as string;
    const before = structuredClone(stores.userList);
    const log = jest.spyOn(console, 'error').mockImplementation(() => undefined);
    stores.users.update = () => Promise.reject(new Error('Database unavailable'));
    try {
      const response = await patch(app, auth, { email: 'changed@example.com', newPassword: 'new passphrase', currentPassword: original.password });
      expect(response.status).toBe(500);
      expect(stores.userList).toEqual(before);
      for (const authorization of [auth, `Bearer ${otherToken}`]) {
        expect((await request(app).get('/api/users/me').set('Authorization', authorization)).status).toBe(200);
      }
      expect((await login(app)).status).toBe(200);
    } finally { log.mockRestore(); }
  });

  // Input: Google-only account sets a password without a token, with another user's token, then with its own; mock: Google verifier
  // Expected status code: 403, 403, then 200
  // Expected behavior: the same Google identity must be reconfirmed before adding a password
  // Expected output: { user } with signInMethods ["password", "google"]
  test('Google-only accounts must reconfirm the same Google identity', async () => {
    const previous = process.env.GOOGLE_CLIENT_ID;
    process.env.GOOGLE_CLIENT_ID = 'test.apps.googleusercontent.com';
    try {
      const stores = memoryStores();
      const user = await stores.users.create({ email: 'google@example.com', displayName: 'Google', googleId: 'google-user' });
      const session = await startSession(stores.sessions, user);
      const verifyToken = jest.fn((token: string) => Promise.resolve({ sub: token, email_verified: true, exp: Date.now() / 1000 + 600,
        iss: 'https://accounts.google.com', aud: 'test.apps.googleusercontent.com', iat: Date.now() / 1000 }));
      const app = createApp({ ...stores, verifyToken });
      const auth = `Bearer ${session.token}`;
      expect((await patch(app, auth, { newPassword: 'new password' })).status).toBe(403);
      expect((await patch(app, auth, { newPassword: 'new password', googleIdToken: 'wrong-user' })).status).toBe(403);
      const response = await patch(app, auth, { newPassword: 'new password', googleIdToken: 'google-user' });
      expect(response.status).toBe(200);
      expect(response.body.user.signInMethods).toEqual(['password', 'google']);
    } finally {
      if (previous === undefined) delete process.env.GOOGLE_CLIENT_ID; else process.env.GOOGLE_CLIENT_ID = previous;
    }
  });
});

import request from 'supertest';
import { mongoUserStore, SessionModel, UserModel } from '../../src/userStore';
import { required, requiredString } from '../helpers/required';
import { registerAccount } from '../helpers/registration';
import { patAccount as account, useAccountDatabase } from '../helpers/accountDatabase';

const db = useAccountDatabase('account-sessions');

// Interface POST /api/auth/login
describe('Unmocked: POST /api/auth/login', () => {
  // Input: 60 invalid login attempts from one client, then another
  // Expected status code: 400 sixty times, then 429
  // Expected behavior: repeated login attempts are limited and no session is created
  // Expected output: rate-limit error
  test('Limits login attempts per client', async () => {
    for (let i = 0; i < 60; i++) expect((await request(db.app).post('/api/auth/login').send({})).status).toBe(400);
    const limited = await request(db.app).post('/api/auth/login').send({});
    expect(limited.status).toBe(429);
    expect(typeof limited.body.error).toBe('string');
    expect(Number(limited.headers['retry-after'])).toBeGreaterThan(0);
    expect(limited.body.retryAfterSeconds).toBe(Number(limited.headers['retry-after']));
    expect(await SessionModel.countDocuments()).toBe(0);
  });

  // Input: missing fields, an invalid username, or a non-string password
  // Expected status code: 400
  // Expected behavior: no account or session is created
  // Expected output: error message
  test.each([{}, { username: account.username }, { username: '!', password: 'password1' }, { username: account.username, password: 5 }])(
    'Rejects incomplete input %#', async body => {
      const res = await request(db.app).post('/api/auth/login').send(body);
      expect(res.status).toBe(400);
      expect(res.body).toEqual({ error: 'Enter your username and password.' });
      expect(await UserModel.countDocuments()).toBe(0);
      expect(await SessionModel.countDocuments()).toBe(0);
    });

  // Input: login to a stored record that still contains retired timeZone/defaultCurrency fields
  // Expected status code: 200
  // Expected behavior: retired fields stay in storage but are never returned or required
  // Expected output: user without timeZone or defaultCurrency
  test('Ignores retired fields in legacy records', async () => {
    const first = await registerAccount(db.app, account);
    expect(first.status).toBe(201);
    const stored = await UserModel.findOne({ username: 'pat_kim' }).lean();
    const legacy = { timeZone: 'Pacific/Kiritimati', defaultCurrency: 'JPY' };
    // Bypass the current schema to reproduce a pre-retirement database record.
    await UserModel.collection.updateOne({ _id: required(stored)._id }, { $set: legacy, $unset: { phoneNumber: '', avatarDataUrl: '', sessionVersion: '' } });
    const login = await request(db.app).post('/api/auth/login').send(account);
    expect(login.status).toBe(200);
    const auth = `Bearer ${login.body.token}`;
    const refreshed = await request(db.app).get('/api/users/me').set('Authorization', auth);
    expect(refreshed.status).toBe(200);
    const updated = await request(db.app).patch('/api/users/me').set('Authorization', auth).send({ displayName: 'Updated legacy account' });
    expect(updated.status).toBe(200);
    for (const user of [login.body.user, refreshed.body.user, updated.body.user, await mongoUserStore.findById(required(stored)._id.toString())]) {
      expect(user).not.toHaveProperty('timeZone');
      expect(user).not.toHaveProperty('defaultCurrency');
    }
    expect(updated.body.user.displayName).toBe('Updated legacy account');
    expect(await UserModel.collection.findOne({ username: 'pat_kim' })).toMatchObject(legacy);
  });

  // Input: registered username with a wrong password
  // Expected status code: 401
  // Expected behavior: no new session is stored
  // Expected output: { error: "Incorrect username or password." }
  test('Rejects a wrong password', async () => {
    await registerAccount(db.app, account);
    const res = await request(db.app).post('/api/auth/login').send({ username: account.username, password: 'wrong password' });
    expect(res.status).toBe(401);
    expect(await SessionModel.countDocuments()).toBe(1);
  });

  // Input: login body larger than the 16 KiB account limit
  // Expected status code: 413
  // Expected behavior: the body parser rejects it before authentication
  // Expected output: { error: "Request body too large." }
  test('Rejects an oversized request body', async () => {
    expect((await request(db.app).post('/api/auth/login').send({ username: 'x'.repeat(20 * 1024) })).status).toBe(413);
  });
});

// Interface GET /api/users/me
describe('Unmocked: GET /api/users/me', () => {

  // Input: an account is removed while its session still exists.
  // Expected status code: 401.
  // Expected behavior: delete the orphan session during authentication.
  // Expected output: a Bearer challenge and no profile.
  test('removes the session of a deleted account', async () => {
    const registered = await registerAccount(db.app, { username: 'former_user', password: 'good password' });
    expect(registered.status).toBe(201);
    await UserModel.deleteOne({ username: 'former_user' });
    const result = await request(db.app).get('/api/users/me').auth(requiredString(registered.body.token), { type: 'bearer' });
    expect(result.status).toBe(401);
    expect(result.headers['www-authenticate']).toBe('Bearer');
    expect(await SessionModel.countDocuments()).toBe(0);
  });

  // Input: bearer token from registration
  // Expected status code: 200
  // Expected behavior: account is read from MongoDB; no credential fields are exposed
  // Expected output: { user } with username, displayName and signInMethods
  test('Returns the stored account', async () => {
    const created = await registerAccount(db.app, account);
    const me = await request(db.app).get('/api/users/me').set('Authorization', `Bearer ${created.body.token}`);
    expect(me.status).toBe(200);
    expect(me.body.user).toMatchObject({ id: created.body.user.id, username: 'pat_kim', signInMethods: ['password'] });
    expect(JSON.stringify(me.body)).not.toContain('scrypt');
    expect(me.headers['cache-control']).toBe('no-store');
  });

  // Input: no Authorization header
  // Expected status code: 401
  // Expected behavior: no account data is read
  // Expected output: Bearer challenge
  test('Requires a session', async () => {
    const res = await request(db.app).get('/api/users/me');
    expect(res.status).toBe(401);
    expect(res.headers['www-authenticate']).toBe('Bearer');
  });
});

// Interface POST /api/auth/logout
describe('Unmocked: POST /api/auth/logout', () => {
  // Input: register, log in, read the account, then log out with the login token
  // Expected status code: 204
  // Expected behavior: the session is deleted; the same token is rejected afterwards
  // Expected output: empty body; later GET /api/users/me returns 401
  test('Ends a username account session', async () => {
    await registerAccount(db.app, account);
    const login = await request(db.app).post('/api/auth/login').send({ username: account.username, password: account.password });
    expect(login.status).toBe(200);
    const auth = `Bearer ${login.body.token}`;
    const me = await request(db.app).get('/api/users/me').set('Authorization', auth);
    expect(me.status).toBe(200);
    expect(me.body.user).toMatchObject({ username: account.username, displayName: 'pat_kim', signInMethods: ['password'] });
    expect((await request(db.app).post('/api/auth/logout').set('Authorization', auth)).status).toBe(204);
    expect((await request(db.app).get('/api/users/me').set('Authorization', auth)).status).toBe(401);
  });
});

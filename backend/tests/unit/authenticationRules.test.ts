import { authenticateSession, bearerToken, hashToken, startSession, validSession } from '../../src/session';
import { googleCredential } from '../../src/googleAuth';
import { memoryStores } from '../helpers/memoryStores';

test('shared session checks reject expired, revoked, mismatched and malformed identities', async () => {
  const stores = memoryStores();
  const user = await stores.users.create({ username: 'member', displayName: 'Member' });
  const first = await startSession(stores.sessions, user);
  const second = await startSession(stores.sessions, user);
  const tokenHash = hashToken(first.token);
  expect(await authenticateSession(stores.users, stores.sessions, bearerToken('Bearer ' + first.token))).toMatchObject({ tokenHash, user: { id: user.id } });
  expect(await validSession(stores.sessions, tokenHash, 'other-user')).toBeNull();
  expect(await authenticateSession(stores.users, stores.sessions, 'short')).toBeNull();
  await stores.users.update(user.id, { displayName: 'Updated' }, tokenHash);
  expect(await authenticateSession(stores.users, stores.sessions, second.token)).toBeNull();
  const saved = stores.sessionMap.get(tokenHash);
  if (!saved) throw new Error('Missing fixture session');
  saved.expiresAt = new Date(0);
  expect(await validSession(stores.sessions, tokenHash)).toBeNull();
});

test('Google credential validation rejects bad setup, blank and expired credentials before callers decide status', async () => {
  const previous = process.env.GOOGLE_CLIENT_ID;
  const verify = jest.fn().mockResolvedValue({ sub: 'google-user', exp: Date.now() / 1000 + 100 });
  try {
    process.env.GOOGLE_CLIENT_ID = 'your_client_id';
    expect((await googleCredential('valid', verify)).status).toBe(503);
    process.env.GOOGLE_CLIENT_ID = 'client.apps.googleusercontent.com';
    expect((await googleCredential(' ', verify)).status).toBe(400);
    expect((await googleCredential('x'.repeat(8193), verify)).status).toBe(400);
    expect(verify).not.toHaveBeenCalled();
    expect((await googleCredential('valid', verify)).payload?.sub).toBe('google-user');
    verify.mockResolvedValue({ sub: 'google-user', exp: 1 });
    expect((await googleCredential('expired', verify)).status).toBe(401);
  } finally {
    if (previous === undefined) delete process.env.GOOGLE_CLIENT_ID; else process.env.GOOGLE_CLIENT_ID = previous;
  }
});

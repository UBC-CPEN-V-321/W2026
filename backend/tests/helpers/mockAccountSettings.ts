import request from 'supertest';
import { createApp } from '../../src/app';
import { memoryStores } from './memoryStores';
import { registerAccount } from './registration';

export const original = { username: 'profile', password: 'original password', displayName: 'Profile User' };
export async function setup() {
  const stores = memoryStores();
  const app = createApp(stores);
  const created = await registerAccount(app, original);
  const auth = `Bearer ${created.body.token}`;
  return { stores, app, auth };
}
export const patch = (app: ReturnType<typeof createApp>, auth: string, body: object): request.Test =>
  request(app).patch('/api/users/me').set('Authorization', auth).send(body);
export const login = (app: ReturnType<typeof createApp>, body: object = original): request.Test => request(app).post('/api/auth/login').send(body);

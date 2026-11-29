import request from 'supertest';
import { createApp } from '../../src/app';
import { LedgerSaveModel } from '../../src/ledgerSaveStore';
import { startSession } from '../../src/session';
import { mongoSessionStore, mongoUserStore, SessionModel, UserModel } from '../../src/userStore';
import { useIsolatedMongo } from './isolatedMongo';
import { savedRecord } from './ledgerSaves';

export const saveBody = (replaces: number | null, records = [savedRecord()]) => ({
  deviceName: 'Pixel 9', baseCurrency: 'CAD', records, replaces,
});
export const savedSlots = () => LedgerSaveModel.find().sort({ _id: 1 }).lean();

export function useLedgerSaveFixture() {
  const app = createApp();
  let authorization = '';
  useIsolatedMongo('ledger-save-tests', [LedgerSaveModel, UserModel, SessionModel]);

  beforeEach(async () => {
    const user = await mongoUserStore.create({ email: 'saver@example.com', displayName: 'Saver' });
    authorization = `Bearer ${(await startSession(mongoSessionStore, user)).token}`;
  });

  const auth = () => authorization;
  const put = (slot: number, payload: object): request.Test => request(app)
    .put(`/api/ledger-saves/${slot}`).set('Authorization', authorization).send(payload);
  return { app, auth, put };
}

export async function otherAccount() {
  const other = await mongoUserStore.create({ email: 'other@example.com', displayName: 'Other' });
  return `Bearer ${(await startSession(mongoSessionStore, other)).token}`;
}

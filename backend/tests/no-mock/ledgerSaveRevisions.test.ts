import request from 'supertest';
import { LedgerSaveModel } from '../../src/ledgerSaveStore';
import { otherAccount, saveBody, savedSlots, useLedgerSaveFixture } from '../helpers/ledgerSaveFixture';
import { savedRecord } from '../helpers/ledgerSaves';
import { testsRejectInvalidSessions } from '../helpers/sessionRejection';

const { app, auth, put } = useLedgerSaveFixture();

// Interface PUT /api/ledger-saves/:slot
describe('Unmocked: PUT /api/ledger-saves/:slot', () => {
  // Input: two devices fill the same empty slot at the same time
  // Expected status code: one 200 and one 409
  // Expected behavior: the conditional insert admits exactly one save
  // Expected output: { save } for the winner; conflict error for the other
  test('Lets exactly one of two devices fill the same empty slot', async () => {
    const results = await Promise.all([put(1, saveBody(null)), put(1, saveBody(null))]);
    expect(results.map(({ status }: { status: number }) => status).sort()).toEqual([200, 409]);
    expect(await LedgerSaveModel.countDocuments({ slot: 1 })).toBe(1);
  });

  // Input: two devices overwrite revision 1 of the same slot at the same time
  // Expected status code: one 200 and one 409
  // Expected behavior: the revision check admits exactly one overwrite
  // Expected output: the slot is listed once at revision 2
  test('Lets exactly one of two devices overwrite the same revision', async () => {
    await put(2, saveBody(null));
    const results = await Promise.all([put(2, saveBody(1, [])), put(2, saveBody(1, [savedRecord()]))]);
    expect(results.map(({ status }: { status: number }) => status).sort()).toEqual([200, 409]);
    const listed = await request(app).get('/api/ledger-saves').set('Authorization', auth());
    expect(listed.body.slots).toEqual([expect.objectContaining({ slot: 2, revision: 2 })]);
  });
});

// Interface PATCH /api/ledger-saves/:slot
describe('Unmocked: PATCH /api/ledger-saves/:slot', () => {
  testsRejectInvalidSessions((): request.Test => request(app).patch('/api/ledger-saves/1').send({ name: 'Trip', revision: 1 }), auth, savedSlots);

  // Input: rename revision 1 to " Summer ", repeat with stale revision 1, and attempt from another account
  // Expected status code: 200, then 409, then 409
  // Expected behavior: rename is atomic, trims the name, advances the revision and keeps records
  // Expected output: { save } with name "Summer" and revision 2
  test('Renames atomically and only for the owning account', async () => {
    const saved = await put(1, { ...saveBody(null), name: 'Trip' });
    const renamed = await request(app).patch('/api/ledger-saves/1').set('Authorization', auth()).send({ name: ' Summer ', revision: 1 });
    expect(renamed.status).toBe(200);
    expect(renamed.body.save).toEqual({ ...saved.body.save, name: 'Summer', revision: 2 });
    expect((await request(app).get('/api/ledger-saves/1').set('Authorization', auth())).body.save.records).toEqual([savedRecord()]);
    expect((await request(app).patch('/api/ledger-saves/1').set('Authorization', auth()).send({ name: 'Stale', revision: 1 })).status).toBe(409);
    const foreign = await request(app).patch('/api/ledger-saves/1').set('Authorization', await otherAccount()).send({ name: 'Foreign', revision: 2 });
    expect(foreign.status).toBe(409);
    expect((await request(app).get('/api/ledger-saves').set('Authorization', auth())).body.slots[0].name).toBe('Summer');
  });

  // Input: 40-character name for a nameless save
  // Expected status code: 200
  // Expected behavior: the maximum length is accepted
  // Expected output: { save } with the 40-character name
  test('Accepts a 40-character name', async () => {
    await put(1, saveBody(null));
    const res = await request(app).patch('/api/ledger-saves/1').set('Authorization', auth()).send({ name: 'x'.repeat(40), revision: 1 });
    expect(res.status).toBe(200);
    expect(res.body.save.name).toBe('x'.repeat(40));
  });
});

// Interface DELETE /api/ledger-saves/:slot
describe('Unmocked: DELETE /api/ledger-saves/:slot', () => {
  testsRejectInvalidSessions((): request.Test => request(app).delete('/api/ledger-saves/1?revision=1'), auth, savedSlots);

  // Input: delete revision 1 of a slot that is now at revision 2, then delete revision 2
  // Expected status code: 409, then 204
  // Expected behavior: only the listed revision is deleted
  // Expected output: empty body; no save remains in MongoDB
  test('Deletes a slot only at its current revision', async () => {
    await put(3, saveBody(null));
    await put(3, saveBody(1, []));
    expect((await request(app).delete('/api/ledger-saves/3?revision=1').set('Authorization', auth())).status).toBe(409);
    expect((await request(app).delete('/api/ledger-saves/3?revision=2').set('Authorization', auth())).status).toBe(204);
    expect(await LedgerSaveModel.countDocuments()).toBe(0);
  });
});

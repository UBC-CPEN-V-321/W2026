import { LedgerSaveConflictError, type LedgerSave, type LedgerSaveStore } from '../../src/ledgerSaveStore';
import { saveSummary } from './ledgerSaveFixtures';

export { savedRecord } from './ledgerSaveFixtures';

/** In-memory stand-in for the MongoDB ledger save collection, with the same revision checks. */
export function memoryLedgerSaves() {
  const saves = new Map<string, LedgerSave>();
  const key = (userId: string, slot: number) => `${userId}:${slot}`;
  const ledgerSaves: LedgerSaveStore = {
    list(userId) {
      return Promise.resolve([...saves.entries()].filter(([id]) => id.startsWith(`${userId}:`)).map(([, save]) => saveSummary(save))
        .sort((a, b) => a.slot - b.slot));
    },
    find(userId, slot) { return Promise.resolve(saves.get(key(userId, slot)) ?? null); },
    put(userId, slot, content, expectedRevision) {
      const existing = saves.get(key(userId, slot));
      if ((existing?.revision ?? null) !== expectedRevision) return Promise.reject(new LedgerSaveConflictError());
      const save = { slot, revision: (existing?.revision ?? 0) + 1, savedAt: new Date(), recordCount: content.records.length, ...content };
      saves.set(key(userId, slot), save);
      return Promise.resolve(saveSummary(save));
    },
    rename(userId, slot, name, expectedRevision) {
      const existing = saves.get(key(userId, slot));
      if (existing?.revision !== expectedRevision) return Promise.reject(new LedgerSaveConflictError());
      const save = { ...existing, name, revision: existing.revision + 1 };
      saves.set(key(userId, slot), save);
      return Promise.resolve(saveSummary(save));
    },
    delete(userId, slot, expectedRevision) {
      const existing = saves.get(key(userId, slot));
      if (existing && existing.revision !== expectedRevision) return Promise.reject(new LedgerSaveConflictError());
      saves.delete(key(userId, slot));
      return Promise.resolve();
    },
  };
  return { ledgerSaves, saves };
}

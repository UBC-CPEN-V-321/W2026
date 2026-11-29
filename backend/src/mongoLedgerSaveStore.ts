import mongoose from 'mongoose';
import {
  LedgerSaveConflictError, LedgerSaveModel, SUMMARY_FIELDS, createSlot, fullSave, summary, updateAtRevision,
  type LedgerSaveDocument, type LedgerSaveStore,
} from './ledgerSaveStore';

/** Cloud save slots in MongoDB. Every write is conditional on the revision the device last listed. */
export const mongoLedgerSaveStore: LedgerSaveStore = {
  async list(userId) {
    if (!mongoose.isValidObjectId(userId)) return [];
    const docs = await LedgerSaveModel.find({ userId }).select(SUMMARY_FIELDS).sort({ slot: 1 }).lean<LedgerSaveDocument[]>();
    return docs.map(summary);
  },
  async find(userId, slot) {
    if (!mongoose.isValidObjectId(userId)) return null;
    const doc = await LedgerSaveModel.findOne({ userId, slot }).lean<LedgerSaveDocument>();
    return doc && fullSave(doc);
  },
  async put(userId, slot, content, expectedRevision) {
    const fields = { ...content, name: content.name ?? '', recordCount: content.records.length, savedAt: new Date() };
    return expectedRevision === null ? createSlot(userId, slot, fields) : updateAtRevision(userId, slot, expectedRevision, fields);
  },
  async rename(userId, slot, name, expectedRevision) {
    return updateAtRevision(userId, slot, expectedRevision, { name });
  },
  async delete(userId, slot, expectedRevision) {
    const result = await LedgerSaveModel.deleteOne({ userId, slot, revision: expectedRevision });
    if (result.deletedCount === 0 && await LedgerSaveModel.exists({ userId, slot })) throw new LedgerSaveConflictError();
  },
};

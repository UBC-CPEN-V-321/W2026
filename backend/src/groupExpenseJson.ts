import type { Types } from 'mongoose';

export function importedByUser(expense: { importedBy?: Types.ObjectId[] | null }, userId: string): boolean {
  return (expense.importedBy ?? []).some(id => id.toString() === userId);
}

export function expenseJson(expense: {
  _id: Types.ObjectId; description: string; amountCents: number; currency: string;
  paidBy: Types.ObjectId; createdBy: Types.ObjectId; splitMode: string; createdAt: Date;
  shares: { userId: Types.ObjectId; amountCents: number; percentageBasisPoints?: number | null; adjustmentCents?: number | null }[];
  __v?: number;
  subtotalCents?: number | null | undefined; taxCents?: number | null | undefined; tipCents?: number | null | undefined;
  customCalculation?: unknown;
  personalEntry?: { id: string; input: unknown } | null;
  importedBy?: Types.ObjectId[] | null;
}) {
  return {
    id: expense._id.toString(), description: expense.description, amountCents: expense.amountCents,
    subtotalCents: expense.subtotalCents ?? expense.amountCents,
    taxCents: expense.taxCents ?? 0, tipCents: expense.tipCents ?? 0,
    customCalculation: expense.customCalculation ?? null,
    currency: expense.currency, paidBy: expense.paidBy.toString(), createdBy: expense.createdBy.toString(),
    splitMode: expense.splitMode, createdAt: expense.createdAt.toISOString(),
    revision: expense.__v ?? 0,
    personalEntry: expense.personalEntry ?? null,
    shares: expense.shares.map(share => ({ userId: share.userId.toString(), amountCents: share.amountCents,
      ...(share.percentageBasisPoints != null ? { percentageBasisPoints: share.percentageBasisPoints } : {}),
      ...(share.adjustmentCents != null ? { adjustmentCents: share.adjustmentCents } : {}),
    })),
  };
}

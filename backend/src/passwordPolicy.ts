import { timingSafeEqual } from 'node:crypto';

export const PASSWORD_MIN_LENGTH = 8;
export const PASSWORD_MAX_LENGTH = 128;

export function passwordProblem(value: unknown): string | undefined {
  if (typeof value !== 'string') return 'A password is required.';
  if (value.length < PASSWORD_MIN_LENGTH) return `Password must be at least ${PASSWORD_MIN_LENGTH} characters.`;
  if (value.length > PASSWORD_MAX_LENGTH) return `Password must be at most ${PASSWORD_MAX_LENGTH} characters.`;
  return undefined;
}

export function matchesPasswordConfirmation(password: string, confirmation: unknown): boolean {
  if (typeof confirmation !== 'string' || confirmation.length !== password.length) return false;
  // UTF-16 preserves exact matching, including unpaired surrogate code units.
  return timingSafeEqual(Buffer.from(confirmation, 'utf16le'), Buffer.from(password, 'utf16le'));
}

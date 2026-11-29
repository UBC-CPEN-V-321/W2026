export class LedgerValidationError extends Error {
  readonly issues: Record<string, string>;

  constructor(issues: Record<string, string>) {
    super(Object.values(issues).join(' '));
    this.name = 'LedgerValidationError';
    this.issues = issues;
  }
}

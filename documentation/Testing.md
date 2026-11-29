# Testing

## Change History

| Date | Description |
| --- | --- |
| 11/29/2026 | Re-ran both UC-02 scenarios with the signed-in CSV recognition flow after merging main into PR #187. |
| 11/29/2026 | Verified owner-only removal, invalidated invitations and preserved historical shares on Pixel 9 / API 36. |
| 11/29/2026 | Verified member departure, historical shares and owner-confirmed group deletion on Pixel 9 / API 36. |
| 11/29/2026 | Verified group expense editing permissions, unchanged saves, revision conflicts, historical splits and finalized Dutch bills on Pixel 9 / API 36. |
| 11/28/2026 | Verified that an ordinary member can rename a group and reopen it under its new name. |
| 11/28/2026 | Verified cloud backup management, stale overwrite protection and confirmed whole-ledger restoration on Pixel 9 / API 36. |
| 11/28/2026 | Audited #160 across the three features and verified all 18 formal UC-01–UC-05 E2E tests in one Pixel 9 / API 36 run. |
| 11/28/2026 | Diagnosed the UC-02 Keep checkbox timeout and verified CSV duplicate decisions and exchange-outage recovery. |
| 11/28/2026 | Verified five UC-01 receipt import scenarios on Pixel 9 / API 36. |
| 11/28/2026 | Verified recovery of the UC-04 Claim items entry and three consecutive full-class runs. |
| 11/28/2026 | Added UC-04 release, live re-claim and release permission results. |
| 11/28/2026 | Recorded UC-04 live claim, competing claim and reconnect E2E results. |
| 11/28/2026 | Added UC-05 group creation, name validation and connection recovery E2E results. |
| 11/28/2026 | Added UC-03 real-backend E2E results for sharing, partial failure and stale share confirmation. |
| 11/28/2026 | Mapped front-end E2E assertions and untested scenarios to the three project features for issue #160. |
| 11/28/2026 | Verified 100% combined Jest coverage after adding tests for omitted request fields, concurrent split finalization and the default recognition timeout. |
| 11/28/2026 | Updated backend test locations after the group expense, group management and entry-sharing tests were split into one file per interface. |
| 11/28/2026 | Updated the CSV import test, which now signs in and uses OpenAI recognition instead of the on-device CSV preview. |
| 11/27/2026 | Added backend NFR tests for NFR-1 Access Control and Privacy and NFR-2 Real-Time Responsiveness, with how each was verified and the execution log. |
| 11/20/2026 | Verified 100% combined backend coverage for all four Jest metrics and refreshed the per-suite results and screenshots. |
| 11/02/2026 | Creation of this file. Reporting E2E testing results for Feature 1 and backend testing results for Bill Import component. |
| 11/19/2026 | Reconciled paths, test inventory, execution prerequisites and evidence status with the repository; marked missing historical artifacts explicitly. |
| 11/19/2026 | Checked the CP2 backend structure against Project Description section 9 and Testing II slides 58-61; moved registration/login input-validation, password-confirmation and rate-limit cases to real MongoDB tests; added mocked dependency-isolation checks for public endpoints. |
| 11/18/2026 | Backend tests restructured to one unmocked and one mocked `describe` per interface with Input/Expected comments; added mocked tests for every interface with a mockable component; added full-stack E2E tests that run the app against the Node backend. |


## Locations of Backend Tests

For the current local results and screenshots, see [Jest Coverage](#jest-coverage). The [November 19 console summary](res/testing/backend-interface-summary.txt) records the earlier structure check.

Backend test conventions (Project Description, section 9):

- Use one `Unmocked: METHOD /path` and one `Mocked: METHOD /path` group for each exposed interface. Socket.IO groups name the namespace and event.
- Exercise normal behavior and controllable errors against real components in `tests/no-mock/`. `mongodb-memory-server` launches a real isolated MongoDB process; an injected JavaScript store is a test double and belongs in `tests/mock/`.
- Use the mocked group to force dependency failures and races. Existing extra tests with in-memory stores remain mock tests; they do not replace the real-database cases.
- Immediately precede each test or parameterized table with `Input`, `Expected status code`, `Expected behavior` and `Expected output`. Describe the injected behavior for mock cases. For sockets, specify the acknowledgement/event instead of inventing an HTTP status.
- Assert the response and relevant persistent effects, including unchanged state after rejected writes. Restore mocks and isolate stored data between cases.
- Public infrastructure endpoints have mocked authentication-store failures to verify they remain independent of those stores; these are availability/isolation checks, not invented error responses. Live Google/OpenAI success paths are not established by forged-token/configuration tests.


The table links to the mocked and unmocked HTTP and Socket.IO tests. Authenticated HTTP routes share checks for missing, unknown and expired sessions. The unmocked socket tests use a real server and an isolated MongoDB process. [Shared session checks](../backend/tests/helpers/sessionRejection.ts).

| Interfaces | Describe group without mocks | Describe group with mocks | Components mocked |
| --- | --- | --- | --- |
| `POST /api/auth/register` | [accountAuth.test.ts:13](../backend/tests/no-mock/accountAuth.test.ts#L13) | [accountAuth.test.ts:26](../backend/tests/mock/accountAuth.test.ts#L26) | MongoDB user and session stores (in-memory replacements whose methods fail or race) |
| `POST /api/auth/login` | [accountSessions.test.ts:10](../backend/tests/no-mock/accountSessions.test.ts#L10) | [accountAuth.test.ts:185](../backend/tests/mock/accountAuth.test.ts#L185) | MongoDB user and session stores (in-memory replacements whose methods fail or race) |
| `GET /api/users/me` | [accountSessions.test.ts:85](../backend/tests/no-mock/accountSessions.test.ts#L85) | [accountAuth.test.ts:285](../backend/tests/mock/accountAuth.test.ts#L285) | MongoDB user and session stores (in-memory replacements whose methods fail or race) |
| `POST /api/auth/logout` | [accountSessions.test.ts:126](../backend/tests/no-mock/accountSessions.test.ts#L126) | [accountAuth.test.ts:247](../backend/tests/mock/accountAuth.test.ts#L247) | MongoDB user and session stores (in-memory replacements whose methods fail or race) |
| `PATCH /api/users/me` | [accountSettings.test.ts:16](../backend/tests/no-mock/accountSettings.test.ts#L16) | [accountSettings.test.ts:8](../backend/tests/mock/accountSettings.test.ts#L8) · [accountCredentials.test.ts:11](../backend/tests/mock/accountCredentials.test.ts#L11) | MongoDB user and session stores (in-memory replacements whose methods fail or race); Google ID-token verifier |
| `POST /api/groups/:groupId/shared-entries` | [entrySharing.test.ts:18](../backend/tests/no-mock/entrySharing.test.ts#L18) | [entrySharing.test.ts:19](../backend/tests/mock/entrySharing.test.ts#L19) | Mongoose `ExpenseModel` and `GroupModel` via `jest.spyOn`: rejected reads/writes, duplicate-key race |
| `GET /api/groups/:groupId/expenses/:expenseId/personal-entry` | [personalEntry.test.ts:21](../backend/tests/no-mock/personalEntry.test.ts#L21) | [entrySharing.test.ts:73](../backend/tests/mock/entrySharing.test.ts#L73) | Mongoose `ExpenseModel` and `GroupModel` via `jest.spyOn`: rejected reads/writes, duplicate-key race |
| `POST /api/groups/:groupId/expenses/:expenseId/personal-entry/imported` | [personalEntryImport.test.ts:23](../backend/tests/no-mock/personalEntryImport.test.ts#L23) | [entrySharing.test.ts:98](../backend/tests/mock/entrySharing.test.ts#L98) | Mongoose `ExpenseModel` and `GroupModel` via `jest.spyOn`: rejected reads/writes, duplicate-key race |
| `POST /api/auth/google` | [googleAuth.test.ts:20](../backend/tests/no-mock/googleAuth.test.ts#L20) | [googleAuth.test.ts:34](../backend/tests/mock/googleAuth.test.ts#L34) | Google ID-token verifier; MongoDB user and session stores (in-memory replacements whose methods fail or race) |
| `POST /api/auth/google/register` | [googleAuth.test.ts:43](../backend/tests/no-mock/googleAuth.test.ts#L43) | [googleAuth.test.ts:194](../backend/tests/mock/googleAuth.test.ts#L194) | Google ID-token verifier; MongoDB user and session stores (in-memory replacements whose methods fail or race) |
| `POST /api/auth/google/link` | [googleAuth.test.ts:56](../backend/tests/no-mock/googleAuth.test.ts#L56) | [googleAuth.test.ts:282](../backend/tests/mock/googleAuth.test.ts#L282) | Google ID-token verifier; MongoDB user and session stores (in-memory replacements whose methods fail or race) |
| `GET /api/groups` | [groupExpenses.test.ts:72](../backend/tests/no-mock/groupExpenses.test.ts#L72) | [groupSummary.test.ts:13](../backend/tests/mock/groupSummary.test.ts#L13) | Mongoose models (`GroupModel`, `GroupInvitationModel`, `ExpenseModel`) via `jest.spyOn`: rejected writes/reads, or no matching document |
| `GET /api/groups/:groupId/summary` | [groupExpenses.test.ts:88](../backend/tests/no-mock/groupExpenses.test.ts#L88) | [groupSummary.test.ts:30](../backend/tests/mock/groupSummary.test.ts#L30) | Mongoose models (`GroupModel`, `GroupInvitationModel`, `ExpenseModel`) via `jest.spyOn`: rejected writes/reads, or no matching document |
| `POST /api/groups/:groupId/expenses` | [groupExpenses.test.ts:162](../backend/tests/no-mock/groupExpenses.test.ts#L162) | [groupExpenses.test.ts:21](../backend/tests/mock/groupExpenses.test.ts#L21) | Mongoose models (`GroupModel`, `GroupInvitationModel`, `ExpenseModel`) via `jest.spyOn`: rejected writes/reads, or no matching document |
| `PUT /api/groups/:groupId/expenses/:expenseId` | [groupExpenses.test.ts:496](../backend/tests/no-mock/groupExpenses.test.ts#L496) | [groupExpenses.test.ts:69](../backend/tests/mock/groupExpenses.test.ts#L69) | Mongoose models (`GroupModel`, `GroupInvitationModel`, `ExpenseModel`) via `jest.spyOn`: rejected writes/reads, or no matching document |
| `DELETE /api/groups/:groupId/expenses/:expenseId` | [groupExpenses.test.ts:738](../backend/tests/no-mock/groupExpenses.test.ts#L738) | [groupExpenseDeletion.test.ts:15](../backend/tests/mock/groupExpenseDeletion.test.ts#L15) | Mongoose models (`GroupModel`, `GroupInvitationModel`, `ExpenseModel`) via `jest.spyOn`: rejected writes/reads, or no matching document |
| `POST /api/groups` | [groupManagement.test.ts:75](../backend/tests/no-mock/groupManagement.test.ts#L75) | [groupManagement.test.ts:14](../backend/tests/mock/groupManagement.test.ts#L14) | Mongoose models (`GroupModel`, `GroupInvitationModel`, `ExpenseModel`) via `jest.spyOn`: rejected writes/reads, or no matching document |
| `GET /api/groups/invitations/:token` | [groupManagement.test.ts:171](../backend/tests/no-mock/groupManagement.test.ts#L171) | [groupInvitations.test.ts:14](../backend/tests/mock/groupInvitations.test.ts#L14) | Mongoose models (`GroupModel`, `GroupInvitationModel`, `ExpenseModel`) via `jest.spyOn`: rejected writes/reads, or no matching document |
| `POST /api/groups/invitations/:token/accept` | [groupManagement.test.ts:223](../backend/tests/no-mock/groupManagement.test.ts#L223) | [groupInvitations.test.ts:30](../backend/tests/mock/groupInvitations.test.ts#L30) | Mongoose models (`GroupModel`, `GroupInvitationModel`, `ExpenseModel`) via `jest.spyOn`: rejected writes/reads, or no matching document |
| `POST /api/groups/:groupId/invitations` | [groupManagement.test.ts:268](../backend/tests/no-mock/groupManagement.test.ts#L268) | [groupInvitations.test.ts:70](../backend/tests/mock/groupInvitations.test.ts#L70) | Mongoose models (`GroupModel`, `GroupInvitationModel`, `ExpenseModel`) via `jest.spyOn`: rejected writes/reads, or no matching document |
| `PUT /api/groups/:groupId/name` | [groupManagement.test.ts:303](../backend/tests/no-mock/groupManagement.test.ts#L303) | [groupManagement.test.ts:52](../backend/tests/mock/groupManagement.test.ts#L52) | Mongoose models (`GroupModel`, `GroupInvitationModel`, `ExpenseModel`) via `jest.spyOn`: rejected writes/reads, or no matching document |
| `DELETE /api/groups/:groupId` | [groupManagement.test.ts:331](../backend/tests/no-mock/groupManagement.test.ts#L331) | [groupManagement.test.ts:82](../backend/tests/mock/groupManagement.test.ts#L82) | Mongoose models (`GroupModel`, `GroupInvitationModel`, `ExpenseModel`) via `jest.spyOn`: rejected writes/reads, or no matching document |
| `GET /invite/:token` | [groupManagement.test.ts:366](../backend/tests/no-mock/groupManagement.test.ts#L366) | [groupInvitations.test.ts:87](../backend/tests/mock/groupInvitations.test.ts#L87) | Mongoose models (`GroupModel`, `GroupInvitationModel`, `ExpenseModel`) via `jest.spyOn`: rejected writes/reads, or no matching document |
| `GET /.well-known/assetlinks.json` | [groupManagement.test.ts:400](../backend/tests/no-mock/groupManagement.test.ts#L400) | [publicEndpoints.test.ts:30](../backend/tests/mock/publicEndpoints.test.ts#L30) | Authentication-store reads reject if called; verify neither store is consulted |
| `POST /api/groups/:groupId/leave` | [groupMembership.test.ts:9](../backend/tests/no-mock/groupMembership.test.ts#L9) | [groupMembership.test.ts:22](../backend/tests/mock/groupMembership.test.ts#L22) | Mongoose `GroupModel.findOneAndUpdate`: rejects or finds no group |
| `DELETE /api/groups/:groupId/members/:memberId` | [groupMemberRemoval.test.ts:10](../backend/tests/no-mock/groupMemberRemoval.test.ts#L10) | [groupMembership.test.ts:42](../backend/tests/mock/groupMembership.test.ts#L42) | Mongoose `GroupModel.findOneAndUpdate`: rejects or finds no group |
| `GET /health` | [health.test.ts:6](../backend/tests/no-mock/health.test.ts#L6) | [publicEndpoints.test.ts:15](../backend/tests/mock/publicEndpoints.test.ts#L15) | Authentication-store reads reject if called; verify neither store is consulted |
| `GET /api/ledger-saves` | [ledgerSaves.test.ts:12](../backend/tests/no-mock/ledgerSaves.test.ts#L12) | [ledgerSaves.test.ts:31](../backend/tests/mock/ledgerSaves.test.ts#L31) | Ledger save store and user/session stores (in-memory; `list`/`find`/`put`/`rename`/`delete` fail) |
| `GET /api/ledger-saves/:slot` | [ledgerSaves.test.ts:30](../backend/tests/no-mock/ledgerSaves.test.ts#L30) | [ledgerSaves.test.ts:107](../backend/tests/mock/ledgerSaves.test.ts#L107) | Ledger save store and user/session stores (in-memory; `list`/`find`/`put`/`rename`/`delete` fail) |
| `PUT /api/ledger-saves/:slot` | [ledgerSaves.test.ts:62](../backend/tests/no-mock/ledgerSaves.test.ts#L62) · [ledgerSaveRevisions.test.ts:10](../backend/tests/no-mock/ledgerSaveRevisions.test.ts#L10) | [ledgerSaves.test.ts:152](../backend/tests/mock/ledgerSaves.test.ts#L152) | Ledger save store and user/session stores (in-memory; `list`/`find`/`put`/`rename`/`delete` fail) |
| `PATCH /api/ledger-saves/:slot` | [ledgerSaveRevisions.test.ts:35](../backend/tests/no-mock/ledgerSaveRevisions.test.ts#L35) | [ledgerSaves.test.ts:303](../backend/tests/mock/ledgerSaves.test.ts#L303) | Ledger save store and user/session stores (in-memory; `list`/`find`/`put`/`rename`/`delete` fail) |
| `DELETE /api/ledger-saves/:slot` | [ledgerSaveRevisions.test.ts:67](../backend/tests/no-mock/ledgerSaveRevisions.test.ts#L67) | [ledgerSaves.test.ts:370](../backend/tests/mock/ledgerSaves.test.ts#L370) | Ledger save store and user/session stores (in-memory; `list`/`find`/`put`/`rename`/`delete` fail) |
| `GET /api/ledger/meta` | [ledgerServices.test.ts:30](../backend/tests/no-mock/ledgerServices.test.ts#L30) | [ledgerServices.test.ts:45](../backend/tests/mock/ledgerServices.test.ts#L45) | Document extractor and FX provider; `OPENAI_API_KEY` placeholders |
| `GET /api/ledger/exchange` | [ledgerServices.test.ts:46](../backend/tests/no-mock/ledgerServices.test.ts#L46) | [ledgerServices.test.ts:68](../backend/tests/mock/ledgerServices.test.ts#L68) | Frankfurter HTTP `fetch` (real FX provider) and the FX provider `quote` |
| `POST /api/ledger/imports/preview` | [ledgerServices.test.ts:66](../backend/tests/no-mock/ledgerServices.test.ts#L66) | [ledgerServices.test.ts:162](../backend/tests/mock/ledgerServices.test.ts#L162) | OpenAI HTTP `fetch` (real recognition adapter) and the document extractor `extract` |
| `POST /api/ledger/imports/statement-preview` | [ledgerServices.test.ts:115](../backend/tests/no-mock/ledgerServices.test.ts#L115) | [ledgerServices.test.ts:457](../backend/tests/mock/ledgerServices.test.ts#L457) | Local statement extractor and AI extractor `extract` (spy that must not be called) |
| `Socket.IO /dutch connection` | [splitSessionLive.test.ts:43](../backend/tests/no-mock/splitSessionLive.test.ts#L43) | [splitSessionLive.test.ts:39](../backend/tests/mock/splitSessionLive.test.ts#L39) | Session store `find` and the live publisher's `GroupModel.findOne` reject |
| `Socket.IO /dutch unsubscribe` | [splitSessionLive.test.ts:115](../backend/tests/no-mock/splitSessionLive.test.ts#L115) | — | Real socket room membership |
| `Socket.IO /dutch subscribe` | [splitSessionLive.test.ts:135](../backend/tests/no-mock/splitSessionLive.test.ts#L135) | [splitSessionLive.test.ts:81](../backend/tests/mock/splitSessionLive.test.ts#L81) | Session store `find` and the live publisher's `GroupModel.findOne` reject |
| `Socket.IO /dutch onGroupUpdated` | [splitSessionLive.test.ts:189](../backend/tests/no-mock/splitSessionLive.test.ts#L189) | [splitSessionLive.test.ts:128](../backend/tests/mock/splitSessionLive.test.ts#L128) | Session store `find` and the live publisher's `GroupModel.findOne` reject |
| `Socket.IO /dutch onGroupChanged` | [splitSessionLive.test.ts:298](../backend/tests/no-mock/splitSessionLive.test.ts#L298) | [splitSessionLive.test.ts:149](../backend/tests/mock/splitSessionLive.test.ts#L149) | Session store `find` and the live publisher's `GroupModel.findOne` reject |
| `Socket.IO /dutch onGroupMembershipChanged` | [splitSessionLive.test.ts:334](../backend/tests/no-mock/splitSessionLive.test.ts#L334) | [splitSessionLive.test.ts:199](../backend/tests/mock/splitSessionLive.test.ts#L199) | Session store `find` and the live publisher's `GroupModel.findOne` reject |
| `POST /api/groups/:groupId/split-sessions` | [splitSessions.test.ts:98](../backend/tests/no-mock/splitSessions.test.ts#L98) | [splitSessions.test.ts:52](../backend/tests/mock/splitSessions.test.ts#L52) | Mongoose models (`SplitSessionModel`, `ExpenseModel`, `GroupModel`) and session/user store spies: rejected reads/writes, lookup counts |
| `GET /api/groups/:groupId/snapshot` | [splitSessions.test.ts:226](../backend/tests/no-mock/splitSessions.test.ts#L226) | [splitSessions.test.ts:95](../backend/tests/mock/splitSessions.test.ts#L95) | Mongoose models (`SplitSessionModel`, `ExpenseModel`, `GroupModel`) and session/user store spies: rejected reads/writes, lookup counts |
| `POST /api/split-sessions/:sessionId/claims` | [splitSessions.test.ts:287](../backend/tests/no-mock/splitSessions.test.ts#L287) | [splitSessions.test.ts:157](../backend/tests/mock/splitSessions.test.ts#L157) | Mongoose models (`SplitSessionModel`, `ExpenseModel`, `GroupModel`) and session/user store spies: rejected reads/writes, lookup counts |
| `POST /api/split-sessions/:sessionId/finalize` | [splitSessions.test.ts:443](../backend/tests/no-mock/splitSessions.test.ts#L443) | [splitSessions.test.ts:231](../backend/tests/mock/splitSessions.test.ts#L231) | Mongoose models (`SplitSessionModel`, `ExpenseModel`, `GroupModel`) and session/user store spies: rejected reads/writes, lookup counts |
| `GET /api/operations/:operationKey` | [splitSessions.test.ts:663](../backend/tests/no-mock/splitSessions.test.ts#L663) | [splitSessions.test.ts:332](../backend/tests/mock/splitSessions.test.ts#L332) | Mongoose models (`SplitSessionModel`, `ExpenseModel`, `GroupModel`) and session/user store spies: rejected reads/writes, lookup counts |

Unknown routes are covered by `Unmocked: GET /does-not-exist` in [health.test.ts](../backend/tests/no-mock/health.test.ts#L20) and `Mocked: GET /does-not-exist` in [publicEndpoints.test.ts](../backend/tests/mock/publicEndpoints.test.ts#L56) (404 fallback).

## Location of .yml files

Workflow: [`.github/workflows/backend-tests.yml`](../.github/workflows/backend-tests.yml). It runs on every push to `main`, pull requests targeting `main`, and manual dispatch. There is no path filter, so documentation-only pushes to main also run the tests as required by the course.

The Ubuntu 24.04 / Node 22 matrix installs locked dependencies with `npm ci`, typechecks and builds the backend, and runs four jobs:

- `all`: unfiltered `npm test -- --ci --runInBand --coverageDirectory=coverage/all`, including all discovered interface/unit tests and the NFR suites.
- `no-mock`: `npm run test:no-mock -- --ci`.
- `mock`: `npm run test:mock -- --ci`.
- `interface`: `npm run test:interface -- --ci`, for the combined interface coverage report.

Tests create disposable MongoDB instances; no production database, `.env`, or API secrets are supplied. MongoDB binary downloads and Google certificate retrieval require network access. Each job uploads its console output, Jest JSON results, source SHA/runtime versions, and HTML/LCOV coverage as `backend-<suite>-<SHA>` artifacts (30-day retention), including available results from failing tests. A failing test fails its job; the other matrix jobs still run. Download the artifacts before expiry for submission evidence.

Verified on 2026-11-20: [GitHub Actions run 44835505893](https://github.com/WYJ529/Ledger/actions/runs/44835505893), source commit `f3dfa900e507eb333eacc7755b08786902dd8598`, passed all four jobs on Node 22.23.5 / npm 10.9.9. Full suite: **32 suites / 707 tests passed**; no mocks: **12 / 334**; mocks: **12 / 233**; combined interfaces: **24 / 567**. These counts overlap and must not be added together. All four report artifacts were uploaded successfully. See the [saved CI summary](res/testing/backend-ci-2026-11-20.txt); full logs and downloadable reports are on the run page. The Android evidence below is a separate run.


Follow-up: [run 44835937095](https://github.com/WYJ529/Ledger/actions/runs/44835937095) on the documentation-only commit `7d4de21162078f0553375bfe729c717807895f7c` exposed an intermittent concurrent-finalization failure in the all/no-mock jobs (one identical retry received 409 instead of 200). The workflow correctly failed those jobs and retained their artifacts. A deterministic mocked stale-read regression reproduces it: authorization reads an old session, then the operation-key lookup observes the same request already persisted by another caller. The router now recognizes the same session/actor/payload as a replay; other collisions remain errors. A second regression checks that changed parameters still receive 409. Local repair verification: typecheck passed, and both split-session suites passed all 84 tests. The workflow reruns the complete backend on the repair commit; consult the [latest main-branch run](https://github.com/WYJ529/Ledger/actions/workflows/backend-tests.yml?query=branch%3Amain) for its CI status. The first-run counts above remain historical evidence and predate the two added regression tests.

## Front-end test suite location

The tables map the [use cases and formal scenario steps (§2.4–2.5)](Requirements_and_Design.md) to the [Android E2E suite](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/). The middle column records what the current test actually observes. “None” means the suite has no assertion for that scenario. The last column lists behavior still to verify through the GUI. Step numbers refer to the five formal use cases.

**Issue #160 coverage audit (November 28).** [The issue](https://github.com/WYJ529/Ledger/issues/160) asks for every use case of the three features. The three tables below map the 25 use cases in §2.4. Five of these have formal scenarios in §2.5. For those five, the Android E2E tests exercise all five main success flows and all ten numbered failure flows.

| Feature | Formal use case | Failure paths exercised | Selected tests |
| --- | --- | --- | ---: |
| Personal Account Management | UC-01, import a receipt | 5a oversized PDF, 7a recognition failure and retry | 5 |
| Personal Account Management | UC-02, resolve duplicates | 3a unresolved selection, 6a exchange-rate outage and retry | 2 |
| Expense Group Management | UC-03, reuse a personal bill | 3a partial share and retry, 8a changed share and reconfirmation | 3 |
| Expense Group Management | UC-05, create a group | 3a blank name, 4a lost connection and retained form | 3 |
| Let’s Go Dutch | UC-04, claim receipt items | 3a competing claim, 3b disconnect and reconnect | 5 |

**Combined result.** One AndroidJUnitRunner invocation on Pixel 9 / API 36 passed all **18/18** methods in **437.576 seconds**, with zero failures or skips. The tests shared one app installation and one disposable backend. Receipt recognition and the recovery exchange quote used controlled responses. [Per-method output, device details and command](res/testing/android-uc01-to-uc05-2026-11-28.txt)

**Cloud backup follow-up.** The three save/load E2E methods passed together on Pixel 9 / API 36 in **164.839 seconds** (3 passed, 0 failed, 0 skipped), in a separate run from the 18 formal UC tests. A separate debug package ID isolated the app storage. A second authenticated API session acted as the competing device against the same disposable MongoDB backend. [Per-method results and earlier emulator diagnostics](res/testing/android-cloud-backup-2026-11-28.txt)

**Group expense editing.** On November 29 the five edit tests passed together on Pixel 9 / API 36 in **112.582 seconds** (5 passed, 0 failed, 0 skipped). The first run timed out returning from the historical bill editor. The final run includes the description-only save, blocked reallocation and corrected split on that bill. [Per-method device output](res/testing/android-group-expense-edit-2026-11-29.txt)

**Group departure and deletion.** All three methods passed together on Pixel 9 / API 36 in **62.008 seconds** (3 passed, 0 failed, 0 skipped). The owner’s exit uses the app’s Delete group confirmation, so this run also exercises the §2.4 Delete an Expense Group use case. [Per-method runner output](res/testing/android-leave-group-2026-11-29.txt)

**Group member removal.** Both methods passed on Pixel 9 / API 36 in **41.048 seconds** (2 passed, 0 failed, 0 skipped). [Runner output](res/testing/android-remove-member-2026-11-29.txt)

All 25 use cases in §2.4 now have a mapped frontend E2E. The last column of each feature table records partial coverage elsewhere, including receipt image/camera inputs, different-currency group eligibility, invitation and membership alternatives, split methods and finalization rules. Component and API tests provide separate evidence for some of these behaviors.

**Execution evidence.** The current suite has thirty-nine test methods. The [November 19 run](res/testing/android-e2e-2026-11-19.txt) and [November 20 rerun](res/testing/android-e2e-2026-11-20.txt) describe earlier revisions. The latter ran nine tests on a Pixel 9 / API 36 emulator and recorded nine passes. The [November 28 UC-03 run](res/testing/android-uc03-2026-11-28.txt) executed three methods on API 36: three passed, zero failed or skipped (111.981 seconds). The [November 28 UC-05 run](res/testing/android-uc05-2026-11-28.txt) executed the three group creation scenarios on API 36: three passed, zero failed or skipped (34.296 seconds). The [November 28 UC-04 run](res/testing/android-uc04-2026-11-28.txt) executed the original three live claim scenarios on Pixel 9 / API 36: three passed, zero failed or skipped (37.787 seconds). The [UC-04 Release run and retry](res/testing/android-uc04-release-2026-11-28.txt) include two new Release tests. Both passed. The full class ran five tests in 106.725 seconds: four passed and one timed out waiting for the Claim items entry on the group screen. That test passed in isolation in 21.167 seconds.

**UC-01 receipt import.** On November 28 all five tests passed on Pixel 9 / API 36 in 148.485 seconds, with zero failures or skips. The tests used Android Downloads, the real app, its local database and the isolated backend. A deterministic stand-in for the upstream OpenAI response supplied the itemized receipt and the first-attempt 503. Live OCR accuracy was outside this run. [Per-method runner output](res/testing/android-uc01-2026-11-28.txt)

**CSV picker regression check (UC-02).** A separate November 28 run opened the CSV and reached duplicate review. After choosing Keep for row 1, the test timed out waiting for **Confirm import (2)** to become enabled. This run failed (1 test, 68.850 seconds). The save and subsequent assertions were not reached. [Runner output](res/testing/android-uc01-2026-11-28.txt)

**UC-02 diagnosis.** On the Pixel 9 the original test scrolled the lazy list to the Keep label. The checkbox existed in the semantics tree, but its clipped bounds were empty. It stayed Off after the click, leaving one unresolved selection. The repaired test scrolls the checkbox itself into view, asserts it is displayed, clicks it and checks its On state before waiting for Confirm. The final two-method run covered success, 3a and 6a on Pixel 9 / API 36. Both passed in 96.361 seconds, with zero failures or skips. The exchange test used a controlled socket disconnect and a fixed recovery quote. [UC-02 device evidence](res/testing/android-uc02-2026-11-28.txt)

**UC-02 after merging main (November 29).** The first run failed during picker focus and account setup. After isolating the signed-in sessions and waiting for the extraction action, both methods passed together on Pixel 9 / API 36 in **101.637 seconds** (2 passed, 0 failed, 0 skipped). Both use the system picker and **Extract with OpenAI** with a controlled upstream response. The first scenario verifies duplicate review, Keep/Skip and the two saved records. The FX scenario verifies zero writes on failure, retained review choices and successful conversion on retry. [Device output and APK hashes](res/testing/android-uc02-pr187-2026-11-29.txt)

**UC-04 group entry regression.** The earlier timeout occurred after the group summary was visible. The original log did not distinguish a failed snapshot request from a cancelled read. Two [group screen regression tests](../frontend/app/src/androidTest/java/com/example/cpen321application/ui/GroupExpensesUiTest.kt) reproduced ways the entry could be lost. A transient failure reading open splits left an empty list. A subscription refresh arriving during the first snapshot cancelled that read before it could publish its result. The app now retries a transient snapshot failure once, reports persistent failures through the existing UI, and finishes a same-group read before processing a pending refresh. Switching groups or sessions still cancels the previous read.

On Pixel 9 / API 36 both targeted regressions passed (20.567 s). The unchanged five UC-04 E2E methods then passed in three consecutive full-class runs on the same emulator and backend: **5/5, 5/5, 5/5**, with zero failures or skips (63.444, 65.541, 62.486 s respectively). [Per-method AndroidJUnitRunner results](res/testing/android-uc04-entry-2026-11-28.txt)

### Feature 1 — Personal Account Management

The UC-01 methods are in [ReceiptImportE2eTest.kt](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/ReceiptImportE2eTest.kt). The cloud backup methods are in [CloudBackupE2eTest.kt](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/CloudBackupE2eTest.kt). The other methods below are in [LedgerUiTest.kt](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/LedgerUiTest.kt). The UC-02 tests sign in, select a CSV in the Android file picker and submit it with **Extract with OpenAI**. The isolated backend replaces the upstream Responses call. Duplicate review and saving use the device ledger.

| Use case and scenario | Existing test and observed behavior | Missing E2E checks |
| --- | --- | --- |
| Import a Receipt (UC-01), personal success 1–10 | `reviewsAndSavesPersonalReceipt` picks a PDF in Downloads, submits it with **Extract with OpenAI**, and reviews the merchant, date, category and CAD 24 amount. Editing it to CAD 25 leaves the ledger empty until **Confirm import (1)**. It checks the success notice, dashboard entry and stored values. | Image selection and camera capture are alternative sources. Only the PDF path was exercised. |
| UC-01, remove before submission (step 6) | `removingSelectedDocumentSkipsRecognition` removes the selected PDF and verifies the file picker is available again, with zero recognition calls and zero saved entries. | — |
| UC-01, group receipt (§2.4) | `groupReceiptPrefillsBillAndItemizedSplit` checks the merchant and opens **Let’s Go Dutch**. It checks Pasta (2 × CAD 10), CAD 1 tax, CAD 3 tip and CAD 24 total, with no personal entry saved. | — |
| UC-01, oversized PDF (5a) | `oversizedPdfReturnsToSourcesWithoutUploading` selects a PDF over 20 MiB, checks the size error, dismisses it and verifies both source buttons are enabled, with zero recognition calls and zero saved entries. | — |
| UC-01, recognition failure and retry (7a) | `recognitionOutageKeepsDocumentForRetry` receives the recognition error after an upstream 503, verifies the original file is still selected, and retries it to reach review. It checks two recognition calls in total and zero saved entries before confirmation. | — |
| Import a Bank Statement | `csvFilePickerRequiresDuplicateReviewBeforeAtomicImport` previews three CSV rows, skips one, confirms the other two and checks both saved amounts and the record count. | PDF statement recognition, the 200-row limit and handling of invalid selected rows. |
| Manually Add an Entry | `createEditAndDeleteTransactionThroughTheUi` enters a merchant and amount, saves and finds the expense. `bulkDeleteCanCancelAndDeletesOnlyFilteredSelectedRecords` also creates income and later finds it under Income. | Verify invalid-field feedback and persistence of user-selected currency, date, category and notes. |
| Edit Personal Record | `createEditAndDeleteTransactionThroughTheUi` reopens the record, changes the amount and finds the updated amount. | Other editable fields, stale-revision protection and preservation of an existing group copy. |
| Delete Personal Record | `createEditAndDeleteTransactionThroughTheUi` confirms deletion and checks zero matching records. `bulkDeleteCanCancelAndDeletesOnlyFilteredSelectedRecords` cancels a bulk deletion, then deletes only filtered expenses and verifies the income remains. | Verify a previously shared group copy survives deletion of its personal record. |
| Resolve Duplicate Candidates (UC-02), success 1–7 | `csvFilePickerRequiresDuplicateReviewBeforeAtomicImport` compares the incoming and existing ledger entry, identifies two matching rows in the same CSV, skips row 3 and acknowledges row 1. It confirms two imports, checks both amounts in My Expenses and reads back the notes to distinguish the kept and skipped rows. | — |
| UC-02, unresolved selected rows (3a) | The same CSV test checks **3 selected rows need attention** with Confirm disabled. Skipping row 3 resolves the within-file match and leaves **1 selected row needs attention**. Confirm stays disabled until the user acknowledges the ledger match. | — |
| UC-02, exchange unavailable at confirmation (6a) | `unavailableExchangeRatePreservesReviewAndRetriesAtomically` drops the connection for an uncached foreign-currency quote during confirmation. It checks the specified error, zero writes for the entire batch and the retained skip decision. After restoring the quote, it confirms the same review, checks the two chosen rows and verifies the converted amount and rate date. | — |
| Convert Currency | `csvFilePickerRequiresDuplicateReviewBeforeAtomicImport` opens and dismisses the currency menu. The UC-02 exchange-outage test checks the converted amount and historical rate date on import after retry. | Select a different reporting currency and verify the converted value, original amount, historical rate, rate date and source. Repeat offline with a cached rate. |
| Save a Cloud Backup — three slots, rename and delete | `savesWholeLedgerToThreeSlotsRenamesAndDeletesOne` saves a two-record ledger into each of the three slots with distinct names. It reads back each complete snapshot through the API, renames slot 2 and checks its revision and contents. It cancels deletion once, confirms it, and checks the empty slot, both neighboring saves and the local ledger. | — |
| Save a Cloud Backup — concurrent overwrite | `staleOverwritePreservesPeerSaveUntilUserConfirmsAgain` opens the overwrite prompt on Android. Before Android submits, a second session writes different content to the same revision. Android sees the conflict message. The test checks that the winning snapshot and revision survive, and that a fresh confirmation overwrites that revision with the device ledger. | — |
| Load a Cloud Backup — confirm and restore | `loadRequiresConfirmationAndRestoresWholeSnapshot` checks the replacement warning and cancels once, verifying both local records survive. Confirming on the second attempt replaces them with one different transaction and a different reporting currency. It checks the whole SQLite snapshot, the restored transaction on the dashboard, and the original cloud snapshot and metadata. | — |

Additional UI coverage: `myExpensesIsHomeAndTabsCanBeReopened` checks tab navigation and return to the dashboard. `expensesTabReturnsToDashboardAndReselectionResetsEditor` checks editor reset on navigation. `draftSurvivesActivityRecreationWithoutSaving` checks draft fields survive recreation and discarding leaves no saved record.

### Feature 2 — Expense Group Management

[GroupBillFullStackE2eTest.memberReadsTheOwnersEqualSplitInGroupExpenses](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/GroupBillFullStackE2eTest.kt) runs against Node and MongoDB with `ledgerFullStack=true`. The equal-split and Dutch tests call [createGroupWithMember](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/FullStackHarness.kt), which registers and switches between owner and member through the UI on one emulator.

| Use case and scenario | Existing test and observed behavior | Missing E2E checks |
| --- | --- | --- |
| Create an Expense Group (UC-05), success 1–6 | [CreateExpenseGroupE2eTest](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/CreateExpenseGroupE2eTest.kt): `createsCadGroupWithOwnerAndInvitation` opens the form, checks CAD is selected, enters the name and submits with no description (1–4). It checks the invitation token, Copy link and Share controls, taps Done, and sees the owner notice and group header with one member (5–6). The backend confirms exactly one CAD group, with the creator as owner and sole member. **Passed, Nov 28.** | — |
| UC-05, failure 3a | `emptyAndWhitespaceNamesDisableCreation` checks Create is disabled with an empty name and again after entering three spaces. The account has zero groups. Entering a valid name enables Create. **Passed, Nov 28.** | — |
| UC-05, failure 4a | `retriesWithOriginalFormAfterLostConnection` enters a name, description and USD, then submits while the test server drops that session’s creation connection before the write. It checks the connection error, both field values, selected USD, enabled retry and zero groups. After restoring the connection, it resubmits without re-entering any fields, closes the invitation and verifies exactly one group with the original values and owner. **Passed, Nov 28.** | — |
| Invite a Group Member | `createGroupWithMember` reads the initial invitation and another account uses it. | An ordinary member generates a fresh invitation, copies or shares it, and the link expires after seven days. |
| Join an Expense Group | `createGroupWithMember` pastes the link, checks the group name, accepts and verifies both accounts see two members. | Open an invitation directly, verify the inviter’s identity, reject an invitation, accept again without duplicate membership and exercise the 100-member limit. |
| Rename an Expense Group | [RenameExpenseGroupE2eTest](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/RenameExpenseGroupE2eTest.kt): `ordinaryMemberRenamesGroupAndSeesNewNameAfterReopening` verifies the member role, renames the group in Group settings, returns to the list, checks the old name is absent, and reopens the group under its new name. The owner independently reads the new name under the original group ID. **Pixel 9 / API 36: 1 passed, 0 failed, 0 skipped in 31.036 s.** [Runner output](res/testing/android-group-rename-2026-11-28.txt) | — |
| Record a Group Expense | `memberReadsTheOwnersEqualSplitInGroupExpenses` saves a manual CAD 30 bill. The member sees the owner as payer and both CAD 15 shares. | UC-01 checks receipt prefill up to the itemized form. Posting that prefilled bill, recording as an ordinary member, changing payer/participants and checking the posted tax and tip remain open. |
| Edit a Group Expense — creator and unchanged save | [EditGroupExpenseE2eTest](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/EditGroupExpenseE2eTest.kt): `creatorCanSaveUnchangedThenChangeTheAmount` uses a non-owner creator. Saving without changes preserves the saved bill and revision. Changing CAD 30 to CAD 36 advances the revision once and updates both equal shares to CAD 18. | — |
| Edit a Group Expense — owner and stale edit | `ownerCanEditButCannotOverwriteCreatorsNewerRevision` edits a member-created bill as owner, then leaves a second edit open while the creator commits a different description through the API. Submitting the old draft displays the conflict message and preserves the creator’s revision and contents. | — |
| Edit a Group Expense — other member | `ordinaryMemberCannotEditAnotherMembersBill` opens a bill as a participant who is neither owner nor creator. It checks that the bill is visible, the Edit action is absent, and an update from the same member receives HTTP 403 and leaves the bill unchanged. | — |
| Edit a Group Expense — former participant | `formerParticipantsArePreservedUntilReallocationToCurrentMembers` changes only the description after a participant leaves and verifies the original allocation. On editing the total, the warning appears and Save is disabled until the former participant is removed. The test saves the new allocation and reads back the remaining member’s full share. | — |
| Edit a Group Expense — finalized Dutch bill | `finalizedDutchBillCannotBeEditedEvenByOwner` starts a split, claims its item, finalizes it and checks the posted bill ID. The owner sees the bill without an Edit action. An attempted update receives HTTP 409 and the bill stays unchanged. | — |
| Choose a Split Method | `memberReadsTheOwnersEqualSplitInGroupExpenses` checks the default equal result. `ownerFinalizesTheMembersItemClaim` enters Dutch from the bill form. | Percentage and custom splits, tax and tip for each method, and proportional allocation from custom pretax amounts. |
| Reuse a Personal Bill (UC-03), success 1–9 | `sharesPersonalBillAndReplacesOriginalWithOwnShare` finds a saved CAD 30 expense, shares it to a two-member CAD group and checks the copy count (1–5). It opens Import my share, checks the CAD 15 preview and replacement explanation, confirms, sees the success notice and verifies the original record ID now holds CAD 15 with no duplicate (6–9). The group bill retains CAD 30, the original payer, two CAD 15 shares and the personal input including date, category and notes. **Passed, Nov 28.** | Exclusion of a different-currency group from selection was not exercised. |
| UC-03, failure 3a | `retriesRemainingGroupAfterConnectionLoss` selects two groups. The disposable backend drops the second group's share connection before its write. The UI shows a connection error and one saved copy. The test checks the first group has the bill and the second is empty, restores the connection, retries from the open dialog and verifies exactly one copy in each group. **Passed, Nov 28.** | — |
| UC-03, failure 8a | `changedAllocationRequiresReviewAndSecondConfirmation` opens a CAD 15 preview. A separate API request updates the real group bill to CAD 40. The first confirmation shows the changed-expense warning and CAD 20 preview while the original personal record remains CAD 30. Only the second confirmation updates that same record to CAD 20. **Passed, Nov 28.** | — |
| Leave an Expense Group — ordinary member | [LeaveExpenseGroupE2eTest](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/LeaveExpenseGroupE2eTest.kt): `memberLeavesAndRemainingAccountsKeepTheOriginalShares` confirms Leave in the app. The member returns to the list without the group and gets HTTP 404 when reading the original group ID. The owner and remaining member can still read the original CAD 30 bill, its three shares and the former member’s CAD 10 allocation. | — |
| Leave an Expense Group — remaining member’s view | `remainingMemberSeesDepartedMembersShareOnSavedBill` opens the group as an ordinary remaining member after a peer leaves. The group has two members. The former-members section is present and the expanded saved bill displays **Former member: CAD 10.00**. The backend associates that amount with the departed user’s ID. | — |
| Leave an Expense Group — owner | `ownerLeavingDeletesGroupForEveryAccount` follows the owner’s **Delete group** confirmation and checks the outcome for the owner and both ordinary members. See the deletion assertions below. | — |
| Delete a Group Member — owner | [RemoveGroupMemberE2eTest](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/RemoveGroupMemberE2eTest.kt): `ownerRemovesMemberRevokingAccessAndInvitesButKeepingShares` confirms removal in the app. The removed account loses the group from its list and gets HTTP 404 for its summary. A visitor can no longer preview or accept the invitation created by the removed member (HTTP 404), and can still preview the invitation created by the owner. A remaining member reads the unchanged CAD 30 bill and all three shares. The owner sees the former member's CAD 10 share on the expanded bill. | — |
| Delete a Group Member — ordinary member | `ordinaryMemberCannotRemoveAnotherMember` checks that the app offers no removal control for another ordinary member. The removal request receives HTTP 403. The targeted member can still read the group, its three members and the saved bill. | — |
| Delete an Expense Group | The owner-leave test cancels deletion and checks the bill remains accessible, then confirms deletion. All three accounts lose the group from their lists and receive HTTP 404 for its expense summary. A previously working invitation returns HTTP 404 on preview and acceptance. The ordinary-member leave test also checks that the Delete action is absent and the delete endpoint rejects that member with HTTP 403. | — |

UC-03 uses [PersonalBillSharingE2eTest.kt](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/PersonalBillSharingE2eTest.kt) with a signed-in fixture and a saved personal expense. [UC-03 instrumentation log](res/testing/android-uc03-2026-11-28.txt).

### Feature 3 — Let’s Go Dutch

[LetsGoDutchFullStackE2eTest.ownerFinalizesTheMembersItemClaim](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/LetsGoDutchFullStackE2eTest.kt) runs against the real backend with `ledgerFullStack=true`. It switches accounts and reopens the group. [LiveClaimE2eTest](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/LiveClaimE2eTest.kt) keeps the Android receipt open while a second authenticated account acts through the real claim API. Its test controls affect only the disposable backend.

| Use case and scenario | Existing test and observed behavior | Missing E2E checks |
| --- | --- | --- |
| Start a Split Session | `ownerFinalizesTheMembersItemClaim` enters Burger (CAD 12) and Fries (CAD 6) and sees 0 of 2 units claimed. | UC-01 checks prefilled quantity, unit price, total, tax and tip. Starting the session from that prefill, choosing the payer, mismatched totals and the 1–20 quantity and 200-unit limits remain open. |
| Claim Receipt Items (UC-04), success 1–5 | The earlier Dutch test switches accounts to check a persisted claim. `openReceiptReflectsPeerOwnershipAndAmountsWithoutRefresh` checks that a peer claiming Burger changes the open receipt from 0/2 to 1/2, assigned/unassigned from CAD 0/18 to 12/6, and the peer share from CAD 0 to 13.80 with tax and tip. The observer claims Fries and checks Release, CAD 6.90 and both saved owners. **Passed in all three full-class runs after the entry fix, Nov 28.** | See Release below for the rest of step 5. |
| UC-04, failure 3a | `competingClaimShowsWinnerAndAllowsAnotherItem` holds the Android claim in flight, commits the peer claim for the same Burger and version, then checks the Android request returns 409. The losing user sees the winner and can claim Fries. **Passed, Nov 28.** | — |
| UC-04, failure 3b | `disconnectedReceiptPausesClaimsAndRecoversOnReconnect` drops the observer socket, checks the pause warning and disabled claims, and has the peer claim Burger during the outage. After reconnection it checks the updated owner and amounts and claims Fries. **Passed, Nov 28.** | — |
| Release Receipt Items (UC-04, step 5) | `releasedItemBecomesAvailableLiveAndCanBeClaimedByObserver` keeps the receipt open while the peer releases Burger. Assigned/unassigned changes from CAD 18/0 to CAD 6/12, the peer share becomes zero, and Burger becomes claimable. The observer claims it, sees CAD 20.70 including tax and tip, and the peer reads back the new owner. **Passed, Nov 28.** | — |
| Release permission (UC-04) | `onlyTheClaimantCanReleaseAnItem` sees Taken and no Release control for the peer’s Burger. The API rejects a release by the observer with HTTP 403 and the split snapshot stays identical. The observer then claims and releases their own Fries through the UI. The peer confirms Fries is available and Burger still belongs to them. **Passed, Nov 28.** | — |
| View Live Allocations and Totals | `ownerFinalizesTheMembersItemClaim` observes 0/2, 1/2 and 2/2 claimed across the flow, then checks final posted shares. The UC-04 tests verify the displayed subtotal, tax and tip, the live assigned/unassigned amounts and running member shares, including recovery after reconnect. **Passed, Nov 28 (UC-04).** | — |
| Finalize a Split Session | `ownerFinalizesTheMembersItemClaim` claims the last unit, finalizes, checks the saved notice and opens the posted bill as the member to verify CAD 12 and CAD 6. | Proportional tax/tip and remainder cents, exactly one posted expense, owner-only finalization with all units claimed, and rejection of later claims or edits. |

## NFR location

Both suites are in [backend/tests/nfr/](../backend/tests/nfr/) and run with `scripts/run-backend-nfr-tests.ps1` (or `.sh`). They use the real HTTP app, Socket.IO server and an isolated in-memory MongoDB; nothing is mocked. The `all` GitHub Actions job also runs them. [Execution log](res/testing/backend-nfr-2026-11-27.txt) (commit `c032fd1`).

| NFR | Test file | Result |
| --- | --- | --- |
| NFR-1 — Access Control and Privacy | [accessControl.test.ts](../backend/tests/nfr/accessControl.test.ts) | 9 / 9 passed |
| NFR-2 — Real-Time Responsiveness | [realTimeResponsiveness.test.ts](../backend/tests/nfr/realTimeResponsiveness.test.ts) | 2 / 2 passed |

**NFR-1 — Access Control and Privacy.** The test reads the route table of the real Express app and fails if any route is missing from both the list of 31 protected routes and the list of 11 public ones, so a new route cannot skip the checks. Every protected route is sent with no session, an unknown session, an expired session and a signed-out session; each must return 401 with a Bearer challenge, and a dump of every MongoDB collection must be the same before and after. The 17 routes that expose one group's data are sent with a valid session of a user outside the group and must return 404 without changing any data, and owner-only actions sent by an ordinary member must return 403. On the live channel, connections without a valid session are refused and a non-member cannot subscribe; after the owner removes one member and another member signs out, the owner's socket receives the next claim and neither of theirs does. HTTPS and WSS in release builds are enforced by the Android client, which refuses non-HTTPS backend addresses outside debug builds, so they are not part of this backend suite. Result: all 9 tests passed.

**NFR-2 — Real-Time Responsiveness.** The test builds the largest case the backend accepts: a group of 100 members, each with a session and a subscribed /dutch socket, and a split session with 200 units. Members claim all 200 units and then release 100 of them, one accepted change at a time. Each delivery is timed from when the claim request was sent until another member's socket receives it, so the time includes the HTTP request, the database write and the broadcast. All 300 × 99 = 29,700 deliveries must arrive, and the 95th percentile must be at most 1 second. For recovery, after 200 claims all 100 members request the group snapshot at once, as after a shared network drop. Every snapshot must show the latest version, and the 95th percentile must be at most 2 seconds, which with the app's 3-second poll keeps recovery within 5 seconds (Requirements and Design, Section 3.8). Result: delivery median 258 ms, 95th percentile 307 ms, maximum 349 ms; snapshot median 766 ms, 95th percentile 821 ms, maximum 823 ms. The test runs on one machine, so mobile network delay is not included.

## Jest Coverage

On November 28, 2026, the combined Jest run passed **38 suites and 723 tests** across all 54 TypeScript files in `backend/src`. It covered **2,323/2,323 statements, 1,558/1,558 branches, 377/377 functions and 1,854/1,854 lines**. Jest maps coverage to TypeScript source and imports compiler helpers from `tslib`. The combined command enforces 100% on each metric.

| Local run | Passed suites / tests | Statements | Branches | Functions | Lines |
| --- | ---: | ---: | ---: | ---: | ---: |
| Without mocks | 18 / 365 | 82.43% | 76.95% | 88.06% | 86.56% |
| With mocks | 20 / 358 | 86.18% | 75.22% | 86.73% | 90.18% |
| **Combined** | **38 / 723** | **100%** | **100%** | **100%** | **100%** |

The combined command runs `tests/mock/` and `tests/no-mock/` together. Alongside HTTP and Socket.IO scenarios, it includes server startup and shutdown, the seed command, and three tests that call the exported monetary calculation interfaces directly. The combined run selects only these two directories. The full backend run, including unit and NFR tests, passed all 864 tests in 49 suites. [Server startup](../backend/tests/mock/serverCommand.test.ts) · [Server shutdown](../backend/tests/mock/serverShutdown.test.ts) · [Seed command](../backend/tests/mock/seedExpenseGroup.test.ts) · [Calculation tests](../backend/tests/no-mock/ledgerCalculationContracts.test.ts).

The screenshots below show the November 20, 2026 Istanbul reports. That run covered 33 TypeScript files. [November 20 console results and commands](res/testing/coverage-2026-11-20/results.txt).

The previous GitHub Actions evidence for commit `43b5d0a` is archived separately. [Historical CI run](https://github.com/WYJ529/Ledger/actions/runs/44837686701) · [Artifact provenance](res/testing/coverage-43b5d0a/provenance.txt).

### Without mocks

**Whole backend:**

![No-mock Jest coverage: whole-backend totals and directories](res/testing/coverage-2026-11-20/no-mock-overview.png)

**All 27 files in `src`:**

![No-mock Jest coverage: every src file](res/testing/coverage-2026-11-20/no-mock-src.png)

**`src/config`:**

![No-mock Jest coverage: environment configuration](res/testing/coverage-2026-11-20/no-mock-config.png)

**All 5 files in `src/ledger`:**

![No-mock Jest coverage: every ledger file](res/testing/coverage-2026-11-20/no-mock-ledger.png)

### With mocks

**Whole backend:**

![Mocked Jest coverage: whole-backend totals and directories](res/testing/coverage-2026-11-20/mock-overview.png)

**All 27 files in `src`:**

![Mocked Jest coverage: every src file](res/testing/coverage-2026-11-20/mock-src.png)

**`src/config`:**

![Mocked Jest coverage: environment configuration](res/testing/coverage-2026-11-20/mock-config.png)

**All 5 files in `src/ledger`:**

![Mocked Jest coverage: every ledger file](res/testing/coverage-2026-11-20/mock-ledger.png)

### Without and with mocks combined

**Whole backend:**

![Combined-interface Jest coverage: whole-backend totals and directories](res/testing/coverage-2026-11-20/interface-overview.png)

**All 27 files in `src`:**

![Combined-interface Jest coverage: every src file](res/testing/coverage-2026-11-20/interface-src.png)

**`src/config`:**

![Combined-interface Jest coverage: environment configuration](res/testing/coverage-2026-11-20/interface-config.png)

**All 5 files in `src/ledger`:**

![Combined-interface Jest coverage: every ledger file](res/testing/coverage-2026-11-20/interface-ledger.png)

## How to run Tests

**Test running prerequisites:**

- Backend: Node.js 22.13+ within 22.x and npm 10+. Install locked dependencies with `npm ci`. Interface tests use isolated MongoDB processes and do not need a development database or OpenAI key. Network access may be needed for dependency installation, MongoDB binary download and the real Google verifier's certificate retrieval.
- Android: JDK 17, the SDK required by `frontend/`, and one running emulator. Preserve `sdk.dir` in `frontend/local.properties`. Dependencies and emulator images must be installed first.

**Existing local personal-ledger UI tests (PowerShell, repository root):**

```powershell
cd frontend
.\gradlew.bat :app:connectedDebugAndroidTest `
  '-Pandroid.testInstrumentationRunnerArguments.class=com.example.cpen321application.e2e.LedgerUiTest' --console=plain
cd ..
```

The historical November 20 Android run used main `1626ab9f0ac44f74645e29de3a35957c15d0ea66` plus the test repairs described above; the execution log records hashes of the modified test files.

This selects LedgerUiTest. Five methods can run without a backend. Both UC-02 methods require the disposable backend and the ledgerFullStack argument. Open `frontend/app/build/reports/androidTests/connected/debug/index.html` after a run; this generated local report is not committed evidence.

**Full-stack E2E (app + Node backend):** no `.env` or OpenAI key is required. The runner starts a real isolated MongoDB process and stops after 15 minutes. Initial installation and MongoDB binary download may require internet access; the tested group flows use local services. Keep `API_BASE_URL=http://10.0.2.2:3000` in `frontend/local.properties`. In one terminal:

```powershell
cd backend
npm ci
npm run build
$env:LEDGER_TEST_PORT = '3000'
node tests/helpers/membership-test-server.cjs
```

In a second terminal, with only the emulator connected:

```powershell
cd frontend
.\gradlew.bat :app:connectedDebugAndroidTest `
  '-Pandroid.testInstrumentationRunnerArguments.class=com.example.cpen321application.e2e.GroupBillFullStackE2eTest,com.example.cpen321application.e2e.RenameExpenseGroupE2eTest,com.example.cpen321application.e2e.EditGroupExpenseE2eTest,com.example.cpen321application.e2e.LeaveExpenseGroupE2eTest,com.example.cpen321application.e2e.RemoveGroupMemberE2eTest,com.example.cpen321application.e2e.LetsGoDutchFullStackE2eTest,com.example.cpen321application.e2e.PersonalBillSharingE2eTest,com.example.cpen321application.e2e.CreateExpenseGroupE2eTest,com.example.cpen321application.e2e.LiveClaimE2eTest,com.example.cpen321application.e2e.ReceiptImportE2eTest,com.example.cpen321application.e2e.LedgerUiTest#unavailableExchangeRatePreservesReviewAndRetriesAtomically' `
  '-Pandroid.testInstrumentationRunnerArguments.ledgerFullStack=true' --console=plain
cd ..
```

To run the cloud backup scenarios, use the same disposable backend and an empty test installation on a Pixel 9 / API 36 emulator. The tests register fresh accounts, seed the device with two transactions and exercise whole-ledger replacement. The fixture checks that the local ledger is empty before seeding. From `frontend/`:

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest `
  '-Pandroid.testInstrumentationRunnerArguments.class=com.example.cpen321application.e2e.CloudBackupE2eTest' `
  '-Pandroid.testInstrumentationRunnerArguments.ledgerFullStack=true' --console=plain
```

To reproduce the five-UC run, start the disposable backend above, connect the Pixel 9 / API 36 emulator and run from `frontend/`:

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest `
  '-Pandroid.testInstrumentationRunnerArguments.class=com.example.cpen321application.e2e.LedgerUiTest#csvFilePickerRequiresDuplicateReviewBeforeAtomicImport,com.example.cpen321application.e2e.LedgerUiTest#unavailableExchangeRatePreservesReviewAndRetriesAtomically,com.example.cpen321application.e2e.ReceiptImportE2eTest,com.example.cpen321application.e2e.PersonalBillSharingE2eTest,com.example.cpen321application.e2e.LiveClaimE2eTest,com.example.cpen321application.e2e.CreateExpenseGroupE2eTest' `
  '-Pandroid.testInstrumentationRunnerArguments.ledgerFullStack=true' --console=plain
```

To run only the two UC-02 methods, use the same disposable backend and run from `frontend/`:

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest `
  '-Pandroid.testInstrumentationRunnerArguments.class=com.example.cpen321application.e2e.LedgerUiTest#csvFilePickerRequiresDuplicateReviewBeforeAtomicImport,com.example.cpen321application.e2e.LedgerUiTest#unavailableExchangeRatePreservesReviewAndRetriesAtomically' `
  '-Pandroid.testInstrumentationRunnerArguments.ledgerFullStack=true' --console=plain
```

Registration is rate-limited per client, so restart the backend if you repeat the run many times within a few minutes.

**Backend interface tests (from the repository root):**

```powershell
cd backend
npm ci
npm run test:no-mock
npm run test:mock
npm run test:interface
cd ..
```

`test:no-mock` and `test:mock` run each folder with coverage (`backend/coverage/no-mock/`, `backend/coverage/mock/`); `test:interface` runs both together (`backend/coverage/interface/`). `npm test` runs every backend suite, including `tests/unit/`.

**Backend NFR tests (from the repository root):**

```powershell
.\scripts\run-backend-nfr-tests.ps1
```

On macOS or Linux, run `bash scripts/run-backend-nfr-tests.sh`. The NFR-2 suite takes about 90 seconds.

### Saving frontend execution evidence

Use any clearly named evidence files; the course does not require the old `android-e2e.txt` or `android-e2e.xml` names. Capture the selected Gradle command output, actual source SHA, environment, selected classes, and each test's passed/failed/skipped status. Preserve the generated Android report or JUnit XML when available; XML is supporting evidence, not a specifically mandated format. A successful Gradle build with skipped full-stack tests is not a passing full-stack run. Review logs for credentials/personal data before committing them.

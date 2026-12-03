# Testing

## Change History

| Date | Sections | Change |
| --- | --- | --- |
| 12/02/2026 | API, frontend, NFRs, Jest | Updated API links and frontend scenarios, including separate mocked and unmocked Socket.IO `unsubscribe` groups. Recorded the combined interface rerun, coverage screenshots at `6769d5d`, NFR-2 repair runs, equal-split and Dutch device results, and team-reported device checks. |
| 11/29/2026 | Frontend | Recorded the signed-in CSV rerun after merging main and the device results for editing expenses, leaving or deleting groups, and removing members. |
| 11/28/2026 | Frontend, backend, Jest | Mapped the three features and five formal use cases to E2E tests. Added results for cloud backups, group renaming and claim recovery. Updated the backend test locations and combined interface coverage. |
| 11/27/2026 | NFRs | Added access-control and real-time responsiveness results and their execution log. |
| 11/20/2026 | Jest | Archived the per-suite coverage reports and screenshots. |
| 11/19/2026 | Backend, execution instructions | Updated test locations, execution prerequisites and evidence. Moved authentication validation cases to real-database tests and added dependency-isolation checks. |
| 11/18/2026 | Backend, frontend | Organized mocked and unmocked tests by interface and added Android E2E tests against the Node backend. |
| 11/02/2026 | Initial version | Recorded personal-ledger E2E and bill-import backend results. |

## Backend API Tests

| Interfaces | Describe group without mocks | Describe group with mocks | Components mocked |
| --- | --- | --- | --- |
| `POST /api/auth/register` | [accountAuth.test.ts:13](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/accountAuth.test.ts#L13) | [accountAuth.test.ts:26](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/accountAuth.test.ts#L26) | In-memory user/session stores, user lookup and insert failures, password hashing and the rate-limit clock. |
| `POST /api/auth/login` | [accountAuth.test.ts:127](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/accountAuth.test.ts#L127) · [accountSessions.test.ts:10](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/accountSessions.test.ts#L10) | [accountAuth.test.ts:185](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/accountAuth.test.ts#L185) | In-memory user/session stores, including a rejected username lookup. |
| `GET /api/users/me` | [accountSessions.test.ts:85](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/accountSessions.test.ts#L85) | [accountAuth.test.ts:285](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/accountAuth.test.ts#L285) | In-memory user/session stores, including missing users, invalid session data and failed session reads. |
| `POST /api/auth/logout` | [accountSessions.test.ts:126](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/accountSessions.test.ts#L126) | [accountAuth.test.ts:247](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/accountAuth.test.ts#L247) | In-memory user/session stores with an injected session deletion failure. |
| `PATCH /api/users/me` | [accountSettings.test.ts:15](../backend/tests/no-mock/accountSettings.test.ts#L15) | [accountCredentials.test.ts:11](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/accountCredentials.test.ts#L11) · [accountSettings.test.ts:24](../backend/tests/mock/accountSettings.test.ts#L24) | User/session stores, profile update queries and the Google ID-token verifier for credential changes. |
| `DELETE /api/users/me` | [accountSettings.test.ts:106](../backend/tests/no-mock/accountSettings.test.ts#L106) | [accountSettings.test.ts:7](../backend/tests/mock/accountSettings.test.ts#L7) | In-memory user and session stores. The deletion spy rejects the write and records the authenticated caller’s ID. |
| `POST /api/groups/:groupId/shared-entries` | [entrySharing.test.ts:18](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/entrySharing.test.ts#L18) | [entrySharing.test.ts:15](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/entrySharing.test.ts#L15) | Expense creation failures and duplicate-key races; failed group lookup. |
| `GET /api/groups/:groupId/expenses/:expenseId/personal-entry` | [personalEntry.test.ts:21](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/personalEntry.test.ts#L21) | [personalEntryImport.test.ts:14](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/personalEntryImport.test.ts#L14) | Expense and group lookup failures; expense lookup call count. |
| `POST /api/groups/:groupId/expenses/:expenseId/personal-entry/imported` | [personalEntryImport.test.ts:23](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/personalEntryImport.test.ts#L23) | [personalEntryImport.test.ts:39](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/personalEntryImport.test.ts#L39) | Expense lookup and import-mark update failures. |
| `POST /api/auth/google` | [googleAuth.test.ts:20](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/googleAuth.test.ts#L20) | [googleAuth.test.ts:35](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/googleAuth.test.ts#L35) | Google ID-token verification and user/session stores. |
| `POST /api/auth/google/register` | [googleAuth.test.ts:43](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/googleAuth.test.ts#L43) | [googleAuth.test.ts:196](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/googleAuth.test.ts#L196) | Google ID-token verification and user/session stores. |
| `POST /api/auth/google/link` | [googleAuth.test.ts:56](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/googleAuth.test.ts#L56) | [googleAuth.test.ts:284](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/googleAuth.test.ts#L284) | Google ID-token verification, user/session stores and conditional MongoDB user updates. |
| `GET /api/groups` | [groupExpenses.test.ts:77](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/groupExpenses.test.ts#L77) | [groupSummary.test.ts:13](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/groupSummary.test.ts#L13) | `GroupModel.find` query execution rejects. |
| `GET /api/groups/:groupId/summary` | [groupExpenses.test.ts:93](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/groupExpenses.test.ts#L93) | [groupSummary.test.ts:30](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/groupSummary.test.ts#L30) | `GroupModel.findOne` and `ExpenseModel.aggregate` for membership reads, aggregate results and failures. |
| `POST /api/groups/:groupId/expenses` | [groupExpenses.test.ts:167](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/groupExpenses.test.ts#L167) | [groupExpenses.test.ts:21](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/groupExpenses.test.ts#L21) | `ExpenseModel.create` for failed inserts and duplicate-key retries. |
| `PUT /api/groups/:groupId/expenses/:expenseId` | [groupExpenses.test.ts:501](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/groupExpenses.test.ts#L501) | [groupExpenses.test.ts:69](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/groupExpenses.test.ts#L69) | `ExpenseModel.findOneAndUpdate` rejects or matches no expense. |
| `DELETE /api/groups/:groupId/expenses/:expenseId` | [groupExpenses.test.ts:747](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/groupExpenses.test.ts#L747) | [groupExpenseDeletion.test.ts:15](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/groupExpenseDeletion.test.ts#L15) | `ExpenseModel.findOne` and `deleteOne` for failed reads, failed deletes and zero deleted rows. |
| `POST /api/groups` | [groupManagement.test.ts:68](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/groupManagement.test.ts#L68) | [groupManagement.test.ts:14](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/groupManagement.test.ts#L14) | `GroupModel.create` and `GroupInvitationModel.create` for group and initial invitation failures. |
| `GET /api/groups/invitations/:token` | [groupManagement.test.ts:164](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/groupManagement.test.ts#L164) | [groupInvitations.test.ts:14](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/groupInvitations.test.ts#L14) | `GroupInvitationModel.findOne` rejects. |
| `POST /api/groups/invitations/:token/accept` | [groupManagement.test.ts:216](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/groupManagement.test.ts#L216) | [groupInvitations.test.ts:30](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/groupInvitations.test.ts#L30) | `GroupModel.findOneAndUpdate` and `exists` for failed membership changes; spy on membership event publication. |
| `POST /api/groups/:groupId/invitations` | [groupManagement.test.ts:261](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/groupManagement.test.ts#L261) | [groupInvitations.test.ts:70](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/groupInvitations.test.ts#L70) | `GroupInvitationModel.create` rejects. |
| `PUT /api/groups/:groupId/name` | [groupManagement.test.ts:296](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/groupManagement.test.ts#L296) | [groupManagement.test.ts:52](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/groupManagement.test.ts#L52) | `GroupModel.findOneAndUpdate` rejects or matches no group. |
| `DELETE /api/groups/:groupId` | [groupManagement.test.ts:324](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/groupManagement.test.ts#L324) | [groupManagement.test.ts:82](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/groupManagement.test.ts#L82) | `GroupModel.updateOne` rejects or changes no group; spy on membership event publication. |
| `GET /invite/:token` | [groupManagement.test.ts:359](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/groupManagement.test.ts#L359) | [groupInvitations.test.ts:87](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/groupInvitations.test.ts#L87) | Invitation and group lookups reject independently. |
| `GET /.well-known/assetlinks.json` | [groupManagement.test.ts:393](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/groupManagement.test.ts#L393) | [publicEndpoints.test.ts:54](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/publicEndpoints.test.ts#L54) | User and session lookup spies reject if called. |
| `POST /api/groups/:groupId/leave` | [groupMembership.test.ts:9](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/groupMembership.test.ts#L9) | [groupMembership.test.ts:22](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/groupMembership.test.ts#L22) | `GroupModel.findOneAndUpdate` rejects or matches no group; spy on membership event publication. |
| `DELETE /api/groups/:groupId/members/:memberId` | [groupMemberRemoval.test.ts:10](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/groupMemberRemoval.test.ts#L10) | [groupMembership.test.ts:42](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/groupMembership.test.ts#L42) | `GroupModel.findOneAndUpdate` rejects or matches no group; spy on membership event publication. |
| `GET /health` | [health.test.ts:6](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/health.test.ts#L6) | [publicEndpoints.test.ts:39](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/publicEndpoints.test.ts#L39) | User and session lookup spies reject if called. |
| `GET /api/ledger-saves` | [ledgerSaves.test.ts:13](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/ledgerSaves.test.ts#L13) | [ledgerSaves.test.ts:31](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/ledgerSaves.test.ts#L31) | In-memory user/session and ledger save stores, including stubbed or rejected slot listings. |
| `GET /api/ledger-saves/:slot` | [ledgerSaves.test.ts:31](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/ledgerSaves.test.ts#L31) | [ledgerSaves.test.ts:107](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/ledgerSaves.test.ts#L107) | In-memory user/session and ledger save stores, including a rejected slot lookup. |
| `PUT /api/ledger-saves/:slot` | [ledgerSaveRevisions.test.ts:10](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/ledgerSaveRevisions.test.ts#L10) · [ledgerSaves.test.ts:63](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/ledgerSaves.test.ts#L63) | [ledgerSaves.test.ts:152](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/ledgerSaves.test.ts#L152) | In-memory user/session and ledger save stores, plus failures in save creation, money parsing, formatting and conversion. |
| `PATCH /api/ledger-saves/:slot` | [ledgerSaveRevisions.test.ts:35](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/ledgerSaveRevisions.test.ts#L35) | [ledgerSaves.test.ts:303](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/ledgerSaves.test.ts#L303) | In-memory user/session and ledger save stores, including a rejected rename. |
| `DELETE /api/ledger-saves/:slot` | [ledgerSaveRevisions.test.ts:67](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/ledgerSaveRevisions.test.ts#L67) | [ledgerSaves.test.ts:370](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/ledgerSaves.test.ts#L370) | In-memory user/session and ledger save stores, including a rejected deletion. |
| `GET /api/ledger/meta` | [ledgerServices.test.ts:26](../backend/tests/no-mock/ledgerServices.test.ts#L26) | [ledgerServices.test.ts:57](../backend/tests/mock/ledgerServices.test.ts#L57) | Stub extractor and FX provider; test-controlled recognition API key. |
| `GET /api/ledger/exchange` | [ledgerServices.test.ts:43](../backend/tests/no-mock/ledgerServices.test.ts#L43) | [ledgerServices.test.ts:80](../backend/tests/mock/ledgerServices.test.ts#L80) | Frankfurter HTTP fetch and injected FX quote provider. |
| `POST /api/ledger/imports/preview` | [ledgerServices.test.ts:70](../backend/tests/no-mock/ledgerServices.test.ts#L70) | [ledgerServices.test.ts:178](../backend/tests/mock/ledgerServices.test.ts#L178) | OpenAI HTTP fetch and injected document extractor. |
| `POST /api/ledger/imports/statement-preview` | [ledgerServices.test.ts:114](../backend/tests/no-mock/ledgerServices.test.ts#L114) | [ledgerServices.test.ts:43](../backend/tests/mock/ledgerServices.test.ts#L43) | Document extractor spy. A legacy upload returns HTTP 410 with upgrade instructions and never calls the extractor. |
| `Socket.IO /dutch connection` | [splitSessionLive.test.ts:46](../backend/tests/no-mock/splitSessionLive.test.ts#L46) | [splitSessionLive.test.ts:30](../backend/tests/mock/splitSessionLive.test.ts#L30) | Session verification and joining the private user room. |
| `Socket.IO /dutch unsubscribe` | [splitSessionLive.test.ts:118](../backend/tests/no-mock/splitSessionLive.test.ts#L118) | [splitSessionLive.test.ts:84](../backend/tests/mock/splitSessionLive.test.ts#L84) | A rejected `socket.leave(groupId)` causes a server disconnect. |
| `Socket.IO /dutch subscribe` | [splitSessionLive.test.ts:138](../backend/tests/no-mock/splitSessionLive.test.ts#L138) | [splitSessionLive.test.ts:102](../backend/tests/mock/splitSessionLive.test.ts#L102) | Session rechecks and group membership lookups during subscription. |
| `Socket.IO /dutch onGroupUpdated` | [splitSessionLive.test.ts:192](../backend/tests/no-mock/splitSessionLive.test.ts#L192) | [splitSessionLive.test.ts:150](../backend/tests/mock/splitSessionLive.test.ts#L150) | Publisher roster lookup (`GroupModel.findOne`) fails before claim-event delivery. |
| `Socket.IO /dutch onGroupChanged` | [splitSessionLive.test.ts:324](../backend/tests/no-mock/splitSessionLive.test.ts#L324) | [splitSessionLive.test.ts:171](../backend/tests/mock/splitSessionLive.test.ts#L171) | The broadcast session lookup fails or finishes during shutdown. The adapter spy checks that the change is withheld. |
| `Socket.IO /dutch onGroupMembershipChanged` | [splitSessionLive.test.ts:360](../backend/tests/no-mock/splitSessionLive.test.ts#L360) | [splitSessionLive.test.ts:221](../backend/tests/mock/splitSessionLive.test.ts#L221) | Publisher roster lookup (`GroupModel.findOne`) fails before membership-event delivery. |
| `POST /api/groups/:groupId/split-sessions` | [splitSessions.test.ts:94](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/splitSessions.test.ts#L94) | [splitSessions.test.ts:69](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/splitSessions.test.ts#L69) | Split session creation errors and duplicate-key races; spies on authentication, membership reads and publication. |
| `GET /api/groups/:groupId/snapshot` | [splitSessions.test.ts:225](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/splitSessions.test.ts#L225) | [splitSessions.test.ts:112](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/splitSessions.test.ts#L112) | Split session queries and expense writes during recovery; spies on authentication and membership reads. |
| `POST /api/split-sessions/:sessionId/claims` | [splitSessions.test.ts:287](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/splitSessions.test.ts#L287) | [splitSessions.test.ts:157](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/splitSessions.test.ts#L157) | Split session reads and conditional claim writes; spy on event publication. |
| `POST /api/split-sessions/:sessionId/finalize` | [splitSessions.test.ts:443](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/splitSessions.test.ts#L443) | [splitSessions.test.ts:231](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/splitSessions.test.ts#L231) | Conditional split session updates, stale reads and expense creation failures during finalization. |
| `GET /api/operations/:operationKey` | [splitSessions.test.ts:675](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/splitSessions.test.ts#L675) | [splitSessions.test.ts:394](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/splitSessions.test.ts#L394) | Split session and group lookups for operation recovery. |

Unknown routes return HTTP 404. [health.test.ts:20](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/health.test.ts#L20) · [publicEndpoints.test.ts:80](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/publicEndpoints.test.ts#L80).

## Backend Tests in GitHub Actions

The [backend test workflow](../.github/workflows/backend-tests.yml) runs on pushes to `main`, pull requests targeting `main`, and manual runs. The `all` matrix entry runs the complete backend suite, including unit, interface, and NFR tests. The other three matrix entries report coverage for unmocked, mocked, and combined interface tests.

## Front-end E2E Tests

The tables map the [use cases and formal scenario steps (§2.4–2.5)](Requirements_and_Design.md) to the [Android E2E suite](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/). Each row describes the Android E2E assertions unless another test layer is named. Dated results refer to the linked execution logs. Step numbers refer to the five formal use cases.

The three main features contain 25 use cases in §2.4. Authentication and account management have five additional use cases listed separately. The tables below map the five formal use cases in §2.5, including all ten numbered failure flows. [Coverage audit #160](https://github.com/WYJ529/Ledger/issues/160)

| Feature | Formal use case | Failure paths exercised | Selected tests |
| --- | --- | --- | ---: |
| Personal Expense Tracking | UC-01, import a receipt | 5a oversized PDF, 7a recognition failure and retry | 5 |
| Personal Expense Tracking | UC-02, resolve duplicates | 3a unresolved selection, 6a exchange-rate outage and retry | 2 |
| Group Expense Tracking | UC-03, reuse a personal bill | 3a partial share and retry, 8a changed share and reconfirmation | 3 |
| Group Expense Tracking | UC-05, create a group | 3a blank name, 4a lost connection and retained form | 3 |
| Let’s Go Dutch | UC-04, claim receipt items | 3a competing claim, 3b disconnect and reconnect | 5 |

**Frontend verification by run**

| Date and source | Test scope and environment | Recorded result |
| --- | --- | --- |
| November 27, 2026 · [PR #174](https://github.com/WYJ529/Ledger/pull/174), head `71a493e` | Pixel 9 / API 36 · includes the equal-split bill and Dutch finalization UI tests | The PR reports **8/8 E2E passed**. Its [test table](https://github.com/WYJ529/Ledger/blob/71a493e19eecaf7a16bbaa3a7f9cc8a51c919fff/documentation/Testing.md) records both flows as passed. The November 20 runner output uses earlier test implementations. |
| November 28, 2026 · [PR #187 device log](res/testing/android-uc01-to-uc05-2026-11-28.txt) | UC-01–UC-05 E2E on Pixel 9 / API 36, using one app installation and disposable backend with controlled recognition and recovery exchange-rate responses | **18/18 passed** in 437.576 s, zero skipped. |
| December 2, 2026 · [Android runner log](res/testing/android-equal-dutch-pixel9-2026-12-02.txt) | Pixel 9 / API 36 · equal-split expense and Dutch finalization | **2/2 passed in both runs** (64.737 s and 62.143 s), zero skipped. The member saw CAD 15 each on the CAD 30 bill and CAD 12 / CAD 6 on the finalized Dutch bill. |
| December 2, 2026 · [PR #190](https://github.com/WYJ529/Ledger/pull/190), head `a34603e` | Android unit tests | **117 passed**, as reported in the PR. The PR also reports emulator checks for notices, group creation, deletion permissions and transaction filtering, without a device model or pass count. The final header alignment received build and unit checks only. |
| December 2, 2026 · [PR #191](https://github.com/WYJ529/Ledger/pull/191), head `2358e12` | Pixel 3a · `GroupMembershipUiTest` and `GroupSettingsUiTest` | **18 passed, 1 failed.** All confirmation-dialog tests passed. The PR reports that `keepsZeroDecimalMealInputsWhenMembershipChanges` also failed on main at `3f982be`. |
| December 2, 2026 · [Android runner log](res/testing/android-jpy-membership-pixel9-2026-12-02.txt), main `ec3fd37` | Pixel 9 / API 36 · `keepsZeroDecimalMealInputsWhenMembershipChanges` only | **1 run, 1 failed.** The test timed out after 10 seconds waiting for Taylor to appear in the bill editor. |
| Reported December 2, 2026 · team follow-up | Pixel 9 · full rerun of `GroupMembershipUiTest` and `GroupSettingsUiTest` | **19/19 passed**, as reported by the team. |

**Additional Pixel 9 / API 36 results**

| Date (2026) | Scope | Recorded result |
| --- | --- | --- |
| Nov 28 | UC-01 receipt import | **5/5 passed** in 148.485 s. [UC-01 runner output](res/testing/android-uc01-2026-11-28.txt) |
| Nov 28 | Rename an expense group | 1/1 passed in 31.036 s. [Runner output](res/testing/android-group-rename-2026-11-28.txt) |
| Nov 28 | Save and restore cloud backups, including a competing write from a second session | 3/3 passed in 164.839 s. [Runner output](res/testing/android-cloud-backup-2026-11-28.txt) |
| Nov 28 | UC-04 claim entry after a transient snapshot failure or a subscription refresh | Two targeted UI regressions passed. After the entry fix, the five E2E tests passed in three consecutive runs (5/5 each). [Initial release run and retry](res/testing/android-uc04-release-2026-11-28.txt) · [Post-fix runs](res/testing/android-uc04-entry-2026-11-28.txt) |
| Nov 29 | UC-02 signed-in CSV import after merging main, including duplicate decisions and exchange-rate recovery | 2/2 passed in 101.637 s. [Device output and APK hashes](res/testing/android-uc02-pr187-2026-11-29.txt) |
| Nov 29 | Edit group expenses | 5/5 passed in 112.582 s. [Runner output](res/testing/android-group-expense-edit-2026-11-29.txt) |
| Nov 29 | Leave or delete a group | 3/3 passed in 62.008 s. [Runner output](res/testing/android-leave-group-2026-11-29.txt) |
| Nov 29 | Remove a group member | 2/2 passed in 41.048 s. [Runner output](res/testing/android-remove-member-2026-11-29.txt) |

The UC-04 and UC-05 rows below describe assertions at `ec3fd37`. Their November 28 results refer to the earlier revision. The individual November 28 logs cover [UC-02 after the checkbox fix](res/testing/android-uc02-2026-11-28.txt), [UC-03](res/testing/android-uc03-2026-11-28.txt), [UC-04](res/testing/android-uc04-2026-11-28.txt) and [UC-05](res/testing/android-uc05-2026-11-28.txt). Earlier Android runs are archived for [November 19](res/testing/android-e2e-2026-11-19.txt) and [November 20 (9/9 passed)](res/testing/android-e2e-2026-11-20.txt).

### Feature 1 — Personal Expense Tracking

The UC-01 methods are in [ReceiptImportE2eTest.kt](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/ReceiptImportE2eTest.kt). The cloud backup methods are in [CloudBackupE2eTest.kt](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/CloudBackupE2eTest.kt). The other methods below are in [LedgerUiTest.kt](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/LedgerUiTest.kt). The UC-02 tests sign in, select a CSV in the Android file picker and submit it with **Extract with OpenAI**. The isolated backend replaces the upstream Responses call. Duplicate review and saving use the device ledger.

#### UC-01 — Import a Receipt

`reviewsAndSavesPersonalReceipt` exercises steps 1–10 through the PDF picker with a controlled recognition response. The test checks that the camera option is displayed. Its import uses a file.

| Spec step | Test action | Expected result |
| --- | --- | --- |
| 1 | Tap **Add a bill** in My Expenses. | Receipt source chooser opens. |
| 2 | Inspect the chooser. | Both **Choose a file** and **Take a photo** appear. |
| 3 | Tap **Choose a file**. | Android document picker opens. |
| 4 | Wait for the system picker's **Show roots** control. | The picker shows **Show roots**. |
| 5 | Select the named PDF published to Downloads. | **Extract with OpenAI** appears. |
| 6 | Before submitting, read the recognition-call count. In `removingSelectedDocumentSkipsRecognition`, tap **Remove document** instead. | Zero recognition calls. Removing the PDF hides Extract, enables file selection and leaves zero saved entries. |
| 7 | Tap **Extract with OpenAI**. | One recognition call. Review opens. |
| 8 | Inspect the merchant, date, Food category and CAD 24 expense. Edit the amount to CAD 25 and apply the change. | Review shows CAD 25. Nothing saved yet for this PDF. |
| 9 | Tap the enabled **Confirm import (1)** button. | **1 transaction imported.** |
| 10 | Read back the record and find the merchant on the dashboard. | One saved receipt matches the merchant, date, category and CAD 25 amount. Merchant appears on the dashboard. |
| 5a → 5a1 | `oversizedPdfReturnsToSourcesWithoutUploading` selects a PDF larger than 20 MiB and dismisses the size warning. | 20 MB warning. Both sources enabled, filename cleared, zero calls and zero saved entries. |
| 7a → 7a1 | `recognitionOutageKeepsDocumentForRetry` submits the PDF during a simulated outage, dismisses the error and retries. | Error shown and file retained. Retry opens review. Two calls, zero saved entries. |

#### UC-02 — Resolve Duplicate Candidates

`csvFilePickerRequiresDuplicateReviewBeforeAtomicImport` covers steps 1–7 and 3a. `unavailableExchangeRatePreservesReviewAndRetriesAtomically` covers 6a.

| Spec step | Test action | Expected result |
| --- | --- | --- |
| 1 | Open the import review for the three CSV rows. | **Possible duplicate** label appears. |
| 2 | Inspect the incoming row and its comparison details. | Merchant, date and amount appear for comparison. Matches identify the ledger or the current import. |
| 3 | Uncheck row 3 to skip one of the two matching CSV rows. | Two rows selected. One still needs attention. |
| 4 | Choose **Keep** for row 1 despite its match in the ledger. | Row 1 Keep checkbox is on. |
| 5 | Check the confirmation button after both decisions. | **Confirm import (2)** is enabled. |
| 6 | Tap **Confirm import (2)**. | **2 transactions imported.** |
| 7 | Search My Expenses for the merchant and read back records saved from this CSV. | Three merchant records: original plus imports of 7 and 12. Saved notes identify rows 1 and 2 only. |
| 3a → 3a1 | Leave the flagged rows selected without acknowledging the matches, then skip only row 3. | Pending count drops from 3 to 1. Confirm stays disabled. |
| 6a → 6a1 | Select a base-currency row and a foreign-currency row with no cached rate. Skip the third row and confirm while the quote is unavailable. Dismiss the error, restore the quote and retry from the open review. | On error: zero writes, review open, row 3 unchecked. After retry: two chosen rows saved, 8 converted to 10 at the expected rate date. |

#### Other personal account use cases (§2.4)

| E2E test | Use case or UI flow | Expected result checked | Log |
| --- | --- | --- | --- |
| `createEditAndDeleteTransactionThroughTheUi` | Manually Add an Entry · Edit Personal Record · Delete Personal Record | The expense reopens with the entered amount, then the edited amount. Confirmed deletion leaves zero matches. | A |
| `bulkDeleteCanCancelAndDeletesOnlyFilteredSelectedRecords` | Delete Personal Record | Cancelling retains all three records. Confirming deletes the two filtered expenses and keeps the income. | A |
| `draftSurvivesActivityRecreationWithoutSaving` | Manually Add an Entry | The draft retains its merchant and amount after recreation. Discarding saves nothing. | A |
| `expensesTabReturnsToDashboardAndReselectionResetsEditor` | Manual-entry navigation | Returning to or reselecting Expenses opens the dashboard. | A |
| `myExpensesIsHomeAndTabsCanBeReopened` | Tab navigation | Expenses opens first. The user can visit Me and Groups and return to the dashboard. | A |
| `csvFilePickerRequiresDuplicateReviewBeforeAtomicImport` | Import a Bank Statement · Convert Currency (menu only) | Only the two chosen CSV rows are saved. The currency menu opens and closes. | B |
| `unavailableExchangeRatePreservesReviewAndRetriesAtomically` | Convert Currency (during import) | After retry, the foreign entry has the expected converted amount and rate date. | B |
| `savesWholeLedgerToThreeSlotsRenamesAndDeletesOne` | Save a Cloud Backup | Three slots contain the ledger. Renaming preserves the snapshot. Confirmed deletion clears only the chosen slot. | C |
| `staleOverwritePreservesPeerSaveUntilUserConfirmsAgain` | Save a Cloud Backup | A stale overwrite preserves the peer’s save until the user confirms again. | C |
| `loadRequiresConfirmationAndRestoresWholeSnapshot` | Load a Cloud Backup | Cancelling keeps local records. Confirming restores the saved ledger and reporting currency while preserving the cloud copy. | C |

Runner logs: [A — ledger UI and navigation](res/testing/android-e2e-2026-11-20.txt) · [B — CSV import and conversion](res/testing/android-uc02-pr187-2026-11-29.txt) · [C — cloud backup and restore](res/testing/android-cloud-backup-2026-11-28.txt).

### Feature 2 — Group Expense Tracking

#### Formal use cases (§2.5)

| Scenario | E2E test | Expected behavior checked |
| --- | --- | --- |
| UC-03 · Reuse a Personal Bill, 1–9 | [`sharesPersonalBillAndReplacesOriginalWithOwnShare`](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/PersonalBillSharingE2eTest.kt) | **1** Open Share to groups. **2** Check the bill, CAD group and two-member split. **3** Select the group and submit. **4** Verify the CAD 30 copy, payer, original details and two CAD 15 shares. **5** Check the saved-copy count. **6** Tap Done and open Import my share in the group. **7** Verify the CAD 15 replacement preview. **8** Confirm. **9** Check the success notice and the original entry updated once. |
| UC-03 · 3a | `retriesRemainingGroupAfterConnectionLoss` | When the second share fails, the app reports the error and one saved copy. Retrying leaves exactly one copy in each group. |
| UC-03 · 8a | `changedAllocationRequiresReviewAndSecondConfirmation` | A concurrent edit changes the preview from CAD 15 to CAD 20. The first confirmation warns and preserves the original CAD 30 entry. The second saves CAD 20. |
| UC-05 · Create an Expense Group, 1–6 | [`createsCadGroupWithOwnerAndInvitation`](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/CreateExpenseGroupE2eTest.kt) | **1** Open Create group. **2** Check the name field and default CAD. **3** Enter a name and leave the description empty. **4** Submit. **5** Check the invitation token and enabled Copy link and Share buttons. **6** Tap Done and verify the named group, with the creator as owner and sole member. |
| UC-05 · 3a | `emptyAndWhitespaceNamesDisableCreation` | Blank and spaces-only names disable Create and leave zero groups. A valid name enables Create. |
| UC-05 · 4a | `retriesWithOriginalFormAfterLostConnection` | A failed submission shows an error and creates no group. The form retains the name, description and USD selection. Retrying creates exactly one group with those values. |

#### Other group scenarios (§2.4)

| Use case | Test and expected result |
| --- | --- |
| Invite a Group Member / Join an Expense Group | [Shared setup](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/FullStackHarness.kt#L66 "createGroupWithMember") previews and accepts the invite. The member sees the owner’s name and the owner sees the member’s name. |
| Rename an Expense Group | A [member’s rename](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/RenameExpenseGroupE2eTest.kt#L41 "ordinaryMemberRenamesGroupAndSeesNewNameAfterReopening") persists after reopening and is visible to the owner. |
| Record a Group Expense / Choose a Split Method | [Equal split](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/GroupBillFullStackE2eTest.kt#L8 "memberReadsTheOwnersEqualSplitInGroupExpenses") gives CAD 15 each on a CAD 30 bill. [Receipt prefill](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/ReceiptImportE2eTest.kt#L193 "groupReceiptPrefillsBillAndItemizedSplit") carries items, tax, tip and total into Dutch only. [Finalization](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/LetsGoDutchFullStackE2eTest.kt#L17 "ownerFinalizesTheMembersItemClaim") posts the claimed shares. |
| Choose a Split Method · manual | [Component](../frontend/app/src/androidTest/java/com/example/cpen321application/ui/GroupExpensesUiTest.kt) checks Equal totals, 100% Percentage splits, proportional Custom tax/tip and existing adjustments. [Backend](../backend/tests/no-mock/groupExpenses.test.ts) verifies stored shares and totals. |
| Choose a Split Method · Custom meal | [Unit](../frontend/app/src/test/java/com/example/cpen321application/MealCalculationTest.kt) checks 5% GST and individual pretax tips. [Component](../frontend/app/src/androidTest/java/com/example/cpen321application/ui/GroupExpensesUiTest.kt) checks mode switching and reopening. [Backend](../backend/tests/no-mock/groupExpenses.test.ts) rejects inconsistent amounts. |
| Edit a Group Expense · permissions and conflicts | [Creator](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/EditGroupExpenseE2eTest.kt#L92 "creatorCanSaveUnchangedThenChangeTheAmount") keeps the revision on unchanged save and updates shares on edit. [Owner](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/EditGroupExpenseE2eTest.kt#L110 "ownerCanEditButCannotOverwriteCreatorsNewerRevision") can edit, but stale saves fail. [Other member](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/EditGroupExpenseE2eTest.kt#L139 "ordinaryMemberCannotEditAnotherMembersBill") has no Edit action (API 403). |
| Edit a Group Expense · historical shares | [Description edits](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/EditGroupExpenseE2eTest.kt#L147 "formerParticipantsArePreservedUntilReallocationToCurrentMembers") preserve former members’ shares. A new total requires reallocation to current members. |
| Edit or delete a finalized Dutch bill | [Owner edit](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/EditGroupExpenseE2eTest.kt#L174 "finalizedDutchBillCannotBeEditedEvenByOwner") is unavailable (API 409). [Component](../frontend/app/src/androidTest/java/com/example/cpen321application/ui/GroupExpensesUiTest.kt) checks Delete. [Backend](../backend/tests/no-mock/groupExpenses.test.ts) checks creator/owner deletion and updated totals. [Retry](../backend/tests/no-mock/splitSessions.test.ts) cannot recreate the bill. |
| Leave an Expense Group · member | [Leaving](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/LeaveExpenseGroupE2eTest.kt#L87 "memberLeavesAndRemainingAccountsKeepTheOriginalShares") revokes access (404) and preserves shares. [Remaining members](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/LeaveExpenseGroupE2eTest.kt#L108 "remainingMemberSeesDepartedMembersShareOnSavedBill") see the former member’s CAD 10 share. |
| Leave an Expense Group · owner / Delete an Expense Group | [Owner cancellation](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/LeaveExpenseGroupE2eTest.kt#L121 "ownerLeavingDeletesGroupForEveryAccount") keeps the bill. Confirmation removes access for everyone and invalidates the invite. [Member deletion](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/LeaveExpenseGroupE2eTest.kt#L87 "memberLeavesAndRemainingAccountsKeepTheOriginalShares") is blocked (403). |
| Delete a Group Member | [Owner removal](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/RemoveGroupMemberE2eTest.kt#L84 "ownerRemovesMemberRevokingAccessAndInvitesButKeepingShares") revokes access and the removed member’s invites. The owner’s invite and historical shares remain. [Member removal attempt](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/RemoveGroupMemberE2eTest.kt#L113 "ordinaryMemberCannotRemoveAnotherMember") fails (403). |

### Feature 3 — Let’s Go Dutch

The live E2E tests keep one Android receipt open while a second account uses the claim API.

| Use case and scenario | Test and expected result |
| --- | --- |
| Claim Receipt Items (UC-04), 1–5 / View Live Allocations and Totals | [Live claim][dutch-claim] · **1** Open Claim items. **2** Check two available units and the receipt subtotal, tax and tip. **3** Claim Fries after the peer takes Burger. **4** Verify the user’s name and Release on the receipt. **5** Verify the peer’s CAD 13.80 appears without refreshing and the user’s share is CAD 6.90. |
| UC-04, 3a · competing claims | [Same-item race][dutch-race] · The losing claim returns 409. The user sees the winner and can claim Fries. |
| UC-04, 3b · lost connection | [Reconnect][dutch-reconnect] · A warning appears and Claim is disabled. Reconnecting shows the peer’s claim and updated share, and the user can claim Fries. |
| Release Receipt Items (UC-04, step 5) | [Live release][dutch-release] · Burger becomes available without refreshing. The peer’s total drops to CAD 0. Reclaiming it raises the observer’s total to CAD 20.70. [Release permissions][dutch-release-permission] · A member can release their own item. Another member’s item has no Release button and the API rejects the attempt (403). |
| Start a Split Session / Finalize a Split Session | [Start and finalize E2E][dutch-session] · The owner starts a two-item split and finalizes after both claims. The member sees CAD 12 and CAD 6 on the posted bill. [Backend finalization][dutch-finalize-api] · Unclaimed items block finalization. Retrying posts no duplicate. Later edits and releases return 409. |

[dutch-session]: ../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/LetsGoDutchFullStackE2eTest.kt#L17 "ownerFinalizesTheMembersItemClaim"
[dutch-release]: ../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/LiveClaimE2eTest.kt#L81 "releasedItemBecomesAvailableLiveAndCanBeClaimedByObserver"
[dutch-release-permission]: ../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/LiveClaimE2eTest.kt#L101 "onlyTheClaimantCanReleaseAnItem"
[dutch-claim]: ../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/LiveClaimE2eTest.kt#L128 "openReceiptReflectsPeerOwnershipAndAmountsWithoutRefresh"
[dutch-race]: ../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/LiveClaimE2eTest.kt#L135 "competingClaimShowsWinnerAndAllowsAnotherItem"
[dutch-reconnect]: ../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/LiveClaimE2eTest.kt#L150 "disconnectedReceiptPausesClaimsAndRecoversOnReconnect"
[dutch-finalize-api]: ../backend/tests/no-mock/splitSessions.test.ts#L537 "Posts one expense once every item is claimed"

## NFR location

Both automated suites use real HTTP, Socket.IO and an isolated MongoDB on one machine. [Test script](../scripts/run-backend-nfr-tests.ps1) · [Requirements §2.6 and §3.8](Requirements_and_Design.md)

**NFR-1 — Access Control and Privacy.** The suite checks route classification, invalid sessions (401), group outsiders (404), owner-only actions (403) and unchanged data after rejection. It also checks that unauthorized, removed and signed-out users cannot receive group updates. All nine checks passed before the NFR-2 repair and in all three post-repair runs. [Tests](../backend/tests/nfr/accessControl.test.ts) · [Before and after logs](res/testing/backend-nfr-2026-12-02.txt)

**NFR-2 — Real-Time Responsiveness.** With 100 members and 200 items, the suite times 200 claims and 100 releases to peer sockets, then checks 100 concurrent recovery snapshots after 200 claims. The snapshot budget allows another 3 s for polling within the 5 s recovery target. The repair batches fresh session and account checks per broadcast, encodes the update once for authorized sockets and omits operation and event history from the snapshot read. Each post-repair run delivered all 29,700 updates and returned the current version in all 100 snapshots. [Tests](../backend/tests/nfr/realTimeResponsiveness.test.ts) · [Before and after logs](res/testing/backend-nfr-2026-12-02.txt)

| December 2 backend run | Update P95 (limit 1,000 ms) | Snapshot P95 (limit 2,000 ms) | NFR-2 result |
| --- | ---: | ---: | --- |
| Before repair · `6769d5d` | 1,051.3 ms | 2,604.5 ms | Both failed |
| After repair · run 1 | 220.5 ms | 1,306.8 ms | Both passed |
| After repair · run 2 | 226.7 ms | 1,464.0 ms | Both passed |
| After repair · run 3 (locked dependencies) | 194.7 ms | 1,447.7 ms | Both passed |

All three runs used the same working-tree source and unchanged NFR tests, each with a fresh MongoDB process. Runs 1 and 2 used locally installed Mongoose 9.11.2. Run 3 used dependencies installed from the repository lockfile (Mongoose 9.11.4). These timings measure local server-to-socket delivery and HTTP snapshot recovery. [Earlier November 27 run](res/testing/backend-nfr-2026-11-27.txt)

| Requirement and test | How it was checked | Recorded result |
| --- | --- | --- |
| NFR-3 — Offline Availability · Manual acceptance | Cache a USD-to-CAD rate, enable airplane mode and turn Wi-Fi off. Add, view, edit and delete CAD and cached-rate USD records. After each change, force-stop and reopen offline to verify the saved amount, conversion or deletion. | **Passed**, as reported by the team on Dec 2, 2026. |
| NFR-3 · [Android integration tests](../frontend/app/src/androidTest/java/com/example/cpen321application/integration/LedgerPersistenceTest.kt) | Check that records survive reopening SQLite and that offline edits reuse the stored exchange rate. | No per-test run result recorded at `ec3fd37`. |
| NFR-3 · [Android UI test](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/LedgerUiTest.kt) | Add, find, edit and delete a personal record. | [Passed on Pixel 9 / API 36, Nov 20](res/testing/android-e2e-2026-11-20.txt). Offline mode and restart persistence were outside this run. |

## Jest Coverage

On December 2, after the NFR-2 repair and the separate `unsubscribe` test groups, the combined interface suite passed all 731 tests across 38 suites, including both `unsubscribe` cases. Statements, branches, functions and lines each reached 100% coverage. [Combined Jest results](res/testing/backend-interface-unsubscribe-2026-12-02.txt)

### Interface coverage and screenshots at `6769d5d` — December 2, 2026

All three runs used commit `6769d5d` and included all 54 TypeScript files in `backend/src`. Each screenshot set shows the overall report and every file listed under `src`, `src/config` and `src/ledger`. [Jest commands and results](res/testing/coverage-2026-12-02/results.txt)

The combined command selects `tests/mock/` and `tests/no-mock/`. These also exercise server startup, shutdown, the seed command and the [monetary calculation interfaces](../backend/tests/no-mock/ledgerCalculationContracts.test.ts). Unit and NFR suites run separately in the full backend job.

| Interface suite | Passed suites / tests | Statements | Branches | Functions | Lines |
| --- | ---: | ---: | ---: | ---: | ---: |
| Without mocks | 18 / 366 | 82.42% | 76.93% | 88.06% | 86.56% |
| With mocks | 20 / 361 | 86.38% | 75.14% | 87.26% | 90.39% |
| Combined | 38 / 727 | 100% | 100% | 100% | 100% |

<details>
<summary>Without mocks · totals and individual files</summary>

![Without mocks — Backend totals](res/testing/coverage-2026-12-02/no-mock-overview.png)

![Without mocks — Files directly under src](res/testing/coverage-2026-12-02/no-mock-src.png)

![Without mocks — Configuration files](res/testing/coverage-2026-12-02/no-mock-config.png)

![Without mocks — Ledger files](res/testing/coverage-2026-12-02/no-mock-ledger.png)

</details>

<details>
<summary>With mocks · totals and individual files</summary>

![With mocks — Backend totals](res/testing/coverage-2026-12-02/mock-overview.png)

![With mocks — Files directly under src](res/testing/coverage-2026-12-02/mock-src.png)

![With mocks — Configuration files](res/testing/coverage-2026-12-02/mock-config.png)

![With mocks — Ledger files](res/testing/coverage-2026-12-02/mock-ledger.png)

</details>

<details>
<summary>Combined · totals and individual files</summary>

![Combined — Backend totals](res/testing/coverage-2026-12-02/interface-overview.png)

![Combined — Files directly under src](res/testing/coverage-2026-12-02/interface-src.png)

![Combined — Configuration files](res/testing/coverage-2026-12-02/interface-config.png)

![Combined — Ledger files](res/testing/coverage-2026-12-02/interface-ledger.png)

</details>

An earlier December 2 run on base `001ff76` with local account and ledger test changes also passed 38 suites / 727 tests. [Earlier combined log](res/testing/backend-interface-2026-12-02.txt)

### Earlier results by test suite — November 28, 2026

| Interface suite | Passed suites / tests | Statements | Branches | Functions | Lines |
| --- | ---: | ---: | ---: | ---: | ---: |
| Without mocks | 18 / 365 | 82.43% | 76.95% | 88.06% | 86.56% |
| With mocks | 20 / 358 | 86.18% | 75.22% | 86.73% | 90.18% |
| Combined | 38 / 723 | 100% | 100% | 100% | 100% |

The combined run covered 54 TypeScript source files. [Results at commit `5e4882d`](https://github.com/WYJ529/Ledger/blob/5e4882d22febc797c9e5f709280baccf4c38e638/documentation/Testing.md#jest-coverage)

### Archived screenshots — November 20, 2026

These historical reports cover the 33 source files in the November 20 working tree (base `7f6ce59` plus changes recorded in `329e406`). [November 20 commands and results](res/testing/coverage-2026-11-20/results.txt)

<details>
<summary>Without mocks · totals and individual files</summary>

![Without mocks — Backend totals](res/testing/coverage-2026-11-20/no-mock-overview.png)

![Without mocks — All 27 files directly under src](res/testing/coverage-2026-11-20/no-mock-src.png)

![Without mocks — Configuration file](res/testing/coverage-2026-11-20/no-mock-config.png)

![Without mocks — All five ledger files](res/testing/coverage-2026-11-20/no-mock-ledger.png)

</details>

<details>
<summary>With mocks · totals and individual files</summary>

![With mocks — Backend totals](res/testing/coverage-2026-11-20/mock-overview.png)

![With mocks — All 27 files directly under src](res/testing/coverage-2026-11-20/mock-src.png)

![With mocks — Configuration file](res/testing/coverage-2026-11-20/mock-config.png)

![With mocks — All five ledger files](res/testing/coverage-2026-11-20/mock-ledger.png)

</details>

<details>
<summary>Combined interfaces · totals and individual files</summary>

![Combined interfaces — Backend totals](res/testing/coverage-2026-11-20/interface-overview.png)

![Combined interfaces — All 27 files directly under src](res/testing/coverage-2026-11-20/interface-src.png)

![Combined interfaces — Configuration file](res/testing/coverage-2026-11-20/interface-config.png)

![Combined interfaces — All five ledger files](res/testing/coverage-2026-11-20/interface-ledger.png)

</details>

A separate November 20 CI archive uses source commit `43b5d0a`. [CI run](https://github.com/WYJ529/Ledger/actions/runs/44837686701) · [Artifact provenance](res/testing/coverage-43b5d0a/provenance.txt)

## How to run Tests

**Reviewer checkout.** To reproduce the December 2 interface screenshots and the pre-repair NFR result, use main commit [`6769d5d618f91ee2527bedeeb2a300f523c3b2b8`](https://github.com/WYJ529/Ledger/commit/6769d5d618f91ee2527bedeeb2a300f523c3b2b8). The specification update [`338a23b`](https://github.com/WYJ529/Ledger/commit/338a23bb2439b35dd18bbf313c51dd30e5880568) has the same application and tests as that base. To reproduce the post-repair result, run the NFR script below from the revision containing the broadcast and snapshot changes. The [execution log](res/testing/backend-nfr-2026-12-02.txt) identifies the tested source files.

**Test running prerequisites:**

- Backend: Node.js 22.13+ within 22.x and npm 10+. Install locked dependencies with `npm ci`. Interface tests use isolated MongoDB processes and do not need a development database or OpenAI key. Network access may be needed for dependency installation, MongoDB binary download and the real Google verifier's certificate retrieval.
- Android: use JDK 17, Android SDK Platform 35 to compile, and an English-language Pixel 9 / API 36 emulator for the recorded E2E setup. Keep the SDK path in `frontend/local.properties`.

**Existing local personal-ledger UI tests (PowerShell, repository root):**

```powershell
cd frontend
.\gradlew.bat :app:connectedDebugAndroidTest `
  '-Pandroid.testInstrumentationRunnerArguments.class=com.example.cpen321application.e2e.LedgerUiTest' --console=plain
cd ..
```

This selects LedgerUiTest. Five methods can run without a backend. Both UC-02 methods require the disposable backend and the `ledgerFullStack` argument. To list all E2E classes from the repository root, run `./scripts/run-frontend-e2e-tests.ps1 -ListOnly`. After a device run, open `frontend/app/build/reports/androidTests/connected/debug/index.html` for per-test results.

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

Each command writes a report to its directory under `backend/coverage/`. To reproduce the complete GitHub Actions run, use `npm test -- --ci --runInBand --coverageDirectory=coverage/all` from `backend/`.

**Backend NFR tests (from the repository root):**

```powershell
.\scripts\run-backend-nfr-tests.ps1
```

On macOS or Linux, run `bash scripts/run-backend-nfr-tests.sh`.

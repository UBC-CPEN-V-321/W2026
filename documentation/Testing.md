# Testing

## Change History

| Date | Sections | Change |
| --- | --- | --- |
| 12/02/2026 | Frontend, NFRs, Jest | Updated the split and group-creation assertions to match main. Recorded the Pixel 9 membership retest and manual offline acceptance. Identified the revisions behind the Jest counts and screenshots. |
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
| `Socket.IO /dutch connection` | [splitSessionLive.test.ts:44](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/splitSessionLive.test.ts#L44) | [splitSessionLive.test.ts:40](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/splitSessionLive.test.ts#L40) | Session verification and socket room operations, including failed joins and leaves. |
| `Socket.IO /dutch unsubscribe` | [splitSessionLive.test.ts:116](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/splitSessionLive.test.ts#L116) | [splitSessionLive.test.ts:53](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/splitSessionLive.test.ts#L53) (inside the connection group) | Socket room leave rejects during unsubscribe; the client is disconnected. |
| `Socket.IO /dutch subscribe` | [splitSessionLive.test.ts:136](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/splitSessionLive.test.ts#L136) | [splitSessionLive.test.ts:103](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/splitSessionLive.test.ts#L103) | Session rechecks and group membership lookups during subscription. |
| `Socket.IO /dutch onGroupUpdated` | [splitSessionLive.test.ts:190](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/splitSessionLive.test.ts#L190) | [splitSessionLive.test.ts:151](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/splitSessionLive.test.ts#L151) | Publisher roster lookup (`GroupModel.findOne`) fails before claim-event delivery. |
| `Socket.IO /dutch onGroupChanged` | [splitSessionLive.test.ts:300](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/splitSessionLive.test.ts#L300) | [splitSessionLive.test.ts:172](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/splitSessionLive.test.ts#L172) | Session rechecks and socket emission during group-change delivery. |
| `Socket.IO /dutch onGroupMembershipChanged` | [splitSessionLive.test.ts:336](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/splitSessionLive.test.ts#L336) | [splitSessionLive.test.ts:220](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/splitSessionLive.test.ts#L220) | Publisher roster lookup (`GroupModel.findOne`) fails before membership-event delivery. |
| `POST /api/groups/:groupId/split-sessions` | [splitSessions.test.ts:94](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/splitSessions.test.ts#L94) | [splitSessions.test.ts:69](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/splitSessions.test.ts#L69) | Split session creation errors and duplicate-key races; spies on authentication, membership reads and publication. |
| `GET /api/groups/:groupId/snapshot` | [splitSessions.test.ts:225](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/splitSessions.test.ts#L225) | [splitSessions.test.ts:112](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/splitSessions.test.ts#L112) | Split session queries and expense writes during recovery; spies on authentication and membership reads. |
| `POST /api/split-sessions/:sessionId/claims` | [splitSessions.test.ts:287](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/splitSessions.test.ts#L287) | [splitSessions.test.ts:157](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/splitSessions.test.ts#L157) | Split session reads and conditional claim writes; spy on event publication. |
| `POST /api/split-sessions/:sessionId/finalize` | [splitSessions.test.ts:443](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/splitSessions.test.ts#L443) | [splitSessions.test.ts:231](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/splitSessions.test.ts#L231) | Conditional split session updates, stale reads and expense creation failures during finalization. |
| `GET /api/operations/:operationKey` | [splitSessions.test.ts:675](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/splitSessions.test.ts#L675) | [splitSessions.test.ts:394](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/splitSessions.test.ts#L394) | Split session and group lookups for operation recovery. |

Unknown routes return HTTP 404. [health.test.ts:20](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/no-mock/health.test.ts#L20) · [publicEndpoints.test.ts:80](https://github.com/WYJ529/Ledger/blob/001ff769f4de59cdf3c5a53e0f7705cdfeb312dc/backend/tests/mock/publicEndpoints.test.ts#L80).

## Backend Tests in GitHub Actions

The [backend test workflow](../.github/workflows/backend-tests.yml) runs on pushes to `main`, pull requests targeting `main`, and manual runs. The `all` job runs the complete backend suite, including unit, interface, and NFR tests. The other three jobs report coverage for unmocked, mocked, and combined interface tests.

## Front-end test suite location

The tables map the [use cases and formal scenario steps (§2.4–2.5)](Requirements_and_Design.md) to the [Android E2E suite](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/). Each row describes the Android E2E assertions unless another test layer is named. Dated results refer to the linked execution logs. Step numbers refer to the five formal use cases.

The three feature tables map all 25 use cases in §2.4. The five formal use cases in §2.5 have five main success flows and ten numbered failure flows. [Coverage audit #160](https://github.com/WYJ529/Ledger/issues/160)

| Feature | Formal use case | Failure paths exercised | Selected tests |
| --- | --- | --- | ---: |
| Personal Account Management | UC-01, import a receipt | 5a oversized PDF, 7a recognition failure and retry | 5 |
| Personal Account Management | UC-02, resolve duplicates | 3a unresolved selection, 6a exchange-rate outage and retry | 2 |
| Expense Group Management | UC-03, reuse a personal bill | 3a partial share and retry, 8a changed share and reconfirmation | 3 |
| Expense Group Management | UC-05, create a group | 3a blank name, 4a lost connection and retained form | 3 |
| Let’s Go Dutch | UC-04, claim receipt items | 3a competing claim, 3b disconnect and reconnect | 5 |

**Frontend verification by run**

| Date and source | Test scope and environment | Recorded result |
| --- | --- | --- |
| November 28, 2026 · [PR #187 device log](res/testing/android-uc01-to-uc05-2026-11-28.txt) | UC-01–UC-05 E2E on Pixel 9 / API 36, using one app installation and disposable backend with controlled recognition and recovery exchange-rate responses | **18/18 passed** in 437.576 s, zero skipped. |
| December 2, 2026 · [PR #190](https://github.com/WYJ529/Ledger/pull/190), head `a34603e` | Android unit tests | **117 passed**, as reported in the PR. The PR also reports emulator checks for notices, group creation, deletion permissions and transaction filtering, without a device model or pass count. The final header alignment received build and unit checks only. |
| December 2, 2026 · [PR #191](https://github.com/WYJ529/Ledger/pull/191), head `2358e12` | Pixel 3a · `GroupMembershipUiTest` and `GroupSettingsUiTest` | **18 passed, 1 failed.** All confirmation-dialog tests passed. The PR reports that `keepsZeroDecimalMealInputsWhenMembershipChanges` also failed on main at `3f982be`. |
| December 2, 2026 · [Android runner log](res/testing/android-jpy-membership-pixel9-2026-12-02.txt), main `ec3fd37` | Pixel 9 / API 36 · `keepsZeroDecimalMealInputsWhenMembershipChanges` only | **1 run, 1 failed.** The test timed out after 10 seconds waiting for Taylor to appear in the bill editor. |
| Reported December 2, 2026 · team follow-up | Pixel 9 · full rerun of `GroupMembershipUiTest` and `GroupSettingsUiTest` | **19/19 passed**, as reported by the team. |

**Additional Pixel 9 / API 36 results**

| Date (2026) | Scope | Recorded result |
| --- | --- | --- |
| Nov 28 | Save and restore cloud backups, including a competing write from a second session | 3/3 passed in 164.839 s. [Runner output](res/testing/android-cloud-backup-2026-11-28.txt) |
| Nov 28 | UC-04 claim entry after a transient snapshot failure or a subscription refresh | Two targeted UI regressions passed. After the entry fix, the five E2E tests passed in three consecutive runs (5/5 each). [Initial release run and retry](res/testing/android-uc04-release-2026-11-28.txt) · [Post-fix runs](res/testing/android-uc04-entry-2026-11-28.txt) |
| Nov 29 | UC-02 signed-in CSV import after merging main, including duplicate decisions and exchange-rate recovery | 2/2 passed in 101.637 s. [Device output and APK hashes](res/testing/android-uc02-pr187-2026-11-29.txt) |
| Nov 29 | Edit group expenses | 5/5 passed in 112.582 s. [Runner output](res/testing/android-group-expense-edit-2026-11-29.txt) |
| Nov 29 | Leave or delete a group | 3/3 passed in 62.008 s. [Runner output](res/testing/android-leave-group-2026-11-29.txt) |
| Nov 29 | Remove a group member | 2/2 passed in 41.048 s. [Runner output](res/testing/android-remove-member-2026-11-29.txt) |

The UC-04 and UC-05 rows below describe assertions at `ec3fd37`. Their November 28 results refer to the earlier revision. The individual November 28 logs cover [UC-01 and the initial CSV timeout](res/testing/android-uc01-2026-11-28.txt), [UC-02 after the checkbox fix](res/testing/android-uc02-2026-11-28.txt), [UC-03](res/testing/android-uc03-2026-11-28.txt), [UC-04](res/testing/android-uc04-2026-11-28.txt) and [UC-05](res/testing/android-uc05-2026-11-28.txt). Earlier Android runs are archived for [November 19](res/testing/android-e2e-2026-11-19.txt) and [November 20 (9/9 passed)](res/testing/android-e2e-2026-11-20.txt).

### Feature 1 — Personal Account Management

The UC-01 methods are in [ReceiptImportE2eTest.kt](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/ReceiptImportE2eTest.kt). The cloud backup methods are in [CloudBackupE2eTest.kt](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/CloudBackupE2eTest.kt). The other methods below are in [LedgerUiTest.kt](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/LedgerUiTest.kt). The UC-02 tests sign in, select a CSV in the Android file picker and submit it with **Extract with OpenAI**. The isolated backend replaces the upstream Responses call. Duplicate review and saving use the device ledger.

| Use case and scenario | Existing test and observed behavior |
| --- | --- |
| Import a Receipt (UC-01), personal success 1–10 | `reviewsAndSavesPersonalReceipt` picks a PDF in Downloads, submits it with **Extract with OpenAI**, and reviews the merchant, date, category and CAD 24 amount. Editing it to CAD 25 leaves the ledger empty until **Confirm import (1)**. It checks the success notice, dashboard entry and stored values. |
| UC-01, remove before submission (step 6) | `removingSelectedDocumentSkipsRecognition` removes the selected PDF and verifies the file picker is available again, with zero recognition calls and zero saved entries. |
| UC-01, group receipt (§2.4) | `groupReceiptPrefillsBillAndItemizedSplit` checks the merchant and opens **Let’s Go Dutch**. It checks Pasta (2 × CAD 10), CAD 1 tax, CAD 3 tip and CAD 24 total, with no personal entry saved. |
| UC-01, oversized PDF (5a) | `oversizedPdfReturnsToSourcesWithoutUploading` selects a PDF over 20 MiB, checks the size error, dismisses it and verifies both source buttons are enabled, with zero recognition calls and zero saved entries. |
| UC-01, recognition failure and retry (7a) | `recognitionOutageKeepsDocumentForRetry` receives the recognition error after an upstream 503, verifies the original file is still selected, and retries it to reach review. It checks two recognition calls in total and zero saved entries before confirmation. |
| Import a Bank Statement | `csvFilePickerRequiresDuplicateReviewBeforeAtomicImport` previews three CSV rows, skips one, confirms the other two and checks both saved amounts and the record count. |
| Manually Add an Entry | `createEditAndDeleteTransactionThroughTheUi` enters a merchant and amount, saves and finds the expense. `bulkDeleteCanCancelAndDeletesOnlyFilteredSelectedRecords` also creates income and later finds it under Income. |
| Edit Personal Record | `createEditAndDeleteTransactionThroughTheUi` reopens the record, changes the amount and finds the updated amount. |
| Delete Personal Record | `createEditAndDeleteTransactionThroughTheUi` confirms deletion and checks zero matching records. `bulkDeleteCanCancelAndDeletesOnlyFilteredSelectedRecords` cancels a bulk deletion, then deletes only filtered expenses and verifies the income remains. |
| Resolve Duplicate Candidates (UC-02), success 1–7 | `csvFilePickerRequiresDuplicateReviewBeforeAtomicImport` compares the incoming and existing ledger entry, identifies two matching rows in the same CSV, skips row 3 and acknowledges row 1. It confirms two imports, checks both amounts in My Expenses and reads back the notes to distinguish the kept and skipped rows. |
| UC-02, unresolved selected rows (3a) | The same CSV test checks **3 selected rows need attention** with Confirm disabled. Skipping row 3 resolves the within-file match and leaves **1 selected row needs attention**. Confirm stays disabled until the user acknowledges the ledger match. |
| UC-02, exchange unavailable at confirmation (6a) | `unavailableExchangeRatePreservesReviewAndRetriesAtomically` drops the connection for an uncached foreign-currency quote during confirmation. It checks the specified error, zero writes for the entire batch and the retained skip decision. After restoring the quote, it confirms the same review, checks the two chosen rows and verifies the converted amount and rate date. |
| Convert Currency | `csvFilePickerRequiresDuplicateReviewBeforeAtomicImport` opens and dismisses the currency menu. The UC-02 exchange-outage test checks the converted amount and historical rate date on import after retry. |
| Save a Cloud Backup — three slots, rename and delete | `savesWholeLedgerToThreeSlotsRenamesAndDeletesOne` saves a two-record ledger into each of the three slots with distinct names. It reads back each complete snapshot through the API, renames slot 2 and checks its revision and contents. It cancels deletion once, confirms it, and checks the empty slot, both neighboring saves and the local ledger. |
| Save a Cloud Backup — concurrent overwrite | `staleOverwritePreservesPeerSaveUntilUserConfirmsAgain` opens the overwrite prompt on Android. Before Android submits, a second session writes different content to the same revision. Android sees the conflict message. The test checks that the winning snapshot and revision survive, and that a fresh confirmation overwrites that revision with the device ledger. |
| Load a Cloud Backup — confirm and restore | `loadRequiresConfirmationAndRestoresWholeSnapshot` checks the replacement warning and cancels once, verifying both local records survive. Confirming on the second attempt replaces them with one different transaction and a different reporting currency. It checks the whole SQLite snapshot, the restored transaction on the dashboard, and the original cloud snapshot and metadata. |

Additional UI coverage: `myExpensesIsHomeAndTabsCanBeReopened` checks tab navigation and return to the dashboard. `expensesTabReturnsToDashboardAndReselectionResetsEditor` checks editor reset on navigation. `draftSurvivesActivityRecreationWithoutSaving` checks draft fields survive recreation and discarding leaves no saved record.

### Feature 2 — Expense Group Management

[GroupBillFullStackE2eTest.memberReadsTheOwnersEqualSplitInGroupExpenses](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/GroupBillFullStackE2eTest.kt) runs against Node and MongoDB with `ledgerFullStack=true`. The equal-split and Dutch tests call [createGroupWithMember](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/FullStackHarness.kt), which registers and switches between owner and member through the UI on one emulator.

| Use case and scenario | Existing test and observed behavior |
| --- | --- |
| Create an Expense Group (UC-05), success 1–6 | [CreateExpenseGroupE2eTest](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/CreateExpenseGroupE2eTest.kt): `createsCadGroupWithOwnerAndInvitation` opens the form, checks that the currency menu button displays CAD, enters the name and submits with no description (1–4). It checks the invitation token, Copy link and Share controls, taps Done, and sees the owner notice and the group name (5–6). The backend confirms exactly one CAD group, with the creator as owner and sole member. **Passed, Nov 28.** |
| UC-05, failure 3a | `emptyAndWhitespaceNamesDisableCreation` checks Create is disabled with an empty name and again after entering three spaces. The account has zero groups. Entering a valid name enables Create. **Passed, Nov 28.** |
| UC-05, failure 4a | `retriesWithOriginalFormAfterLostConnection` enters a name and description, opens the CAD menu and chooses USD, then submits while the test server drops that session’s creation connection before the write. It checks the connection error, both field values, the button still displaying USD, enabled retry and zero groups. After restoring the connection, it resubmits without re-entering any fields, closes the invitation and verifies exactly one group with the original values and owner. **Passed, Nov 28.** |
| Invite a Group Member | `createGroupWithMember` reads the initial invitation and another account uses it. |
| Join an Expense Group | `createGroupWithMember` pastes the link, checks the group name, accepts and verifies both accounts see two members. |
| Rename an Expense Group | [RenameExpenseGroupE2eTest](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/RenameExpenseGroupE2eTest.kt): `ordinaryMemberRenamesGroupAndSeesNewNameAfterReopening` verifies the member role, renames the group in Group settings, returns to the list, checks the old name is absent, and reopens the group under its new name. The owner independently reads the new name under the original group ID. **Pixel 9 / API 36: 1 passed, 0 failed, 0 skipped in 31.036 s.** [Runner output](res/testing/android-group-rename-2026-11-28.txt) |
| Record a Group Expense | `memberReadsTheOwnersEqualSplitInGroupExpenses` saves a manual CAD 30 bill. The member sees the owner as payer and both CAD 15 shares. |
| Edit a Group Expense — creator and unchanged save | [EditGroupExpenseE2eTest](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/EditGroupExpenseE2eTest.kt): `creatorCanSaveUnchangedThenChangeTheAmount` uses a non-owner creator. Saving without changes preserves the saved bill and revision. Changing CAD 30 to CAD 36 advances the revision once and updates both equal shares to CAD 18. |
| Edit a Group Expense — owner and stale edit | `ownerCanEditButCannotOverwriteCreatorsNewerRevision` edits a member-created bill as owner, then leaves a second edit open while the creator commits a different description through the API. Submitting the old draft displays the conflict message and preserves the creator’s revision and contents. |
| Edit a Group Expense — other member | `ordinaryMemberCannotEditAnotherMembersBill` opens a bill as a participant who is neither owner nor creator. It checks that the bill is visible, the Edit action is absent, and an update from the same member receives HTTP 403 and leaves the bill unchanged. |
| Edit a Group Expense — former participant | `formerParticipantsArePreservedUntilReallocationToCurrentMembers` changes only the description after a participant leaves and verifies the original allocation. On editing the total, the warning appears and Save is disabled until the former participant is removed. The test saves the new allocation and reads back the remaining member’s full share. |
| Edit or delete a finalized Dutch expense | **E2E:** `finalizedDutchBillCannotBeEditedEvenByOwner` verifies the posted bill ID, the absence of Edit for the owner, HTTP 409 on update and an unchanged bill. **Component:** `finalizedBillOffersDeletionWithoutEditing` checks that tapping Delete requests deletion when the bill allows deletion only. **Backend:** the creator or group owner may delete at the current revision. The finalized-expense API test verifies the owner's successful deletion, the other member's lack of delete permission and the updated ledger total. A separate finalization test removes the posted expense and retries with both the original and a new request key. Both return HTTP 503 without recreating the bill. [Expense API tests](../backend/tests/no-mock/groupExpenses.test.ts) · [Finalization API tests](../backend/tests/no-mock/splitSessions.test.ts) |
| Choose a Split Method | **E2E:** `memberReadsTheOwnersEqualSplitInGroupExpenses` checks that a CAD 30 Equal bill posts CAD 15 per member. `ownerFinalizesTheMembersItemClaim` opens Let’s Go Dutch from the bill form and verifies the posted item shares. New manual bills offer Equal, Percentage and Custom amounts. Equal + adjustments is retained for existing bills. Each manual method accepts tax and tip. **Component:** the editor tests check the Equal total, percentages totaling 100%, and Custom receipt shares that allocate entered tax and tip in proportion to pretax amounts. **Backend:** expense API tests check saved shares and tax/tip totals and independently calculate percentage shares. [Editor tests](../frontend/app/src/androidTest/java/com/example/cpen321application/ui/GroupExpensesUiTest.kt) · [Expense API tests](../backend/tests/no-mock/groupExpenses.test.ts) |
| Choose a Split Method — optional Custom meal calculator | The calculator applies 5% GST and each participant’s own tip rate to that participant’s pretax amount. There is no additional tax-rate input. **Android unit:** `mealUsesIndividualPretaxTips` verifies CAD 20 at 15% tip and CAD 30 at 10% tip produce shares of CAD 24 and CAD 34.50 (CAD 2.50 GST and CAD 6 in tips overall). **Component:** the editor tests exercise individual tips, switching modes and reopening a saved calculation. **Backend:** `Persists a meal calculation and rejects tampering` checks persistence and rejects inconsistent calculations. [Calculation tests](../frontend/app/src/test/java/com/example/cpen321application/MealCalculationTest.kt) · [Editor tests](../frontend/app/src/androidTest/java/com/example/cpen321application/ui/GroupExpensesUiTest.kt) · [Expense API tests](../backend/tests/no-mock/groupExpenses.test.ts) |
| Reuse a Personal Bill (UC-03), success 1–9 | `sharesPersonalBillAndReplacesOriginalWithOwnShare` finds a saved CAD 30 expense, shares it to a two-member CAD group and checks the copy count (1–5). It opens Import my share, checks the CAD 15 preview and replacement explanation, confirms, sees the success notice and verifies the original record ID now holds CAD 15 with no duplicate (6–9). The group bill retains CAD 30, the original payer, two CAD 15 shares and the personal input including date, category and notes. **Passed, Nov 28.** |
| UC-03, failure 3a | `retriesRemainingGroupAfterConnectionLoss` selects two groups. The disposable backend drops the second group's share connection before its write. The UI shows a connection error and one saved copy. The test checks the first group has the bill and the second is empty, restores the connection, retries from the open dialog and verifies exactly one copy in each group. **Passed, Nov 28.** |
| UC-03, failure 8a | `changedAllocationRequiresReviewAndSecondConfirmation` opens a CAD 15 preview. A separate API request updates the real group bill to CAD 40. The first confirmation shows the changed-expense warning and CAD 20 preview while the original personal record remains CAD 30. Only the second confirmation updates that same record to CAD 20. **Passed, Nov 28.** |
| Leave an Expense Group — ordinary member | [LeaveExpenseGroupE2eTest](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/LeaveExpenseGroupE2eTest.kt): `memberLeavesAndRemainingAccountsKeepTheOriginalShares` confirms Leave in the app. The member returns to the list without the group and gets HTTP 404 when reading the original group ID. The owner and remaining member can still read the original CAD 30 bill, its three shares and the former member’s CAD 10 allocation. |
| Leave an Expense Group — remaining member’s view | `remainingMemberSeesDepartedMembersShareOnSavedBill` opens the group as an ordinary remaining member after a peer leaves. The group has two members. The former-members section is present and the expanded saved bill displays **Former member: CAD 10.00**. The backend associates that amount with the departed user’s ID. |
| Leave an Expense Group — owner | `ownerLeavingDeletesGroupForEveryAccount` follows the owner’s **Delete group** confirmation and checks the outcome for the owner and both ordinary members. See the deletion assertions below. |
| Delete a Group Member — owner | [RemoveGroupMemberE2eTest](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/RemoveGroupMemberE2eTest.kt): `ownerRemovesMemberRevokingAccessAndInvitesButKeepingShares` confirms removal in the app. The removed account loses the group from its list and gets HTTP 404 for its summary. A visitor can no longer preview or accept the invitation created by the removed member (HTTP 404), and can still preview the invitation created by the owner. A remaining member reads the unchanged CAD 30 bill and all three shares. The owner sees the former member's CAD 10 share on the expanded bill. |
| Delete a Group Member — ordinary member | `ordinaryMemberCannotRemoveAnotherMember` checks that the app offers no removal control for another ordinary member. The removal request receives HTTP 403. The targeted member can still read the group, its three members and the saved bill. |
| Delete an Expense Group | The owner-leave test cancels deletion and checks the bill remains accessible, then confirms deletion. All three accounts lose the group from their lists and receive HTTP 404 for its expense summary. A previously working invitation returns HTTP 404 on preview and acceptance. The ordinary-member leave test also checks that the Delete action is absent and the delete endpoint rejects that member with HTTP 403. |

UC-03 uses [PersonalBillSharingE2eTest.kt](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/PersonalBillSharingE2eTest.kt) with a signed-in fixture and a saved personal expense. [UC-03 instrumentation log](res/testing/android-uc03-2026-11-28.txt).

### Feature 3 — Let’s Go Dutch

[LetsGoDutchFullStackE2eTest.ownerFinalizesTheMembersItemClaim](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/LetsGoDutchFullStackE2eTest.kt) runs against the real backend with `ledgerFullStack=true`. It switches accounts and reopens the group. [LiveClaimE2eTest](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/LiveClaimE2eTest.kt) keeps the Android receipt open while a second authenticated account acts through the real claim API. Its test controls affect only the disposable backend.

| Use case and scenario | Existing test and observed behavior |
| --- | --- |
| Start a Split Session | `ownerFinalizesTheMembersItemClaim` enters Burger (CAD 12) and Fries (CAD 6), starts the session and waits for Burger on the receipt. |
| Claim Receipt Items (UC-04), success 1–5 | The earlier Dutch test switches accounts to check a persisted claim. `openReceiptReflectsPeerOwnershipAndAmountsWithoutRefresh` checks that a peer claiming Burger updates the open receipt with the peer’s name and raises their share from CAD 0 to CAD 13.80. The observer claims Fries and checks Release, CAD 6.90 and both saved owners. **Passed in all three full-class runs after the entry fix, Nov 28.** |
| UC-04, failure 3a | `competingClaimShowsWinnerAndAllowsAnotherItem` holds the Android claim in flight, commits the peer claim for the same Burger and version, then checks the Android request returns 409. The losing user sees the winner and can claim Fries. **Passed, Nov 28.** |
| UC-04, failure 3b | `disconnectedReceiptPausesClaimsAndRecoversOnReconnect` drops the observer socket, checks the pause warning and disabled claims, and has the peer claim Burger during the outage. After reconnection it checks the updated owner and amounts and claims Fries. **Passed, Nov 28.** |
| Release Receipt Items (UC-04, step 5) | `releasedItemBecomesAvailableLiveAndCanBeClaimedByObserver` keeps the receipt open while the peer releases Burger. The peer’s ownership label disappears and their share drops to CAD 0. The observer’s share stays at CAD 6.90, and the receipt shows Unassigned and an enabled Claim button. The observer claims it, sees CAD 20.70 including tax and tip, and the peer reads back the new owner. **Passed, Nov 28.** |
| Release permission (UC-04) | `onlyTheClaimantCanReleaseAnItem` sees Taken and no Release control for the peer’s Burger. The API rejects a release by the observer with HTTP 403 and the split snapshot stays identical. The observer then claims and releases their own Fries through the UI. The peer confirms Fries is available and Burger still belongs to them. **Passed, Nov 28.** |
| View Live Allocations and Totals | `ownerFinalizesTheMembersItemClaim` checks the member’s ownership label after switching back to the owner account, then checks the owner’s label after claiming the remaining item. The UC-04 tests check the subtotal (CAD 18), tax (CAD 1.80), tip (CAD 0.90) and running member shares, including after reconnection. **Passed, Nov 28 (UC-04).** |
| Finalize a Split Session | **E2E:** `ownerFinalizesTheMembersItemClaim` claims the last unit, finalizes, checks the saved notice and opens the posted bill as the member to verify CAD 12 and CAD 6. The finalized-expense E2E above separately verifies rejection of a later edit. **Backend:** `Posts one expense once every item is claimed` checks finalization, retry and rejection of a later unclaim. [Finalization API tests](../backend/tests/no-mock/splitSessions.test.ts) |

## NFR location

The NFR-1 and NFR-2 suites are in [backend/tests/nfr/](../backend/tests/nfr/) and run with `scripts/run-backend-nfr-tests.ps1` (or `.sh`). They use the real HTTP app, Socket.IO server and an isolated in-memory MongoDB; nothing is mocked. The `all` GitHub Actions job also runs them. [Execution log](res/testing/backend-nfr-2026-11-27.txt) (commit `c032fd1`).

| NFR | Test file | Result |
| --- | --- | --- |
| NFR-1 — Access Control and Privacy | [accessControl.test.ts](../backend/tests/nfr/accessControl.test.ts) | 9 / 9 passed |
| NFR-2 — Real-Time Responsiveness | [realTimeResponsiveness.test.ts](../backend/tests/nfr/realTimeResponsiveness.test.ts) | 2 / 2 passed |
| NFR-3 — Offline Availability | [LedgerUiTest.kt](../frontend/app/src/androidTest/java/com/example/cpen321application/e2e/LedgerUiTest.kt) and [LedgerPersistenceTest.kt](../frontend/app/src/androidTest/java/com/example/cpen321application/integration/LedgerPersistenceTest.kt) | Personal-record UI operations passed on November 20. Full offline acceptance passed in team manual testing on December 2. |

**NFR-1 — Access Control and Privacy.** The test reads the route table of the real Express app and fails if any route is missing from both the list of 31 protected routes and the list of 11 public ones, so a new route cannot skip the checks. Every protected route is sent with no session, an unknown session, an expired session and a signed-out session; each must return 401 with a Bearer challenge, and a dump of every MongoDB collection must be the same before and after. The 17 routes that expose one group's data are sent with a valid session of a user outside the group and must return 404 without changing any data, and owner-only actions sent by an ordinary member must return 403. On the live channel, connections without a valid session are refused and a non-member cannot subscribe; after the owner removes one member and another member signs out, the owner's socket receives the next claim and neither of theirs does. HTTPS and WSS in release builds are enforced by the Android client, which refuses non-HTTPS backend addresses outside debug builds, so they are not part of this backend suite. Result: all 9 tests passed.

**NFR-2 — Real-Time Responsiveness.** The test builds the largest case the backend accepts: a group of 100 members, each with a session and a subscribed /dutch socket, and a split session with 200 units. Members claim all 200 units and then release 100 of them, one accepted change at a time. Each delivery is timed from when the claim request was sent until another member's socket receives it, so the time includes the HTTP request, the database write and the broadcast. All 300 × 99 = 29,700 deliveries must arrive, and the 95th percentile must be at most 1 second. For recovery, after 200 claims all 100 members request the group snapshot at once, as after a shared network drop. Every snapshot must show the latest version, and the 95th percentile must be at most 2 seconds, which with the app's 3-second poll keeps recovery within 5 seconds (Requirements and Design, Section 3.8). Result: delivery median 258 ms, 95th percentile 307 ms, maximum 349 ms; snapshot median 766 ms, 95th percentile 821 ms, maximum 823 ms. The test runs on one machine, so mobile network delay is not included.

**NFR-3 — Offline Availability**

**Recorded device result.** On November 20, `createEditAndDeleteTransactionThroughTheUi` passed on Pixel 9 / API 36. It added a personal record in the ledger currency, found it, edited its amount and confirmed deletion, then checked that the search returned zero matches. The run did not establish that the device was offline or that these changes survived an app restart. [Android runner output](res/testing/android-e2e-2026-11-20.txt)

**Android integration coverage.** `transactionsAndHistoricalRateSurviveClosingAndReopeningOffline` saves a USD record, reopens SQLite and makes the test exchange-rate service reject all requests. It checks that the record can be read, a CAD 3.20 expense can be added and the two expenses total CAD 20.70 with only the original quote request. `metadataAndAmountEditsReuseTheStoredExchangeRateWhenOffline` clears the shared rate cache, edits an existing USD record using its own saved rate and checks the corrected CAD 14.00 value after reopening SQLite. These are repository-level assertions. No per-method execution result was found in the testing evidence on main at `ec3fd37`. [Integration tests](../frontend/app/src/androidTest/java/com/example/cpen321application/integration/LedgerPersistenceTest.kt)

**Manual acceptance result (December 2, 2026).** The team reported completing the full offline availability test successfully for base-currency records and foreign-currency records with a cached rate.

**Manual test procedure.** Set the base currency to CAD. While online, obtain a USD-to-CAD rate and record the date and rate. Enable airplane mode, switch off Wi-Fi and confirm the emulator has no network connection. In My Expenses, add one CAD record and one new USD record using the cached rate for the same date. After each save, force-stop and reopen the app while offline, then verify the record and its amount. Edit each amount and repeat the restart and readback, checking the USD conversion against the recorded rate. Delete each record and verify after each restart that only the expected records remain. This exercises the personal-ledger operations in [§2.6 and §3.8](Requirements_and_Design.md).

## Jest Coverage

### December 2, 2026 — combined interface verification

The local Node 22.23.5 run on base commit `001ff76` with the account and ledger test changes passed **38 suites / 727 tests** in 250.557 s. Jest covered **2,321/2,321 statements, 1,561/1,561 branches, 377/377 functions and 1,853/1,853 lines**. The interface suite covers account deletion and legacy statement preview in both mocked and unmocked groups, including a failed account deletion and a legacy upload that never reaches the extractor. [Jest execution summary](res/testing/backend-interface-2026-12-02.txt)

### November 28, 2026 — local Jest results

Commit [`5e4882d`](https://github.com/WYJ529/Ledger/commit/5e4882d22febc797c9e5f709280baccf4c38e638) records the following local runs alongside the test changes. The combined interface run covered all 54 TypeScript files in `backend/src`: **2,323/2,323 statements, 1,558/1,558 branches, 377/377 functions and 1,854/1,854 lines**. The repository evidence reviewed for the December 2 main revision (`ec3fd37`) contains no Jest report for that revision.

| Local run | Passed suites / tests | Statements | Branches | Functions | Lines |
| --- | ---: | ---: | ---: | ---: | ---: |
| Without mocks | 18 / 365 | 82.43% | 76.95% | 88.06% | 86.56% |
| With mocks | 20 / 358 | 86.18% | 75.22% | 86.73% | 90.18% |
| **Combined** | **38 / 723** | **100%** | **100%** | **100%** | **100%** |

The combined command runs `tests/mock/` and `tests/no-mock/` together. Alongside HTTP and Socket.IO scenarios, it includes server startup and shutdown, the seed command, and three tests that call the exported monetary calculation interfaces directly. The combined run selects only these two directories. The full backend run, including unit and NFR tests, passed all 864 tests in 49 suites. [Server startup](../backend/tests/mock/serverCommand.test.ts) · [Server shutdown](../backend/tests/mock/serverShutdown.test.ts) · [Seed command](../backend/tests/mock/seedExpenseGroup.test.ts) · [Calculation tests](../backend/tests/no-mock/ledgerCalculationContracts.test.ts).

### November 20, 2026 — archived coverage screenshots

All twelve screenshots below come from local Istanbul reports for **33 source files**. The console log identifies the tested working tree as `7f6ce59` plus the accompanying source and test changes. Commit [`329e406`](https://github.com/WYJ529/Ledger/commit/329e4062fbfd7d99b3df6da84b3a729e666dd81d) records those changes, the screenshots and the log. The no-mock run passed **13 suites / 359 tests**, the mocked run **14 / 358**, and the combined interface run **27 / 717** with 100% on all four metrics. The separate full backend run passed **35 / 857**. [Console results and commands](res/testing/coverage-2026-11-20/results.txt)

A separate screenshot set captured on November 20 comes from GitHub Actions at source commit `43b5d0a`. Its provenance file identifies the three CI artifacts and their checksums. [Historical CI run](https://github.com/WYJ529/Ledger/actions/runs/44837686701) · [Artifact provenance](res/testing/coverage-43b5d0a/provenance.txt)

#### November 20 local screenshots — without mocks

**Whole backend:**

![No-mock Jest coverage: whole-backend totals and directories](res/testing/coverage-2026-11-20/no-mock-overview.png)

**All 27 files in `src`:**

![No-mock Jest coverage: every src file](res/testing/coverage-2026-11-20/no-mock-src.png)

**`src/config`:**

![No-mock Jest coverage: environment configuration](res/testing/coverage-2026-11-20/no-mock-config.png)

**All 5 files in `src/ledger`:**

![No-mock Jest coverage: every ledger file](res/testing/coverage-2026-11-20/no-mock-ledger.png)

#### November 20 local screenshots — with mocks

**Whole backend:**

![Mocked Jest coverage: whole-backend totals and directories](res/testing/coverage-2026-11-20/mock-overview.png)

**All 27 files in `src`:**

![Mocked Jest coverage: every src file](res/testing/coverage-2026-11-20/mock-src.png)

**`src/config`:**

![Mocked Jest coverage: environment configuration](res/testing/coverage-2026-11-20/mock-config.png)

**All 5 files in `src/ledger`:**

![Mocked Jest coverage: every ledger file](res/testing/coverage-2026-11-20/mock-ledger.png)

#### November 20 local screenshots — combined interfaces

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

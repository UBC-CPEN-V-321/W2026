# Code Review

## 1. Change History

| Date | Sections | Reason |
| --- | --- | --- |
| 2026-11-02 | Section 2 | Recorded the CP2 automated review results. |
| 2026-11-20 | Sections 2 and 3 | Updated the Codacy evidence for the proposed CP3 revision and recorded the peer reviews and Ledger's response. |
| 2026-12-02 | Sections 2 and 3 | Updated the Codacy evidence to the latest `main` and recorded the later responses to the peer review. |

## 2. Automated Code Review Results

### Commit Hash Where Codacy Ran

Codacy analyzed `4d4d5e360f3d8c9ef7317ae676fc0a55ba7f926c`, the latest commit on `main`. The analysis ended at 2026-11-29 09:32:40 UTC. The report recorded 0 new issues and 0 fixed issues, and Codacy's branch statistics showed 0 outstanding issues. [GitHub commit](https://github.com/WYJ529/Ledger/commit/4d4d5e360f3d8c9ef7317ae676fc0a55ba7f926c) · [Codacy commit result](https://api.codacy.com/api/v3/analysis/organizations/gh/WYJ529/repositories/Ledger/commits/4d4d5e360f3d8c9ef7317ae676fc0a55ba7f926c) · [Codacy branch statistics](https://api.codacy.com/api/v3/analysis/organizations/gh/WYJ529/repositories/Ledger/commit-statistics?branch=main&days=7)

### Unfixed Issues per Codacy Category

The counts below are from the public Codacy `main` category breakdown at `4d4d5e3`. [Codacy Overview](https://app.codacy.com/gh/WYJ529/Ledger/dashboard) · [Category breakdown data](https://api.codacy.com/api/v3/analysis/organizations/gh/WYJ529/repositories/Ledger/category-overviews?branch=main)

| Category | Unfixed issues |
| --- | ---: |
| Best Practice | 0 |
| Comprehensibility | 0 |
| Code Style | 0 |
| Security | 0 |
| Error Prone | 0 |
| Performance | 0 |
| Compatibility | 0 |
| Code Complexity | 0 |
| Documentation | 0 |
| Unused Code | 0 |
| **Total** | **0** |

### Unfixed Issues per Codacy Code Pattern

| Code pattern | Unfixed issues |
| --- | ---: |
| No patterns listed with open issues | 0 |
| **Total** | **0** |

The public `main` issues search returned an empty result, the issue overview returned no patterns, and the ignored-issues search returned 0 entries. [Codacy Issues](https://app.codacy.com/gh/WYJ529/Ledger/issues/current)

### Unfixed Issues and Justifications

There were no reported open issues requiring individual justifications. The analysis logs list detekt, ESLint and Trivy as the only code-checking tools, and all three completed successfully. [Codacy analysis logs](https://api.codacy.com/api/v3/analysis/organizations/gh/WYJ529/repositories/Ledger/commits/4d4d5e360f3d8c9ef7317ae676fc0a55ba7f926c/logs)

## 3. Manual Code Review

### Review Performed by Ledger

Ledger reviewed MeetFair at `5a1db43039f4dde53e37ae97aa2f3441e6749cc9`. The review covered frontend and backend maintainability, the group and voting end-to-end scenarios, Recommendation Engine interface tests, test automation and coverage, and Codacy evidence. The review records two faults: a closed restaurant can be selected as the final meetup venue, and leaving a group during an active trip can block settlement. The full assessment is in [CP3_MeetFair_Review.pdf](CP3_MeetFair_Review.pdf). [Reviewed repository snapshot](https://github.com/w-lin5/CPEN321_MeetFair/tree/5a1db43039f4dde53e37ae97aa2f3441e6749cc9)

### Review Received and Actions Taken

MeetFair's review highlighted Ledger's deterministic rounding, safe expense retries and atomic item claims. It also raised maintainability concerns in large route modules, gaps in test evidence, and two user-facing faults.

| Review feedback | Ledger's response and evidence |
| --- | --- |
| Editing a historical expense description after a member leaves could change the saved split. The report's CAD 60 example would change the remaining member's share from CAD 30 to CAD 60. | A description-only edit now preserves the original payer and allocations. Regression tests cover former participants and former payers. [PR #140](https://github.com/WYJ529/Ledger/pull/140) |
| Biometric app lock interfered with Google sign-in. | The biometric app-lock feature was removed from the current Android app, eliminating the reported interaction from this revision. [PR #133](https://github.com/WYJ529/Ledger/pull/133) |
| Test documentation referenced missing artifacts, and group expense and live split scenarios lacked clear end-to-end evidence. | Restructured backend interface tests, added real-backend Android scenarios, added the backend GitHub Actions workflow, and published Jest coverage screenshots. `Testing.md` records the executed tests and remaining coverage gaps. Android E2E tests now cover all three features and map their results to use cases. [PR #141](https://github.com/WYJ529/Ledger/pull/141) · [PR #187](https://github.com/WYJ529/Ledger/pull/187) · [Backend CI](https://github.com/WYJ529/Ledger/commit/f3dfa900e507eb333eacc7755b08786902dd8598) · [Testing and coverage](Testing.md) |
| The review flagged concentrated route responsibilities, duplicated logic and missing measurements for live responsiveness. | Split session claims and finalization, statement recognition and group bill calculation were restructured to reduce complexity. Other maintainability concerns remain open. The responsiveness requirement has a revised rationale, and the NFR-2 test now measures live delivery and recovery at full load. [PR #146](https://github.com/WYJ529/Ledger/pull/146) · [PR #182](https://github.com/WYJ529/Ledger/pull/182) · [PR #184](https://github.com/WYJ529/Ledger/pull/184) · [PR #185](https://github.com/WYJ529/Ledger/pull/185) · [PR #172](https://github.com/WYJ529/Ledger/pull/172) · [Testing status](Testing.md#nfr-location) |

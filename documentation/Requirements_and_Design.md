# Ledger Requirements and Design

**CP2 — 2 November 2026**

**Team members:** Yichang Chen, Yiran Tao, Haonan Bai, Yijia Wang

## Change History

| Change Date | Modified Sections | Rationale |
| --- | --- | --- |
| 2026-11-28 | 2.4, 2.5, 3.7 | UC-01: selecting a document stages it locally. Extract with OpenAI submits it for recognition, and Confirm import saves the reviewed entry. |
| 2026-11-28 | 2.1, 2.3, 2.4, 2.6, 3.1, 3.3–3.6, 3.8 | Bank statements, including CSV files, are now read by OpenAI instead of the on-device CSV parser and the backend PDF parser, so the PDF.js dependency and statement-preview route are gone. NFR-3 no longer lists CSV import as an offline action. |
| 2026-11-28 | 3.7 | Added User lifelines and user-facing interactions to the UC-03 and UC-04 sequence diagrams. |
| 2026-11-27 | 2.4, 3.4, 3.6 | Internal Component Interfaces now lists only the calls one backend component makes to another, instead of code entry points. Figure 2 adds the three calls it was missing: removeAccountGroups, and validateInput from User Management and Group Bill Splitting. Delete Account now matches the app: it asks for confirmation rather than a password, clears the device ledger, and passes owned groups to the next member. |
| 2026-11-27 | 2.6, 3.8 | Removed Financial Integrity, because exact shares and safe retries are functional correctness rather than a quality attribute. Access Control and Privacy and Real-Time Responsiveness are now NFR-1 and NFR-2. Added a justification to NFR-1 and removed the Current boundary column. Added NFR-3 Offline Availability. |
| 2026-11-27 | 2.5 | UC-01: listed only Authenticated User as the primary actor and replaced failure 5a with an oversized file. UC-02 and UC-03: replaced failures that the main scenario already prevents with network errors. |
| 2026-11-27 | 2.2, 2.4 | Split Edit Personal Records into Edit Personal Record and Delete Personal Record, and Claim Receipt Items into Claim Receipt Items and Release Receipt Items, so that each use case covers one action. |
| 2026-11-27 | 2.2, 2.4 | Added Delete Account, Delete an Expense Group and Finalize a Split Session, so that every creation or start use case has a matching deletion or finishing use case. Removed the association between Resolve Duplicate Candidates and the Exchange-rate Service, because resolving duplicates does not use exchange rates. |
| 2026-11-20 | 2.2, 2.4, 3.9 | Figure 1 was redrawn from an HTML source. View, review and delete use cases, Split a Personal Bill and Finalize a Split Session were removed; their essential steps are described in the remaining use cases. Choose a Split Method, Delete a Group Member and Claim Receipt Items (UC-04) were renamed, and Resolve Duplicate Candidates now extends Import a Receipt. |
| 2026-11-19 | 3.5 | Each framework and library now states why it was chosen over the alternatives, not only what it does. The Mongoose row explains how query operators are kept out of client input (replacing mongo-sanitize), and escape-html, used by the public invitation page, is now listed. |
| 2026-11-19 | 2.2, 2.4 | Figure 1 replaced with the revised use case diagram. Use case names in 2.4 now match the figure, UC-03 is described as two use cases (reusing a personal bill and splitting it), and Feature 2 follows the figure's order. |
| 2026-11-19 | 2.6 (NFR-3), 3.8 (NFR-3) | Every number in the responsiveness requirement now has a stated reason. The load is the backend's enforced limits (100 members, 200 units) instead of an unexplained 20 members; the delivery target is 1 second, the limit for an uninterrupted flow of thought; and the 5-second recovery target is half the 10-second attention limit, met by a 3-second snapshot poll. The polling, back-off and summary limits in 3.8 are explained the same way. |
| 2026-11-19 | 2.4 | Each use case now names a single action. Combined use cases were split, the planned repayment and archival use cases were removed, reconnect recovery was removed because it is a failure scenario rather than a use case, and **View Live Allocations and Totals** was added. Shared expenses are now called group expenses, and every description was rewritten to match the current app. |
| 2026-11-06 | 2.5 (UC-03), 3.4 | Imported shares are recorded per member on the backend and shown as a disabled **Imported** button. A receipt on one device could not stop a duplicate after a reinstall, a cloud-save load or a sign-in on another device. |
| 2026-11-06 | 2.4, 2.5 (UC-01, UC-04) | Let's Go Dutch is now started only from the group expense form, through a dedicated button. The group page shows **Claim items** while a split is open, because a separate permanent entry duplicated **Add a bill**. |
| 2026-11-06 | 2.1, 2.4, 2.5 (UC-01), 3.4 | My Expenses, group expenses and Let's Go Dutch now share one **Add a bill** entry, so photos and files work for all three. Receipt recognition returns items, tax and tip, every group split accepts tax and tip, and Let's Go Dutch shares them in proportion to claimed items. Users had to enter the same bill differently in each place, and group bills could not use a receipt. |
| 2026-11-02 | 2.4 (Feature 1) | Clarified how the app imports CSV files and PDFs, requests AI recognition and saves a cloud backup. |
| 2026-10-27 | 1, 2.1, 2.2, 2.3, 2.4 | Let's Go Dutch, personal-expense sharing (UC-03), Percentage and Equal + adjustments splits, the meal calculator, expense deletion, leaving and removing members, and live group updates were implemented after CP1. The scope, actor permissions and use case descriptions now describe them as implemented instead of planned. |
| 2026-10-27 | 2.4 (Authentication), 3.2, 3.4 | Registration was changed from email to username and password, and Google users can explicitly link an existing account. This removes the dependency on email delivery and never links accounts by matching email addresses. |
| 2026-10-30 | 2.4 (Feature 1), 3.1, 3.2, 3.4 | Added manual cloud saves (three named slots per account) and profile editing, so users can move a ledger between devices and manage their account. |
| 2026-11-01 | 2.5 (UC-01, UC-03, UC-04, UC-05) | UC-03, UC-04 and UC-05 were rewritten to match the implemented flows. UC-01 now requires a signed-in session because recognition uses a paid external service, and its size limits changed to 5 MiB for images (compressed on the device first) and 20 MiB for PDFs. |
| 2026-11-01 | 2.6, 3.8 | The current boundaries of NFR-1 to NFR-3 were updated: item ownership, live delivery and session-protected recognition are implemented. The real-time targets are still unmeasured. |
| 2026-11-01 | 3.1, 3.3, 3.4, 3.5, 3.6 | Added the split-session, entry-sharing, membership, cloud-save and account-settings interfaces and the Socket.IO live events. Removed the "planned interfaces" that are now implemented. |
| 2026-11-02 | 2.2, 3.1, 3.6, 3.7, 3.9 | Redrew all seven figures from the implementation. The CP1 figures were proposals that no longer matched the code: the use case diagram lacked several use cases, the dependency diagram placed Expense Management in the backend and omitted Group and Invitation Management, and the sequence diagrams used interfaces that do not exist. The sequence diagrams now use only the components and interfaces in the dependency diagram, as the course requires. |

## 1. Project Description
Ledger is a native Android application for students, roommates, and friends who need personal expense records and shared-expense coordination. Personal Account Management supports manual entry, statement import, receipt recognition, duplicate review, historical currency conversion, and manual cloud saves. Expense Group Management supports invitations, membership management, shared expenses with several split methods, and live updates. With Let's Go Dutch, signed-in users can copy a personal expense into a group to split it with other members. They can also save their own share of a group expense as a new entry in their personal spending ledger.

Personal records are kept on the device. Signed-in users can manually save their ledger to one of three cloud slots or restore a saved copy to replace their device ledger. They can also copy a personal expense into a group or record their share of a group expense in their personal ledger. These are one-time copies: changes made later do not carry over, and cloud saves do not automatically sync or merge records.

## 2. Requirements Specification

### 2.1. Features and Current Scope

| Feature | Implemented scope | Planned extension |
| --- | --- | --- |
| **Authentication and Account Management** — supporting functionality | Username/password and Google registration and sign-in; explicit linking of Google to an existing account; viewing and editing the profile (display name, cropped profile photo, password); revocable sessions; sign-out. | Per-account quotas for paid document recognition. |
| **Feature 1 — Personal Account Management** | Local income/expense entry, editing and deletion; optional OpenAI recognition of receipts and CSV/PDF statements for signed-in users; editable import review; duplicate suggestions; historical FX quotes and local conversion; three named manual whole-ledger cloud save slots per account. | Automatic cloud synchronization and merging edits from several devices. |
| **Feature 2 — Expense Group Management** | Create and list groups; generate, preview, and accept invitations; rename groups; leave a group; owner removal of members and group deletion; create, edit, and delete shared expenses, entered by hand or from a receipt photo or file through **Add a bill**; tax and tip on every split; Equal, Percentage, and Custom amounts (with an optional meal calculator for 5% GST and individual pretax tips); spending totals and allocated shares; live updates when members or expenses change; sharing a personal expense to groups and importing one's own share (UC-03). | Repayments and net balances, group currency conversion, and settlement-based archival. |
| **Feature 3 — Let's Go Dutch** | Start a split session from a reviewed itemized receipt, typed or recognized through **Add a bill**; claim and release item units; tax and tip shared in proportion to claimed items; live allocation updates; reconnect recovery; owner finalization into one group expense. | None. |

Personal Account Management and expense groups support CAD, USD, EUR, GBP, CNY, JPY, AUD, HKD, SGD, KRW, MXN, and INR. They also support multiple language, including English, Chinese, French.

### 2.2. Use Case Diagram

Figure 1 shows every use case in Section 2.4, its actors, and the external systems involved. It means personal bookkeeping, while authentication/account profiles are supporting functionality. Feature 2 is **Expense Group Management** and Feature 3 is **Let's Go Dutch**.

![Ledger use case diagram](images/requirements-and-design/use-case-diagram.png)

### 2.3. Actors

| Actor | Responsibility and access |
| --- | --- |
| **User** | A person using Ledger, with or without an account can use the installation-local Personal Account Management feature and choose to register or sign in. |
| **Authenticated User** | A user with a valid Ledger account, can view and edit account information, use cloud saves and document recognition, create/list their groups, and preview or accept an invitation. |
| **Group Member** | An Authenticated User included in an active group can view its expenses, create expenses, share a personal expense to the group, import their own share, generate invitations, rename the group, leave the group, and claim or release receipt items in a split session. They can edit or delete a shared expense they created. |
| **Group Owner** | Group owner can remove members, delete the group, edit or delete any expense in it, and start and finalize split sessions. Leaving as the owner deletes the group.|
| **Google Authentication** | Provides Google identity evidence verified by User Management. Ledger issues its own session after verification. |
| **OpenAI Document Recognition** | Extracts transaction suggestions from explicitly submitted images, PDFs and CSV files. For a single receipt, it returns the total and item details used to prefill the group split form. |
| **Exchange-rate Service (Frankfurter / ECB)** | Supplies historical exchange-rate quotes. Expense Management uses those quotes to calculate reporting-currency amounts on Android. |

### 2.4. Use Case Descriptions

#### Authentication and Account Management — Supporting Functionality

| Use case | Description |
| --- | --- |
| **Sign In** | Sign in with a Ledger username and password, or with Google. The app then returns to My Expenses, or continues an invitation that was waiting for sign-in. |
| **Register an Account** | Create an account with a username (3–30 letters, digits, dots, hyphens or underscores) and a password of 8–128 characters, entered twice. A first-time Google user either sets a username and password for a new account, or links an existing Ledger account by entering its username and password. Each username and Google identity can belong to only one account. |
| **Edit Account Information** | Change the profile photo (take or choose a picture, then crop it), the display name, the optional email and phone number, and the password. Changing the email or password needs the current password, or a Google confirmation for an account without one, and signs out the user's other devices. |
| **Sign Out** | Log out from Me. If the device holds personal records, the app first asks whether to save them to a cloud slot or delete them from the device. The local session is cleared and the server session is revoked; if the network is unavailable, the server session simply expires. |
| **Delete Account** | A signed-in user deletes their Ledger account from the Account page after confirming a warning. The account, its sessions, its cloud saves and the transactions on the device are removed. The user leaves every group, and shared bills stay with the remaining members. A group they own passes to the next member, or is deleted if no one is left. |

#### Feature 1 — Personal Account Management

| Use case | Description |
| --- | --- |
| **Import a Receipt (UC-01)** | While signed in, choose **Add a bill**, then take a receipt photo or choose an image or PDF. Images are compressed on the device to 5 MiB; PDFs can be up to 20 MB. After the user taps **Extract with OpenAI**, the backend sends the document to OpenAI Document Recognition, which returns the transaction and, for a single receipt, its items, tax and tip. The user checks and corrects the result before anything is saved: a personal bill is saved to the device after confirmation, and a group bill opens the group expense form with the receipt filled in. |
| **Import a Bank Statement** | While signed in, choose a CSV or PDF statement and click **Extract with OpenAI**. OpenAI Document Recognition reads the rows, whatever the bank or column layout. Up to 200 rows appear for review; only the selected, valid rows are saved. |
| **Manually Add an Entry** | Enter an income or expense with amount, currency, date, merchant, category and optional notes. The form points out invalid fields, and the entry is saved on the device. |
| **Edit Personal Record** | Open a record to change its amount, currency, date, merchant, category or notes, then save. A revision check stops an edit from overwriting a newer version. A record already shared to a group is a separate copy, so later edits do not reach the group. |
| **Delete Personal Record** | Delete a record from its screen, or select several and delete them together after confirmation. Deleted records are removed from the device. A copy already shared to a group stays in the group. |
| **Resolve Duplicate Candidates (UC-02)** | Extends **Import a Bank Statement** and **Import a Receipt**. A row that matches an existing record or another row in the same import is marked as a possible duplicate, with the matching amount, date and merchant shown. The user skips the row or chooses to keep it anyway; the import cannot be confirmed until every flagged row is decided. |
| **Convert Currency** | Choose a reporting currency. Each record is converted with the latest Frankfurter (ECB) rate on or before its date, and keeps its original amount, the rate, the rate date and the source. Saved rates keep working offline. |
| **Save a Cloud Backup** | A signed-in user saves the whole device ledger to one of three named cloud slots, and can rename, overwrite or delete a save. Each save has a revision, so two devices cannot silently overwrite the same slot. |
| **Load a Cloud Backup** | Choose a save and confirm to replace the ledger on this device with it. Records not saved to the cloud are lost; the save itself stays in the account. |

#### Feature 2 — Expense Group Management

| Use case | Description |
| --- | --- |
| **Create an Expense Group** | A signed-in user enters a group name, an optional description and the group currency. The creator becomes the owner and first member, and gets an invitation link right away. |
| **Invite a Group Member** | Any Group Member creates an invitation link, valid for 7 days, and shares or copies it. |
| **Join an Expense Group** | A signed-in user opens an invitation link, or pastes it into **Join group**, sees the group and who sent the invitation, and accepts or rejects it. Accepting again changes nothing. A group holds up to 100 members. |
| **Rename an Expense Group** | Any Group Member renames the group in Group settings. |
| **Record a Group Expense** | A Group Member adds a bill through **Add a bill**, either typed in or filled from a receipt. They enter the description, total in the group currency, optional tax and tip, payer, participants and split method. The backend calculates and stores each share in whole cents. |
| **Edit a Group Expense** | The bill's creator or the Group Owner edits it. The edit must start from the saved version; an unchanged edit writes nothing. If someone in the split has left the group, only the description can change unless the split is entered again for current members. Bills posted by Let's Go Dutch cannot be edited. |
| **Choose a Split Method** | Split a bill with Equal split, Custom amounts or Percentage; every method accepts tax and tip. With Custom amounts, members can enter pretax amounts and share the tax and tip in proportion. The **Let's Go Dutch** button hands the bill over for an itemized split. |
| **Reuse a Personal Bill (UC-03)** | Select personal expenses, choose **Share to groups** and pick groups in the same currency. Each group gets a one-time copy paid by the sharer and split equally among its current members, with the date, category and notes. Each member can then choose **Import my share** to save their allocated share as a personal expense; for the sharer, the original record is updated to that share so the expense is not counted twice. |
| **Leave an Expense Group** | A Group Member leaves a group and loses access to it immediately. Their shares in saved expenses are kept. If the owner leaves, the group is deleted for everyone. |
| **Delete a Group Member** | The Group Owner deletes a member from the group. The member loses access immediately, their shares in saved expenses are kept, and invitations they created stop working. |
| **Delete an Expense Group** | Only the Group Owner deletes a group, after confirmation. It disappears from every member's list, its invitations stop working, and its saved expenses are no longer shown. |

#### Feature 3 — Let's Go Dutch

| Use case | Description |
| --- | --- |
| **Start a Split Session** | From the bill form, the Group Owner chooses **Let's Go Dutch**, checks or enters each item's name, quantity (1–20) and unit price, the tax, the tip and the payer, and confirms that they add up to the total. Receipt recognition fills these in when a receipt was used. Each unit, up to 200, can be claimed separately. |
| **Claim Receipt Items (UC-04)** | A Group Member claims an available unit. Each unit has at most one owner, and the claim appears on the other members' screens right away. |
| **Release Receipt Items** | A Group Member releases a unit they claimed so that someone else can claim it. Members can release only their own units, and the change appears on the other members' screens right away. |
| **View Live Allocations and Totals** | Every member sees how much is assigned and unassigned, how many units are claimed, the subtotal, tax and tip, and each member's running total with their share of tax and tip. The figures update live and are reloaded after a reconnect. |
| **Finalize a Split Session** | The Group Owner finalizes once every unit is claimed. Tax and tip are added in proportion to each member's items, with leftover cents going to the largest remainders, so the shares equal the total. One group expense is posted; it cannot be edited, and the session closes to claims. |

### 2.5. Formal Use Case Specifications

#### UC-01 — Import a Receipt
**Primary actor:** Authenticated User.
**Preconditions:** The user is signed in and has a readable receipt (image or PDF).
**Postcondition:** The system displays an entry about the receipt in My Expense, including the name of the transaction (by default merchant name), time of transaction, category, and amount of money.

**Main success scenario**

1. The user taps "Add a bill" in My Expenses.
2. The system displays optional sources for user to import a receipt, including
    - "Choose a file" button, and
    - "Take a photo" button.
3. The user clicks one of the buttons.
4. The system redirects to the mobile file manager or the camera. 
5. The user selects a local file or takes a photo.
6. The app shows the selected document and the "Extract with OpenAI" action. The user can remove the document before submission.
7. The user taps "Extract with OpenAI". Only then does the app send the document through the backend to OpenAI for recognition.
8. The app shows the extracted transaction for review and correction.
9. The user taps "Confirm import (1)" to save the reviewed transaction.
10. The system updates local database with the transaction entry, and displays success notification to the user.

**Failure scenarios**

5a. The user selects a PDF larger than 20 MiB.
 - 5a1. The system returns to the status by the end of step 2, and displays an error "This file is too large. Choose a file of 20 MB or smaller."
7a. The OpenAI recognition API is down and could not complete information extraction.
 - 7a1. The app retains the selected document for retry and displays the error "Document recognition failed. Check the server API configuration or try another document."


#### UC-02 — Resolve Duplicate Candidates
**Primary actor:** User.
**Preconditions:** The user is importing a receipt or bank statement into My Expenses. At least one transaction matches an existing entry or another row in the same import.
**Postcondition:** My Expenses displays the transactions the user chose to keep. The system skips the rows the user unchecked.

**Main success scenario**

1. The system displays the import review and labels the matching row "Possible duplicate" or "Possible duplicates".
2. The user compares the merchant, date and amount shown for the two transactions.
3. The user unchecks the row to skip it, or checks "Keep this transaction anyway" if it is a separate transaction.
4. The user repeats step 3 for each remaining flagged row.
5. The system enables the "Confirm import" button when at least one row is selected and all selected rows are ready to save.
6. The user clicks "Confirm import".
7. The system saves the selected transactions in My Expenses and displays the number of transactions imported.

**Failure scenarios**

3a. The user leaves a flagged row selected without checking "Keep this transaction anyway".
 - 3a1. The system displays how many selected rows need attention and keeps "Confirm import" disabled until the user resolves them.

6a. A selected transaction is in another currency and the system cannot reach the server for its exchange rate.
 - 6a1. The system displays "Cannot reach or read the backend. Check the connection and retry; saved transactions remain on this device." and keeps the import review open. The user can click "Confirm import" again when the connection returns.


#### UC-03 — Reuse a Personal Bill
**Primary actor:** Group Member.
**Preconditions:** The user is signed in, belongs to an expense group and has a saved expense in My Expenses.
**Postcondition:** Each selected group has one copy of the bill, with the user as the payer and the amount split equally among the group's current members.

**Main success scenario**

1. The user clicks "Share to groups" on a bill in My Expenses.
2. The system displays the bill and the user's groups, including each group's currency and the number of members who will split the bill.
3. The user selects one or more groups with the same currency as the bill and clicks "Share selected".
4. The system copies the bill to each selected group, including its date, category and notes, and splits the amount equally among the members.
5. The system displays how many copies were saved or already shared.
6. The user clicks "Done". To record their own share, the user opens the bill in the group and clicks "Import my share".
7. The system displays the user's share and explains that importing it will update the original bill in My Expenses.
8. The user clicks "Confirm import".
9. The system updates the original bill to the user's share and displays "Your share was imported."

**Failure scenarios**

3a. The system cannot reach the server after the user clicks "Share selected".
 - 3a1. The system displays "Can't reach the server. Check your connection and try again." Copies already saved stay saved, and the user can click "Share selected" again to share the rest.

8a. The bill changed after the system displayed the user's share.
 - 8a1. The system displays "This expense changed. Review your updated share before importing." The user reviews the new amount before confirming again.


#### UC-04 — Claim Receipt Items
**Primary actor:** Group Member.
**Preconditions:** The user is signed in and belongs to a group with an open Let's Go Dutch split session. At least one receipt item has an available unit.
**Postcondition:** The user is shown as the owner of the claimed unit. Group members see the user's updated total, including their share of tax and tip.

**Main success scenario**

1. The user clicks "Claim items" from the group expense page.
2. The system displays the receipt items and shows which units are available and who claimed the other units.
3. The user clicks "Claim" next to an available unit.
4. The system displays the user's name beside the unit and changes its button to "Release".
5. The system updates the item ownership and totals on the group members' screens. The user can click "Release" to make the unit available again and update the totals.

**Failure scenarios**

3a. Another group member claims the same unit before the user's claim reaches the system.
 - 3a1. The system rejects the user's claim and displays the other member as the owner. The user can choose another available unit.

3b. The user loses the live connection before clicking "Claim".
 - 3b1. The system displays "Connection lost. Claims are paused until it reconnects." When the connection returns, the system refreshes the receipt items so the user can continue from step 2.


#### UC-05 — Create an Expense Group
**Primary actor:** Authenticated User.
**Preconditions:** The user is signed in.
**Postcondition:** The new group appears in the user's group list with the user as its owner and first member. The user has an invitation link to share.

**Main success scenario**

1. The user clicks "Create group" from the group list.
2. The system displays a form with a required group name, an optional description and a group currency set to CAD by default.
3. The user enters the group name, adds a description if needed and chooses the currency for the group's expenses.
4. The user clicks "Create group".
5. The system creates the group, opens its page and displays an invitation link with "Copy link" and "Share" buttons.
6. The user clicks "Done" to close the invitation and view the new group.

**Failure scenarios**

3a. The user leaves the group name blank or enters only spaces.
 - 3a1. The system keeps "Create group" disabled until the user enters a group name.

4a. The system cannot reach the server to create the group.
 - 4a1. The system displays an error and keeps the completed form open. The user can click "Create group" again when the connection returns.



### 2.6. Non-Functional Requirements

| Requirement | Target and rationale |
| --- | --- |
| **NFR-1 — Access Control and Privacy** | Every protected request/subscription must verify identity and ownership/membership. Release traffic must use HTTPS and live traffic WSS. Recognition requires explicit submission.<br><br>**Why:** Ledger holds users' spending and what group members owe each other, and receipts and bank statements can show card digits, names and addresses. Without these checks, a signed-in user could read or change the expenses of a group they do not belong to, and unencrypted traffic would expose session tokens and amounts on public Wi-Fi. Explicit submission means a document reaches OpenAI only when the user chooses to send it. |
| **NFR-2 — Real-Time Responsiveness** | In a split session at the backend's limits (100 group members, 200 item units), at least 95% of accepted claims and releases should appear on the other members' screens within 1 second. A member whose connection drops should see the current server state within 5 seconds after the network returns.<br><br>**Why these numbers:** 100 members and 200 units are the largest group and session the backend accepts, so the target covers every case the app allows. 1 second is the longest delay that keeps the user's flow of thought uninterrupted, even though the delay is noticed (Nielsen, *Usability Engineering*, 1993). Members claim items at the same table, so a slower update invites two people to tap the same item. 95% rather than every update, because mobile networks occasionally delay a message; a late update never produces a wrong result, since the backend accepts only one owner per unit and the recovery path repairs the screen. A dropped connection is shown on screen and pauses claims, so recovery must finish well inside the 10 seconds a user keeps attention on a waiting task (same source); 5 seconds leaves half of that as margin. The app meets it with a 3-second snapshot poll plus up to 2 seconds for that request over a mobile connection (Section 3.8). |
| **NFR-3 — Offline Availability** | With no network connection, the user can add, edit, delete and view personal records, as long as each record is in the base currency or its exchange rate is already cached. Each change is saved on the device as soon as the user confirms it.<br><br>**Why:** Users record a purchase right after paying, often in a store, on transit or abroad without roaming, where the signal is weak or missing. If saving needed the server, they would have to remember the expense and enter it later, and forgotten entries make the ledger wrong. |

## 3. Design Specification

### 3.1. Domain Components and Responsibility Boundaries

Ledger’s backend is deployed as a single Express/TypeScript application organized into four logical components: User Management, Group and Invitation Management, Group Bill Splitting, and Bill Import. The diagrams use these component names and refer to the personal accounting domain as Expense Management, which runs on the Android front end.

#### User Management

- Handles account registration, password and Google sign-in, identity linking, profile updates, Ledger sessions, and up to three named cloud saves per account. Keeping authentication and session management here lets other components reuse the same identity checks, while account-level cloud saves stay separate from the working ledger on Android.

#### Group and Invitation Management

- Create active groups; manage names, membership, invitation generation/preview/acceptance, member departure, removal, and deletion. This method ensures that joining, leaving, and removing members follow consistent rules.


#### Group Bill Splitting

- Validate and create/edit/delete shared expenses; compute Equal, Percentage and Custom splits. Keeping split calculations and expense updates in one component ensures that the same rules apply whether a shared expense is entered manually or copied from a personal record.

#### Bill Import

- Bill Import validates uploaded files, uses OpenAI to suggest transactions from receipts and CSV/PDF statements for user review, and retrieves and validates historical exchange rates from Frankfurter (ECB data). Keeping file parsing and external API calls here lets Expense Management focus on reviewing and saving transactions.

### 3.2. Databases and State Ownership

#### MongoDB — Backend Account and Group State
It stores the working personal ledger on the device. Local storage lets users record and review expenses offline without signing in.

#### SQLite — Android Expense Management
Android SQLite stores the working personal ledger on the device so users can record and review expenses offline. Restoring a cloud save replaces the local ledger in a single transaction after validation, without merging it with existing records.

### 3.3. External Modules

| Module | Current interface and purpose | Boundary |
| --- | --- | --- |
| **Google Authentication** | `verifyGoogleToken(idToken, audience)` uses `google-auth-library` to verify Google tokens and obtain verified identity evidence. | Used by User Management; Ledger issues its own session rather than using the Google token as a group API session. |
| **OpenAI Document Recognition** | `OpenAiDocumentExtractor.extract(file, defaultCurrency): Promise<Extraction>` calls the Responses API with structured transaction output. | Used by Bill Import after explicit submission by a signed-in user. Requires backend-only configuration. A single receipt can include a total, items, tax and tip for review. |
| **Exchange-rate Service (Frankfurter / ECB)** | `FrankfurterFxProvider.quote(from, to, date): Promise<ExchangeQuote>` requests historical rates from Frankfurter. | Implemented. Returns `{rate, date, source}`; Expense Management performs amount conversion. A prior effective date is accepted only within the configured seven-day tolerance. |

### 3.4. Main Interfaces

#### Conventions

All `/api/groups/*`, `/api/split-sessions/*`, `/api/operations/*` and `/api/ledger-saves/*` routes, profile retrieval and update, logout, and `POST /api/ledger/imports/preview` require `Authorization: Bearer <token>`. The other `/api/ledger/*` routes are guest routes. API errors return `{error}`; Expense Management errors are local exceptions.

`Session` is `{token, expiresAt, user}`. `ExchangeQuote` is `{rate, date, source}`, with the rate as decimal text. `Extraction` is `{candidates: [{rowId, input, warnings}], warnings}`, where `input` has `kind`, `amount`, `currency`, `date`, `merchant`, `category` and `notes`.

#### User Management — HTTP Interfaces

| Interface | Input | Result |
| --- | --- | --- |
| `POST /api/auth/register` | `username, password, confirmPassword` | 201 `Session`; creates a password account. |
| `POST /api/auth/login` | `username, password` | 200 `Session`. |
| `POST /api/auth/google` | `idToken` | 200 `{status: "signed-in", ...Session}` or `{status: "registration-required", profile}`. |
| `POST /api/auth/google/register` | `idToken, username, password, confirmPassword` | 201 session for a new account; 200 for an existing Google identity. |
| `POST /api/auth/google/link` | `idToken, username, password` | 200 session; links the Google identity to an existing password account. |
| `GET /api/users/me` | Session | 200 `{user}`. |
| `PATCH /api/users/me` | `displayName?`, `avatarDataUrl?`, `newPassword?`, plus `currentPassword` or `googleIdToken` for a password change | 200 `{user}`; a wrong current password returns 403. |
| `POST /api/auth/logout` | Session | 204; revokes the session. |
| `GET /api/ledger-saves` | Session | 200 `{slots}`; summaries of the three slots. |
| `GET /api/ledger-saves/{slot}` | Slot 1–3 | 200 `{save}` with records; 404 if empty. |
| `PUT /api/ledger-saves/{slot}` | `name, deviceName, baseCurrency, records, replaces` | 200 `{save}`. `replaces` is the revision being overwritten, or `null` for an empty slot; a mismatch returns 409. |
| `PATCH /api/ledger-saves/{slot}` | `name, revision` | 200 `{save}`; renames without re-uploading. |
| `DELETE /api/ledger-saves/{slot}?revision=` | Slot and revision | 204; device records are unaffected. |

Invalid credentials or sessions return 401, invalid registration fields 400, and conflicting identities 409.

#### Group and Invitation Management — HTTP Interfaces

| Interface | Input | Result and permission |
| --- | --- | --- |
| `POST /api/groups` | `name, description?, currency?, requestId` | 201 `{group, invitation}`; any Authenticated User. Default currency CAD; a matching retry returns 200 and may create a new invitation. |
| `GET /api/groups` | Session | 200 `{groups}`; the caller's active groups. |
| `POST /api/groups/{groupId}/invitations` | Group ID | 201 `{invitation}` with link, token and expiry; any member. |
| `GET /api/groups/invitations/{token}` | Token | 200 `{group, inviterName, expiresAt, alreadyMember}`; preview without joining. |
| `POST /api/groups/invitations/{token}/accept` | Token | 200 `{group}`; adds the caller once, within the member limit. |
| `PUT /api/groups/{groupId}/name` | `name` | 200 `{group}`; any member. |
| `DELETE /api/groups/{groupId}` | Group ID | 204; owner only, soft deletion. |
| `POST /api/groups/{groupId}/leave` | Group ID | 204; the group is deleted if the caller is the owner. |
| `DELETE /api/groups/{groupId}/members/{memberId}` | Group and member IDs | 204; owner only, and not the owner themself. |
| `GET /invite/{token}` | Token; public | HTML fallback with group and inviter names and a link into the app; grants no access. |
| `GET /.well-known/assetlinks.json` | Public | Android App Link association; no user data. |

#### Group Bill Splitting — HTTP Interfaces

| Interface | Input | Result and permission |
| --- | --- | --- |
| `POST /api/groups/{groupId}/expenses` | `description, amount, paidBy, splitMode, shares[], requestId` | 201 `{expense}`, or 200 for an identical retry; any member. |
| `PUT /api/groups/{groupId}/expenses/{expenseId}` | `description, amount, paidBy, splitMode, shares[], revision` | 200 `{expense}`; creator or owner. A stale revision or a split-session expense returns 409. |
| `DELETE /api/groups/{groupId}/expenses/{expenseId}?revision=` | Expense ID and revision | 204; creator or owner. A stale revision or a split-session expense returns 409. |
| `GET /api/groups/{groupId}/summary` | Group ID | 200 `{group, totalCents, expenseCount, memberShares, expenses, recentLimit}`; members only. Includes member names and roles, and `canEdit` and the caller's `importedByMe` per expense. |
| `POST /api/groups/{groupId}/shared-entries` | `sourceId, input` (personal transaction) | 201 `{expense, alreadyShared: false}`, or 200 with `alreadyShared: true` for a repeat; equal split with the caller as payer. A changed repeat returns 409. |
| `GET /api/groups/{groupId}/expenses/{expenseId}/personal-entry` | Expense ID | 200 `{input, groupName, expenseId, sourcePersonalId, importedByMe}` with only the caller's positive share. |
| `POST /api/groups/{groupId}/expenses/{expenseId}/personal-entry/imported` | Expense ID | 200 `{importedByMe: true}`, also on repeat; the caller needs a positive share. Records the caller's import without changing the expense revision. |
| `POST /api/groups/{groupId}/split-sessions` | `reviewed, requestId, description, amountCents, taxCents?, tipCents?, paidBy, units[]` | 201 `{session}`, or 200 for an identical retry; owner only. 1–200 positive units that, with tax and tip, add up exactly to the total. |
| `POST /api/split-sessions/{sessionId}/claims` | `unitId, action` (`claim` or `unclaim`), `version, operationKey` | 200 `{session, operation}`; 409 for a taken unit, stale version or closed session; 403 for releasing another member's unit. |
| `POST /api/split-sessions/{sessionId}/finalize` | `version, operationKey` | 200 `{session, operation, expense}`; owner only, once every unit is assigned. Posts one expense with its subtotal, tax and tip even when retried. |
| `GET /api/groups/{groupId}/snapshot` | Group ID | 200 `{groupId, expenses, splitSessions}`; completes any interrupted finalization first. |
| `GET /api/operations/{operationKey}` | Operation key | 200 `{operation}`, with `expense` when available; 404 for another member's operation. |

Amounts travel as decimal text. `splitMode` is `equal`, `percentage`, `adjusted` (Equal + adjustments) or `custom`; each share is `{userId, amount?, percentage?, adjustment?}`, and a Custom meal adds `customCalculation {tipRate, members[{userId, subtotal, extraTaxRate}]}`, which the backend recalculates. Stored allocations are `{userId, amountCents}`. Payer and participants must be members; participants are unique and number 1–100. The currency comes from the group. `memberShares` is allocated spending, not debt.

#### Bill Import — HTTP Interfaces

| Interface | Input | Result |
| --- | --- | --- |
| `GET /api/ledger/meta` | None | 200 `{currencies, categories, documentImportAvailable, localStatementImportAvailable, maxDocumentBytes, maxImageBytes}`. |
| `GET /api/ledger/exchange` | `from, to, date=YYYY-MM-DD` | 200 `ExchangeQuote` for a date from 1999-01-04 to today (UTC); a rate, not a converted amount. |
| `POST /api/ledger/imports/preview` | `fileName, mimeType, dataBase64, defaultCurrency`; session | 200 `Extraction` from OpenAI, with `receipt {subtotal, tax, tip, items[{name, quantity, unitPrice}]}` for a single receipt; no database write. 401 without a valid session. |
| `POST /api/ledger/imports/statement-preview` | Any | 410 `{error}`; retired. Statements now use `/imports/preview`. |

Images are limited to 5 MiB, and PDFs and CSV files to 20 MiB. Files must have a JPEG, PNG, WebP or PDF signature, or be UTF-8 CSV text. The preview route allows two concurrent extractions.

#### Internal Component Interfaces

The calls one backend component makes to another. Expense Management on Android reaches the backend only through the HTTP interfaces above.

| Caller → Provider | Interface | Purpose |
| --- | --- | --- |
| Group and Invitation Management, Group Bill Splitting, Bill Import → User Management | `requireSession(users, sessions): RequestHandler` | Check the bearer token and attach the signed-in user before a protected route runs. |
| Group Bill Splitting → User Management | `authenticateSession(users, sessions, token)`; `validSession(sessions, tokenHash, userId)` | Authenticate a `/dutch` connection, and recheck its session before each subscription and delivery. |
| Group and Invitation Management, Group Bill Splitting → User Management | `users.findById(userId): Promise<UserRecord \| null>` | Look up the inviter's and members' display names. |
| User Management → Group and Invitation Management | `removeAccountGroups(userId): Promise<void>` | When an account is deleted, remove the user from every group, pass ownership to the next member, and delete groups left empty. |
| Group Bill Splitting → Group and Invitation Management | `findMemberGroup(groupId, userId)`; `requireGroupMember: RequestHandler`; `groupJson(group)` | Load a group only for a current member, and serialize it. |
| Group and Invitation Management → Group Bill Splitting | `publishMembershipChange(change)`; `publishGroupChange(groupId, type)` | Tell the live publisher that a group's members or name changed. |
| Group Bill Splitting → Bill Import | `validateInput(value): NormalizedTransaction` | Validate a personal transaction before it is copied to a group. |
| User Management → Bill Import | `validateInput(value)`; `convertMinor(amountMinor, from, to, rate): number` | Validate each record in a cloud save and check its stored conversion. |

#### Live Events — Socket.IO `/dutch` Namespace

Connections pass the Ledger session in `auth.token` or the Authorization header; invalid sessions are rejected.

| Event | Direction and payload | Purpose |
| --- | --- | --- |
| `subscribe` / `unsubscribe` | Client → server, `{groupId}`, acknowledged | Join or leave a group room; joining requires membership. |
| **`onGroupUpdated`** | Server → members, `{groupId, sequence, event, session}` | A committed split-session creation, claim, release or finalization, with the session's sequence for ordering. |
| **`onGroupMembershipChanged`** | Server → members, `{groupId, type}` (`joined`, `left`, `removed`, `deleted`) | Clients reload the group summary; a removed or departing member only receives an access invalidation. |
| **`onGroupChanged`** | Server → members, `{groupId, type}` (`expense-added`, `expense-updated`, `expense-deleted`, `renamed`, `split-finalized`) | Clients reload the group summary and keep unsaved drafts. |

#### Planned Interfaces — Repayments

| Interface | Input | Intended result |
| --- | --- | --- |
| `POST /api/groups/{groupId}/repayments` | `toUserId, amount, operationKey` | A repayment awaiting the recipient's confirmation. |
| `POST /api/repayments/{repaymentId}/confirm` | Repayment ID; recipient's session | The confirmed repayment and recalculated net balances. |

### 3.5. Frameworks and Libraries

| Framework/library | Purpose and reason |
| --- | --- |
| Kotlin, Jetpack Compose, Material 3 | Kotlin and Compose build the native Android screens, and Material 3 provides shared controls and styling. Compared with XML layouts and manual view updates, Compose lets the receipt review and live split screens render directly from Kotlin state. Material 3 gives those screens consistent components without a custom widget library. |
| Kotlin coroutines | Coroutines move repository and HTTP work to `Dispatchers.IO` so the UI stays responsive. Compared with callbacks or manually managed threads, suspend functions keep sequential steps, such as importing a receipt and loading its preview, readable at the call site. |
| Android SQLite / `SQLiteOpenHelper` | SQLite stores local entries, cached quotes, preferences, and request replay records. Compared with a preferences store, SQLite supports querying individual entries and committing entries and their request result together. `SQLiteOpenHelper` gives Ledger direct control over its existing SQL and transaction boundaries without adding Room. |
| `HttpURLConnection` and `org.json` | These built-in APIs send REST requests and parse JSON responses. Compared with adding Retrofit and a serializer, they suit Ledger’s approach of sharing HTTP transport logic and mapping payloads explicitly in each feature’s API client. |
| Credential Manager 1.3.0 and googleid 1.1.1 | Credential Manager presents Google account selection, and googleid gives the app the Google ID token to send to the backend. Compared with implementing a browser-based Google OAuth flow directly, this fits Ledger’s native Android sign-in and its existing server-side ID-token verification. |
| Node.js 22 and TypeScript ~5.9 | Node.js runs Ledger’s REST and live-update services in one process. Compared with plain JavaScript, TypeScript catches mismatches in internal expense, split-session, and API types at build time, while the app validates untrusted request data at runtime. |
| Express 5.2.1 | Express handles routing, middleware, bounded JSON parsing, and errors. Compared with Node’s raw HTTP module, it lets Ledger apply shared session and request-handling middleware across feature routes without implementing routing and middleware dispatch itself. |
| escape-html ^1.0.3 | escape-html escapes the group name, inviter name and invitation token in the public invitation page (`GET /invite/{token}`), the only HTML the backend renders. Compared with a template engine, one small escaping function is enough for a single page, and compared with hand-written escaping it covers every HTML special character. |
| Mongoose ^9.11.2 | Mongoose defines MongoDB schemas and indexes for groups, expenses, and split sessions and supports conditional updates and aggregation. Compared with using the MongoDB driver directly, it keeps document definitions and validation close to the models while still allowing database-level updates for operations such as exclusive item claims. Its `sanitizeFilter` option, together with explicit validation of every identifier, keeps client input from becoming MongoDB query operators. This replaced the separate mongo-sanitize package, which only stripped operators and could not check that an identifier was well formed. |
| google-auth-library 11.1.0 | The backend verifies Google ID-token signatures, audience, issuer, and expiry with this library. Compared with implementing Google token verification from scratch, the library handles Google’s signing keys and token checks while Ledger remains responsible for issuing its own sessions. |
| Node crypto | Node crypto supplies scrypt password hashing with salts, secure random session and invitation tokens, and SHA-256 token hashes. Its built-in primitives cover these needs without adding separate hashing and token-generation packages. |
| Socket.IO 4.8.3 and Android client 2.1.2 | Socket.IO delivers authenticated live split updates over `/dutch`, with WSS in release. Compared with periodic polling alone, it can push accepted changes to connected members as they happen. Compared with raw WebSocket, it supplies namespaces, events, and client reconnection. Ledger handles recovery of missed state with snapshots. |
| dotenv | dotenv loads backend settings from a local `.env` file into environment variables. Compared with hard-coding values or maintaining a separate development configuration format, it lets local development and deployment use the same setting names, with secrets supplied outside application code. |
| Jest, Supertest, mongodb-memory-server | Jest runs domain and interface tests, Supertest sends requests through the Express routes, and mongodb-memory-server provides isolated MongoDB instances. Compared with mock-only tests, this setup exercises MongoDB-specific behavior such as unique indexes and conditional updates without relying on a shared database. |
| JUnit, Compose UI testing, Espresso | JUnit runs Android domain and persistence tests. Compose UI testing makes assertions against the same semantics users interact with, and Espresso supports device interactions such as Back navigation. Compared with coordinate-based UI scripts, these tests can target UI meaning and observable behavior even when the layout changes. |

### 3.6. Dependency Diagram

In Figure 2, an arrow from A to B means A calls an interface defined in B; the labels name those interfaces (Section 3.4).

![Ledger dependency diagram](images/requirements-and-design/dependency-diagram.png)

**Figure 2 — Dependency diagram.**

### 3.7. Sequence Diagrams

#### UC-01 — Import a Receipt

```mermaid
sequenceDiagram
    actor User
    participant App as Android app
    participant API as Bill Import
    participant Auth as User Management
    participant AI as OpenAI
    participant DB as Local SQLite
    User->>App: Add a bill, then select a file or take a photo
    alt File exceeds the size limit (5a)
        App-->>User: Show size error and offer sources again
    else Document ready
        App-->>User: Show selected document and extraction action
        User->>App: Extract with OpenAI
        App->>API: POST /api/ledger/imports/preview
        API->>Auth: Verify signed-in session
        Auth-->>API: Authenticated user
        API->>AI: Extract receipt details
        alt Recognition succeeds
            AI-->>API: Transaction and receipt details
            API-->>App: Return extracted data for review
            User->>App: Review entry and confirm import
            App->>DB: Save reviewed transaction
            DB-->>App: Saved
            App-->>User: Show entry and success notice
        else Recognition fails (7a)
            AI-->>API: Service error
            API-->>App: Recognition failed
            App-->>User: Show error and keep document for retry
        end
    end
```

#### UC-02 — Resolve Duplicate Candidates

![UC-02 — Resolve Duplicate Candidates](images/requirements-and-design/uc-02-resolve-duplicate-candidates.png)

#### UC-03 — Reuse a Personal Bill

![UC-03 — Reuse a Personal Bill](images/requirements-and-design/uc-03-reuse-a-personal-bill.png)

#### UC-04 — Claim Receipt Items

![UC-04 — Claim Receipt Items](images/requirements-and-design/uc-04-claim-receipt-items.png)

#### UC-05 — Create an Expense Group

![UC-05 — Create an Expense Group](images/requirements-and-design/uc-05-create-an-expense-group.png)

### 3.8. Design of Non-Functional Requirements

#### NFR-1 — Access Control and Privacy

Protected APIs and live connections validate session credentials and expiry. Group operations require active membership; owner actions and expense changes enforce role permissions. Members can retrieve only their own personal-entry share and operation results. Live delivery rechecks session and membership, immediately excluding removed members.

Personal records are stored locally in SQLite. Recognition requires explicit submission and validates upload size/type; the OpenAI key remains server-side, and uploaded documents are not persisted. Bank statements, including CSV files, go through the same explicit recognition.

Paid recognition requires sign-in and applies rate and concurrency limits; per-account quotas remain planned. Guest FX routes are rate-limited. Release connections require HTTPS/WSS.

#### NFR-2 — Real-Time Responsiveness

Android uses background coroutines. Backend limits on uploads, import rows, extraction concurrency and timeouts bound the work done per request, and FX caching avoids repeating a rate lookup. Group summaries include totals for every expense but at most the 50 most recent expense cards, so the response and the page stay the same size however long a group has been in use.

Committed changes are pushed over /dutch as soon as they are saved. Sequence numbers, snapshots and operation lookup recover missed updates. The intervals below follow from the NFR-2 targets:

- **3-second snapshot poll while disconnected.** Once the network returns, the next poll is at most 3 seconds away, which leaves up to 2 seconds for the request itself within the 5-second recovery target.
- **Socket.IO reconnection back-off from 1 to 10 seconds.** The first retry is fast enough for a brief signal loss, and the 10-second cap limits each device to one attempt every 10 seconds while the server is down. Polling restores the screen in the meantime, so the back-off does not lengthen recovery.
- **15-second check while connected (every fifth poll).** It catches a lost final event or a membership change that no later event would reveal. Even at the 100-member limit this adds only about 7 snapshot requests per second per session (100 members / 15 seconds).
- **Limits of 100 members per group and 200 units per split session.** The backend rejects anything larger, so these are the load the NFR-2 targets are stated for.

The 1-second delivery and 5-second recovery targets have not yet been measured at that load.

#### NFR-3 — Offline Availability

Personal records are stored in an on-device SQLite database, and each save, edit, delete or import runs in one local transaction. A record in another currency uses the cached exchange rate when one exists. Only an uncached exchange rate, document recognition (including CSV statements), cloud backups and group features call the backend.

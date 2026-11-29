package com.example.cpen321application.e2e

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.example.cpen321application.*
import com.example.cpen321application.integration.FullStackBackend
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import java.util.UUID

internal class CloudBackupE2eTest {
    private val compose = createAndroidComposeRule<MainActivity>()
    private val ui = FullStackUi(compose)
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private val account = TestAccount()
    private lateinit var session: Session
    private lateinit var initial: LedgerSnapshot
    private lateinit var originalCurrency: String
    private val storage get() = SessionStorage(context)
    private var previous: Session? = null
    private fun local() = LedgerRepository(context).use { it.snapshot() }
    private fun slots() = LedgerSavesApi.list(session.token)
    private fun remote(slot: Int) = LedgerSavesApi.load(session.token, slot)

    private val fixture = object : ExternalResource() {
        override fun before() {
            FullStackBackend.assumeEnabled()
            check(BuildConfig.API_BASE_URL.trimEnd('/') == "http://10.0.2.2:3000")
            val empty = local()
            check(empty.records.isEmpty()) { "Cloud restore tests need an empty disposable device ledger" }
            originalCurrency = empty.baseCurrency
            previous = storage.load()
            session = AccountApi.register(account.name, account.password, account.password)
            storage.save(session)
            LedgerRepository(context).use { repo ->
                add(repo, "Lunch", "12.50", "expense")
                add(repo, "Refund", "4", "income")
                initial = repo.snapshot()
            }
        }
        override fun after() {
            try {
                LedgerRepository(context).use { it.restore(LedgerSnapshot(originalCurrency, emptyList())) }
            } finally {
                previous?.let(storage::save) ?: storage.clear()
                AccountApi.logout(session.token)
            }
        }
    }
    @get:Rule val rules: RuleChain = RuleChain.outerRule(fixture).around(compose)

    private fun add(repo: LedgerRepository, merchant: String, amount: String, kind: String) {
        repo.save(LedgerInput(kind, amount, repo.baseCurrency(), "2026-01-15", merchant, "Other", "Fixture: $merchant"),
            requestId = UUID.randomUUID().toString())
    }

    private fun openCloud() {
        compose.waitUntil(20_000) { compose.activity.hasWindowFocus() }
        compose.onNodeWithTag("section-Me").performClick()
        ui.waitFor("Cloud saves")
        ui.button("Cloud saves").performClick()
        ui.waitFor("Save or load your whole ledger")
        compose.waitUntil(20_000) { compose.onAllNodes(hasTestTag("cloud-save-1")).fetchSemanticsNodes().isNotEmpty() }
    }

    private fun slotButton(slot: Int, label: String) =
        compose.onNode(hasAnyAncestor(hasTestTag("cloud-save-$slot")) and hasText(label) and hasClickAction())
            .performScrollTo().assertIsDisplayed()

    private fun dialogButton(label: String) = compose.onNode(hasAnyAncestor(isDialog()) and hasText(label) and hasClickAction())

    private fun nameSave(name: String) {
        ui.waitFor("Save name")
        compose.onNode(hasText("Save name") and hasSetTextAction()).performTextReplacement(name)
        dialogButton("Save").performClick()
    }

    private fun notice(text: String) {
        ui.waitFor(text)
        compose.onNodeWithText(text).assertExists()
        dialogButton("Close").performClick()
    }

    @Test fun savesWholeLedgerToThreeSlotsRenamesAndDeletesOne() {
        openCloud()
        val names = listOf("January", "Before trip", "Expenses")
        for ((index, name) in names.withIndex()) {
            val slot = index + 1
            slotButton(slot, "Save here").performClick()
            nameSave(name)
            notice("Saved 2 transactions to $name.")
            assertEquals(initial, remote(slot))
        }
        val before = slots().associateBy { it.slot }
        assertEquals(names, (1..3).map { before.getValue(it).name })
        slotButton(2, "Rename").performClick()
        nameSave("Travel")
        ui.waitFor("Travel")
        val renamed = slots().single { it.slot == 2 }
        assertEquals("Travel", renamed.name)
        assertTrue(renamed.revision > before.getValue(2).revision)
        assertEquals(initial, remote(2))
        slotButton(2, "Delete").performClick()
        ui.waitFor("Delete Travel?")
        dialogButton("Cancel").performClick()
        assertEquals(renamed, slots().single { it.slot == 2 })
        slotButton(2, "Delete").performClick()
        dialogButton("Delete save").performClick()
        notice("Travel was deleted. Transactions on this device were not changed.")
        compose.onNode(hasAnyAncestor(hasTestTag("cloud-save-2")) and hasText("Empty slot")).assertExists()
        assertEquals(listOf(before.getValue(1), before.getValue(3)), slots().sortedBy { it.slot })
        for (slot in listOf(1, 3)) assertEquals(initial, remote(slot))
        assertEquals(initial, local())
    }

    @Test fun staleOverwritePreservesPeerSaveUntilUserConfirmsAgain() {
        val peer = AccountApi.login(account.name, account.password)
        try {
            val first = LedgerSavesApi.saveNamed(peer.token, 1, initial, "Peer", null, "Original")
            openCloud()
            slotButton(1, "Save here").performClick()
            ui.waitFor("Overwrite Original?")
            val winner = initial.copy(records = initial.records.take(1))
            val newer = LedgerSavesApi.saveNamed(peer.token, 1, winner, "Peer", first.revision, "Peer update")
            dialogButton("Overwrite").performClick()
            nameSave("Stale attempt")
            notice("This save slot changed on another device. Review the save slots and try again.")
            assertEquals(newer, slots().single())
            assertEquals(winner, remote(1))
            assertEquals(initial, local())
            ui.waitFor("Peer update")
            slotButton(1, "Save here").performClick()
            ui.waitFor("Overwrite Peer update?")
            dialogButton("Overwrite").performClick()
            nameSave("Current ledger")
            notice("Saved 2 transactions to Current ledger.")
            val saved = slots().single()
            assertEquals("Current ledger", saved.name)
            assertTrue(saved.revision > newer.revision)
            assertEquals(initial, remote(1))
        } finally { AccountApi.logout(peer.token) }
    }

    @Test fun loadRequiresConfirmationAndRestoresWholeSnapshot() {
        val db = "cloud-peer-${UUID.randomUUID()}.db"
        val expected = try {
            LedgerRepository(context, databaseName = db).use { repo ->
                repo.restore(LedgerSnapshot(if (originalCurrency == "USD") "CAD" else "USD", emptyList()))
                add(repo, "Train fare", "19.25", "expense")
                repo.snapshot()
            }
        } finally { context.deleteDatabase(db) }
        val saved = LedgerSavesApi.saveNamed(session.token, 3, expected, "Peer", null, "Commute")
        openCloud()
        slotButton(3, "Load").performClick()
        val warning = "Loading replaces the 2 transactions on this device with the 1 transactions in Commute. Changes you have not saved to the cloud will be lost."
        ui.waitFor(warning)
        assertEquals(initial, local())
        dialogButton("Cancel").performClick()
        assertEquals(initial, local())
        slotButton(3, "Load").performClick()
        ui.waitFor(warning)
        dialogButton("Load and replace").performClick()
        notice("Loaded Commute: 1 transactions are now on this device.")
        ui.waitFor("This device: 1 transactions")
        assertEquals(expected, local())
        assertEquals(saved, slots().single())
        assertEquals(expected, remote(3))
        compose.onNodeWithTag("section-Expenses").performClick()
        compose.onNodeWithTag("ledger-dashboard").performScrollToNode(hasText("Train fare"))
        compose.onNodeWithText("Train fare").assertIsDisplayed()
    }
}

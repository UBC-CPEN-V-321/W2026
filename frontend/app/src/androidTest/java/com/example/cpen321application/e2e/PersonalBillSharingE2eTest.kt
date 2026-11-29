package com.example.cpen321application.e2e

import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.UiScrollable
import androidx.test.uiautomator.UiSelector
import androidx.test.uiautomator.Until
import androidx.test.platform.app.InstrumentationRegistry
import com.example.cpen321application.*
import com.example.cpen321application.integration.FullStackBackend
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import java.util.UUID

internal class PersonalBillSharingE2eTest {
    private val activity = ActivityScenarioRule(MainActivity::class.java)
    private val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private val merchant = "UC03 " + UUID.randomUUID().toString().take(8)
    private lateinit var owner: Session
    private lateinit var group: ExpenseGroup
    private lateinit var original: LedgerRecord
    private val backend = FullStackBackend()
    private var previousSession: Session? = null

    // The use case starts signed in, with an existing personal expense and a two-member group.
    private val fixture = object : ExternalResource() {
        override fun before() {
            FullStackBackend.assumeEnabled()
            check(BuildConfig.API_BASE_URL.trimEnd('/') == "http://10.0.2.2:3000")
            val storage = SessionStorage(context)
            previousSession = storage.load()
            val account = backend.register()
            owner = AccountApi.login(account.name, account.password)
            val created = GroupManagementApi.create(owner.token, "Flat $merchant", "", "CAD", uuid())
            group = created.group
            backend.join(account, backend.otherDevice(), group.id)
            original = LedgerRepository(context).use {
                it.save(LedgerInput(amount = "30.00", merchant = merchant, category = "Food", notes = "Team lunch"),
                    requestId = uuid())
            }
            storage.save(owner)
        }

        override fun after() {
            try {
                LedgerRepository(context).use { repo ->
                    repo.load().filter { it.input.merchant == merchant }.forEach { repo.delete(it.id, it.revision) }
                }
                val storage = SessionStorage(context)
                previousSession?.let(storage::save) ?: storage.clear()
                AccountApi.logout(owner.token)
            } finally {
                backend.close()
            }
        }
    }
    @get:Rule val rules: RuleChain = RuleChain.outerRule(fixture).around(activity)

    @Test fun sharesPersonalBillAndReplacesOriginalWithOwnShare() {
        openShareDialog()
        selectGroup(group)
        submitShare(1)
        openImportPreview()
        confirmImport(1500)
        val bill = summary(group).expenses.single()
        assertEquals(3000L, bill.amountCents)
        assertEquals(owner.account.id, bill.paidBy)
        assertEquals(listOf(1500L, 1500L), bill.shares.map { it.amountCents })
        assertEquals(original.input, bill.personalInput)
    }

    @Test fun retriesRemainingGroupAfterConnectionLoss() {
        GroupManagementApi.create(owner.token, "Trip $merchant", "", "CAD", uuid())
        val groups = GroupExpenseApi.groups(owner.token)
        assertEquals(2, groups.size)
        openShareDialog()
        groups.forEach(::selectGroup)
        val interrupted = groups.last()
        fun connection(state: String) {
            AccountApi.request("PUT", "/test/share-connection/${interrupted.id}/$state", JSONObject())
        }
        connection("offline")
        try {
            tap("Share selected")
            visible("Can't reach the server. Check your connection and try again.")
            visible("1 copies saved or already shared.")
            assertEquals(merchant, summary(groups.first()).expenses.single().description)
            assertEquals(0, summary(interrupted).expenseCount)
        } finally {
            connection("online")
        }
        submitShare(2)
        groups.forEach { assertEquals(merchant, summary(it).expenses.single().description) }
    }

    @Test fun changedAllocationRequiresReviewAndSecondConfirmation() {
        openShareDialog()
        selectGroup(group)
        submitShare(1)
        openImportPreview()
        val bill = summary(group).expenses.single()
        // A second client edits the real group expense while the original preview stays open.
        GroupExpenseApi.updateBill(owner.token, group.id, bill.id,
            BillSubmission(merchant, bill.paidBy, "equal", bill.shares, BillAmounts(4000)), bill.revision)
        tap("Confirm import")
        visible("This expense changed. Review your updated share before importing.")
        previewAmount(2000)
        assertOriginal(3000)
        confirmImport(2000)
    }

    private fun openShareDialog() {
        val search = UiSelector().className("android.widget.EditText")
        UiScrollable(UiSelector().scrollable(true)).setAsVerticalList().scrollIntoView(search)
        device.findObject(search).setText(merchant)
        scrollTo("Share to groups")
        tap("Share to groups")
        visible("$merchant · CAD 30.00")
        visible("Equal split among 2 members")
    }

    private fun selectGroup(target: ExpenseGroup) {
        visible("${target.name} · CAD")
        val index = GroupExpenseApi.groups(owner.token).indexOfFirst { it.id == target.id }
        val boxes = device.findObjects(By.clazz("android.widget.CheckBox"))
        boxes[index].click()
    }

    private fun visible(text: String): UiObject2 =
        requireNotNull(device.wait(Until.findObject(By.text(text)), 15_000)) {
            "Missing visible text: $text. Screen: " + device.findObjects(By.text(java.util.regex.Pattern.compile(".+")))
                .joinToString { it.text.orEmpty() }
        }

    private fun tap(text: String) = visible(text).click()

    private fun scrollTo(text: String) {
        repeat(8) {
            if (device.hasObject(By.text(text))) return
            val x = device.displayWidth / 2
            device.swipe(x, device.displayHeight * 2 / 3, x, device.displayHeight / 3, 18)
            device.waitForIdle(500)
        }
        visible(text)
    }

    private fun submitShare(count: Int) {
        tap("Share selected")
        visible("$count copies saved or already shared.")
        tap("Done")
    }

    private fun openImportPreview() {
        tap("Group")
        scrollTo(group.name)
        tap(group.name)
        scrollTo("Import my share")
        tap("Import my share")
        visible(merchant)
        visible("Your original personal entry will be updated to your share to avoid counting the same expense twice.")
        previewAmount(1500)
    }

    private fun previewAmount(cents: Long) {
        visible(Money.display(cents, "CAD"))
    }

    private fun confirmImport(cents: Long) {
        tap("Confirm import")
        visible("Your share was imported.")
        tap("Done")
        tap("My Expenses")
        scrollTo(merchant)
        scrollTo("− " + Money.display(cents, "CAD"))
        assertOriginal(cents)
    }

    private fun assertOriginal(cents: Long) {
        val saved = LedgerRepository(context).use { it.load().single { row -> row.input.merchant == merchant } }
        assertEquals(original.id, saved.id)
        assertEquals(cents, saved.amountMinor)
    }

    private fun summary(target: ExpenseGroup) = GroupExpenseApi.summary(owner.token, target.id)
    private fun uuid() = UUID.randomUUID().toString()
}

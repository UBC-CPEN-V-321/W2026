package com.example.cpen321application.e2e

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.example.cpen321application.*
import com.example.cpen321application.integration.BackendAccount
import com.example.cpen321application.integration.FullStackBackend
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import java.util.UUID

internal class LeaveExpenseGroupE2eTest {
    private val compose = createAndroidComposeRule<MainActivity>()
    private val ui = FullStackUi(compose)
    private val backend = FullStackBackend()
    private val storage get() = SessionStorage(InstrumentationRegistry.getInstrumentation().targetContext)
    private val name = "Trip " + UUID.randomUUID().toString().take(8)
    private lateinit var id: String
    private lateinit var actor: BackendAccount
    private lateinit var peer: BackendAccount
    private lateinit var observer: BackendAccount
    private lateinit var session: Session
    private var previous: Session? = null

    private val fixture = object : ExternalResource() {
        override fun before() {
            FullStackBackend.assumeEnabled()
            check(BuildConfig.API_BASE_URL.trimEnd('/') == "http://10.0.2.2:3000")
            actor = backend.register()
            peer = backend.otherDevice()
            observer = backend.otherDevice()
            session = AccountApi.login(actor.name, actor.password)
            previous = storage.load()
            storage.save(session)
        }
        override fun after() {
            previous?.let(storage::save) ?: storage.clear()
            try { AccountApi.logout(session.token) } finally { backend.close() }
        }
    }
    @get:Rule val rules: RuleChain = RuleChain.outerRule(fixture).around(compose)

    private fun createTrip(owner: BackendAccount, member: BackendAccount): GroupBill {
        id = backend.createGroup(owner, name)
        backend.join(owner, member, id)
        backend.join(owner, observer, id)
        val accounts = listOf(owner, member, observer)
        val shares = accounts.map { BillShare(it.id, 1000) }
        GroupExpenseApi.addBill(owner.token, id,
            BillSubmission("Train tickets", owner.id, "equal", shares, BillAmounts(3000)), UUID.randomUUID().toString())
        for (account in accounts) assertEquals(id, backend.groupNamed(account, name))
        val bill = GroupExpenseApi.summary(owner.token, id).expenses.single()
        assertEquals(1000L, bill.shares.single { it.userId == member.id }.amountCents)
        return bill
    }

    private fun openSettings() {
        ui.openGroup(name)
        ui.waitFor("Train tickets")
        compose.onNodeWithContentDescription("Group settings").performScrollTo().performClick()
        ui.waitFor("Members (3)")
    }

    private fun confirm(label: String) =
        compose.onNode(hasAnyAncestor(isDialog()) and hasClickAction() and hasText(label)).performClick()

    private fun expectStatus(status: Int, action: () -> Unit) {
        try { action(); fail("Expected HTTP $status") }
        catch (error: ApiException) { assertEquals(status, error.status) }
    }

    private fun assertNoAccess(token: String) {
        assertFalse(GroupExpenseApi.groups(token).any { it.id == id })
        expectStatus(404) { GroupExpenseApi.summary(token, id) }
    }

    private fun backOnList(notice: String) {
        ui.waitFor(notice)
        ui.waitFor("Join group")
        compose.waitUntil(20_000) { compose.onAllNodesWithText(name).fetchSemanticsNodes().isEmpty() }
    }

    @Test fun memberLeavesAndRemainingAccountsKeepTheOriginalShares() {
        val original = createTrip(peer, actor)
        openSettings()
        compose.onNodeWithText("Delete group").assertDoesNotExist()
        expectStatus(403) { GroupManagementApi.delete(session.token, id) }
        ui.button("Leave group").performClick()
        ui.waitFor("Leave $name?")
        confirm("Confirm leave")
        backOnList("You left the group.")
        assertNoAccess(session.token)
        for (remaining in listOf(peer, observer)) {
            val summary = GroupExpenseApi.summary(remaining.token, id)
            assertEquals(setOf(peer.id, observer.id), summary.members.map { it.id }.toSet())
            val bill = summary.expenses.single()
            assertEquals(original.id, bill.id)
            assertEquals(original.shares, bill.shares)
            assertEquals(original.amountCents, bill.amountCents)
            assertEquals(1000L, summary.memberShares.single { it.userId == actor.id }.amountCents)
        }
    }

    @Test fun remainingMemberSeesDepartedMembersShareOnSavedBill() {
        createTrip(peer, actor)
        assertFalse(GroupManagementApi.leave(observer.token, id))
        ui.openGroup(name)
        ui.waitFor("$name (2)")
        ui.waitFor("Former members (saved expenses)")
        ui.waitFor("Train tickets")
        ui.button("View split").performClick()
        compose.onNodeWithText("Former member: CAD 10.00").performScrollTo().assertIsDisplayed()
        val bill = GroupExpenseApi.summary(session.token, id).expenses.single()
        assertEquals(1000L, bill.shares.single { it.userId == observer.id }.amountCents)
    }

    @Test fun ownerLeavingDeletesGroupForEveryAccount() {
        val original = createTrip(actor, peer)
        val link = GroupManagementApi.invite(session.token, id)
        val token = requireNotNull(invitationTokenFromLink(link.link))
        assertEquals(id, GroupManagementApi.preview(peer.token, token).group.id)
        openSettings()
        ui.button("Delete group").performClick()
        ui.waitFor("This deletes the group for all members")
        confirm("Cancel")
        assertEquals(original.id, GroupExpenseApi.summary(peer.token, id).expenses.single().id)
        ui.button("Delete group").performClick()
        ui.waitFor("This deletes the group for all members")
        confirm("Delete group")
        backOnList("Group deleted for all members.")
        for (account in listOf(actor, peer, observer)) assertNoAccess(account.token)
        expectStatus(404) { GroupManagementApi.preview(peer.token, token) }
        expectStatus(404) { GroupManagementApi.accept(peer.token, token) }
    }
}

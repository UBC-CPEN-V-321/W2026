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

internal class RemoveGroupMemberE2eTest {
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

    private fun inviteToken(issuer: BackendAccount): String =
        requireNotNull(invitationTokenFromLink(GroupManagementApi.invite(issuer.token, id).link))

    @Test fun ownerRemovesMemberRevokingAccessAndInvitesButKeepingShares() {
        val original = createTrip(actor, peer)
        val visitor = backend.otherDevice()
        val memberInvite = inviteToken(peer)
        val ownerInvite = inviteToken(actor)
        assertEquals(id, GroupManagementApi.preview(visitor.token, memberInvite).group.id)
        openSettings()
        compose.onNodeWithTag("remove-member-${peer.id}").performScrollTo().performClick()
        confirm("Remove member")
        ui.waitFor("Members (2)")
        compose.onNodeWithTag("remove-member-${peer.id}").assertDoesNotExist()
        assertNoAccess(peer.token)
        expectStatus(404) { GroupManagementApi.preview(visitor.token, memberInvite) }
        expectStatus(404) { GroupManagementApi.accept(visitor.token, memberInvite) }
        assertNoAccess(visitor.token)
        assertEquals(id, GroupManagementApi.preview(visitor.token, ownerInvite).group.id)
        val summary = GroupExpenseApi.summary(observer.token, id)
        assertEquals(setOf(actor.id, observer.id), summary.members.map { it.id }.toSet())
        val saved = summary.expenses.single()
        assertEquals(original.id, saved.id)
        assertEquals(original.amountCents, saved.amountCents)
        assertEquals(original.shares, saved.shares)
        assertEquals(1000L, summary.memberShares.single { it.userId == peer.id }.amountCents)
        compose.onNodeWithContentDescription("Back to group expenses").performScrollTo().performClick()
        ui.waitFor("Former members (saved expenses)")
        ui.button("View split").performClick()
        compose.onNodeWithText("Former member: CAD 10.00").performScrollTo().assertIsDisplayed()
    }

    @Test fun ordinaryMemberCannotRemoveAnotherMember() {
        val original = createTrip(peer, actor)
        openSettings()
        compose.onNodeWithTag("remove-member-${observer.id}").assertDoesNotExist()
        expectStatus(403) { GroupManagementApi.removeMember(session.token, id, observer.id) }
        val summary = GroupExpenseApi.summary(observer.token, id)
        assertEquals(setOf(peer.id, actor.id, observer.id), summary.members.map { it.id }.toSet())
        assertEquals(original.id, summary.expenses.single().id)
    }
}

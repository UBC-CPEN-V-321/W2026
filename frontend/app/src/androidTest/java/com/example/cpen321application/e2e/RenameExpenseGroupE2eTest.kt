package com.example.cpen321application.e2e

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.example.cpen321application.*
import com.example.cpen321application.integration.FullStackBackend
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import java.util.UUID

internal class RenameExpenseGroupE2eTest {
    private val compose = createAndroidComposeRule<MainActivity>()
    private val ui = FullStackUi(compose)
    private val backend = FullStackBackend()
    private val storage get() = SessionStorage(InstrumentationRegistry.getInstrumentation().targetContext)
    private var previous: Session? = null
    private lateinit var member: Session
    private val signedIn = object : ExternalResource() {
        override fun before() {
            FullStackBackend.assumeEnabled()
            check(BuildConfig.API_BASE_URL.trimEnd('/') == "http://10.0.2.2:3000")
            val account = backend.register()
            member = AccountApi.login(account.name, account.password)
            previous = storage.load()
            storage.save(member)
        }

        override fun after() {
            try {
                previous?.let(storage::save) ?: storage.clear()
                AccountApi.logout(member.token)
            } finally { backend.close() }
        }
    }
    @get:Rule val rules: RuleChain = RuleChain.outerRule(signedIn).around(compose)

    @Test fun ordinaryMemberRenamesGroupAndSeesNewNameAfterReopening() {
        val owner = backend.otherDevice()
        val suffix = UUID.randomUUID().toString().take(8)
        val original = "Trip $suffix"
        val renamed = "Team dinner $suffix"
        val groupId = backend.createGroup(owner, original)
        val invitation = GroupManagementApi.invite(owner.token, groupId)
        GroupManagementApi.accept(member.token, requireNotNull(invitationTokenFromLink(invitation.link)))
        val before = GroupExpenseApi.summary(member.token, groupId)
        assertEquals(owner.id, before.group.ownerId)
        assertEquals("member", before.members.single { it.id == member.account.id }.role)

        ui.openGroup(original)
        ui.waitFor("$original (2)")
        compose.onNodeWithContentDescription("Group settings").performScrollTo().performClick()
        ui.button("Rename group").performClick()
        val field = compose.onNode(hasText("Group name *") and hasSetTextAction())
        field.assertTextContains(original).performTextReplacement(renamed)
        ui.button("Save name").performClick()
        compose.waitUntil(20_000) { compose.onAllNodesWithText("Save name").fetchSemanticsNodes().isEmpty() }
        ui.waitFor(renamed)
        compose.onNodeWithContentDescription("Back to group expenses").performScrollTo().performClick()
        ui.waitFor("$renamed (2)")
        compose.onNodeWithContentDescription("Back to groups").performScrollTo().performClick()
        ui.waitFor("Join group")
        ui.waitFor(renamed)
        compose.onNodeWithText(original).assertDoesNotExist()
        ui.button(renamed).performClick()
        ui.waitFor("+ Add a bill")
        compose.onNodeWithText("$renamed (2)").assertExists()
        assertEquals(groupId, backend.groupNamed(owner, renamed))
        assertEquals(renamed, GroupExpenseApi.summary(owner.token, groupId).group.name)
    }
}

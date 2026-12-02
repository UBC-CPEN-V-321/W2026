package com.example.cpen321application.e2e

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.example.cpen321application.*
import com.example.cpen321application.integration.FullStackBackend
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import java.util.UUID

internal class CreateExpenseGroupE2eTest {
    private val compose = createAndroidComposeRule<MainActivity>()
    private val ui = FullStackUi(compose)
    private val name = "UC05 " + UUID.randomUUID().toString().take(8)
    private val description = "Shared travel expenses"
    private lateinit var session: Session
    private val storage get() = SessionStorage(InstrumentationRegistry.getInstrumentation().targetContext)
    private var previous: Session? = null

    private val signedIn = object : ExternalResource() {
        override fun before() {
            FullStackBackend.assumeEnabled()
            check(BuildConfig.API_BASE_URL.trimEnd('/') == "http://10.0.2.2:3000")
            val account = TestAccount()
            session = AccountApi.register(account.name, account.password, account.password)
            previous = storage.load()
            storage.save(session)
        }

        override fun after() {
            previous?.let(storage::save) ?: storage.clear()
            AccountApi.logout(session.token)
        }
    }
    @get:Rule val rules: RuleChain = RuleChain.outerRule(signedIn).around(compose)

    @Test fun createsCadGroupWithOwnerAndInvitation() {
        openForm()
        ui.button("CAD").assertIsDisplayed()
        field("Group name *").performTextReplacement(name)
        submit().performClick()
        closeInvitation()
        checkOnlyGroup("CAD", "")
    }

    @Test fun emptyAndWhitespaceNamesDisableCreation() {
        openForm()
        submit().assertIsNotEnabled()
        field("Group name *").performTextReplacement("   ")
        submit().assertIsNotEnabled()
        assertEquals(0, GroupExpenseApi.groups(session.token).size)
        field("Group name *").performTextReplacement(name)
        submit().assertIsEnabled()
    }

    @Test fun retriesWithOriginalFormAfterLostConnection() {
        openForm()
        field("Group name *").performTextReplacement(name)
        field("Description (optional)").performTextReplacement(description)
        ui.button("CAD").performClick()
        compose.onNodeWithText("USD").performScrollTo().performClick()
        connection("offline")
        try {
            submit().performClick()
            ui.waitFor("Can't reach the server. Check your connection and try again.")
            field("Group name *").assertTextContains(name)
            field("Description (optional)").assertTextContains(description)
            ui.button("USD").assertIsDisplayed()
            submit().assertIsEnabled()
            assertEquals(0, GroupExpenseApi.groups(session.token).size)
        } finally {
            connection("online")
        }
        submit().performClick()
        closeInvitation()
        checkOnlyGroup("USD", description)
    }

    private fun openForm() {
        compose.waitUntil(20_000) { compose.activity.hasWindowFocus() }
        ui.openGroupsTab()
        ui.button("Create group").performClick()
        ui.waitFor("Group name *")
        compose.onNodeWithText("Create Group").assertExists()
        compose.onNodeWithText("Group expenses").assertDoesNotExist()
    }

    private fun field(label: String) = compose.onNode(hasText(label) and hasSetTextAction()).performScrollTo()
    private fun submit() = ui.button("Create group")

    private fun closeInvitation() {
        ui.waitFor("Invite to $name")
        val link = compose.onNode(hasText("Invitation link")).fetchSemanticsNode()
            .config[androidx.compose.ui.semantics.SemanticsProperties.EditableText].text
        assertNotNull(invitationTokenFromLink(link))
        ui.button("Copy link").assertIsEnabled()
        ui.button("Share").assertIsEnabled()
        ui.button("Done").performClick()
        ui.waitFor("Group created. You are the owner.")
        ui.waitFor("$name")
    }

    private fun checkOnlyGroup(currency: String, expectedDescription: String) {
        val group = GroupExpenseApi.groups(session.token).single()
        val summary = GroupExpenseApi.summary(session.token, group.id)
        assertEquals(name, summary.group.name)
        assertEquals(currency, summary.group.currency)
        assertEquals(expectedDescription, summary.group.description)
        assertEquals(session.account.id, summary.group.ownerId)
        assertEquals(session.account.id, summary.members.single().id)
    }

    private fun connection(state: String) {
        AccountApi.request("PUT", "/test/group-creation/$state", JSONObject(), session.token)
    }
}

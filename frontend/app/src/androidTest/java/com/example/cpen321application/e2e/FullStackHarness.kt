package com.example.cpen321application.e2e

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.platform.app.InstrumentationRegistry
import com.example.cpen321application.MainActivity
import java.util.UUID
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.After
import org.junit.Before

internal data class TestAccount(
    val name: String = "fs" + UUID.randomUUID().toString().take(8),
    val password: String = UUID.randomUUID().toString(),
)

internal abstract class FullStackE2eTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    protected val ui = FullStackUi(compose)
    protected val owner = TestAccount()
    protected val member = TestAccount()

    @Before fun requireFullStack() {
        assumeTrue("Start the isolated backend and enable ledgerFullStack",
            InstrumentationRegistry.getArguments().getString("ledgerFullStack") == "true")
    }

    private var usedAccount = false

    @After fun signOutTestAccount() {
        if (usedAccount) ui.openGuestAccount()
    }

    protected fun createGroupWithMember(group: String) {
        usedAccount = true
        ui.register(owner)
        ui.openGroupsTab()
        ui.button("Create group").performClick()
        ui.waitFor("Group name *")
        compose.onNodeWithText("Group name *").performTextInput(group)
        ui.button("Create group").performClick()
        ui.waitFor("Share this invitation")
        val link = compose.onNode(hasText("Invitation link"))
            .fetchSemanticsNode().config[SemanticsProperties.EditableText].text
        ui.button("Done").performClick()
        ui.waitFor("Group created. You are the owner.")

        ui.register(member)
        ui.openGroupsTab()
        ui.button("Join group").performClick()
        compose.onNodeWithText("Invitation link").performTextInput(link)
        ui.button("Continue").performClick()
        ui.waitFor("invites you to $group")
        ui.button("Accept").performClick()
        ui.waitFor("· 2 members")

        ui.signIn(owner.name, owner.password)
        ui.openGroup(group)
        ui.waitFor("· 2 members")
    }
}

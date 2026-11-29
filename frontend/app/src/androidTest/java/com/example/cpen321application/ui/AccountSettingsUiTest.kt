package com.example.cpen321application.ui

import com.example.cpen321application.*
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso
import com.example.cpen321application.ui.theme.CPEN321ApplicationTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.util.UUID

class AccountSettingsUiTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    private val session = Session("unused-settings-test-token", Long.MAX_VALUE,
        Account("settings-test-${UUID.randomUUID()}", "settings@example.com", "Settings Test", listOf("password"), "2026-10-18T10:00:00Z"))

    private fun setTestContent(content: @Composable () -> Unit) {
        compose.runOnUiThread { compose.activity.setContent(content = content) }
    }

    private fun openAccount() {
        setTestContent {
            CPEN321ApplicationTheme {
                Scaffold { insets ->
                    val scroll = rememberScrollState()
                    Column(Modifier.fillMaxSize().padding(insets).verticalScroll(scroll).padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)) {
                        AccountScreen(session, {}, {}, {}, onNavigate = { scroll.scrollTo(0) })
                    }
                }
            }
        }
    }

    @Test fun avatarOffersCameraAndLibraryAndCancelPreservesProfile() {
        openAccount()
        compose.onNodeWithTag("account-avatar").performClick()
        compose.onNodeWithText("Take a picture").assertIsDisplayed()
        compose.onNodeWithText("Choose from a library").assertIsDisplayed()
        compose.onNodeWithText("Cancel").performClick()
        compose.onNodeWithText("Settings Test").assertIsDisplayed()
    }

    @Test fun editExposesRequestedFieldsAndValidatesBeforeSaving() {
        openAccount()
        compose.onNodeWithTag("edit-account").performClick()
        compose.onNodeWithText("Account settings").assertIsDisplayed()
        compose.onNodeWithTag("account-name").performTextReplacement("")
        Espresso.closeSoftKeyboard()
        compose.onNodeWithTag("account-row-Time zone").assertDoesNotExist()
        compose.onNodeWithTag("account-row-Default currency").assertDoesNotExist()
        compose.onNodeWithTag("save-account").performScrollTo().performClick()
        compose.onNodeWithText("Enter your name.").assertExists()
        compose.onNodeWithText("Account changes saved.").assertDoesNotExist()
    }

    @Test fun emailChangeRequiresCurrentPasswordAndBackConfirmsDiscard() {
        openAccount()
        compose.onNodeWithTag("edit-account").performClick()
        compose.onNodeWithTag("account-email").performTextReplacement("changed@example.com")
        Espresso.closeSoftKeyboard()
        compose.onNodeWithTag("save-account").performScrollTo().performClick()
        compose.onNodeWithText("Confirm your current password.").assertExists()
        Espresso.pressBack()
        compose.waitUntil(5_000) {
            runCatching { compose.onNodeWithText("Discard changes?").assertIsDisplayed(); true }.getOrDefault(false)
        }
        compose.onNodeWithText("Discard changes?").assertIsDisplayed()
        compose.onNodeWithText("Discard").performClick()
        compose.onNodeWithText("settings@example.com").assertIsDisplayed()
    }

    @Test fun restoringSettingsKeepsProfileEditsAndDropsPasswords() {
        var showSettings by mutableStateOf(true)
        setTestContent {
            val savedState = rememberSaveableStateHolder()
            if (showSettings) savedState.SaveableStateProvider("settings") {
                Column(Modifier.verticalScroll(rememberScrollState())) { AccountSettingsScreen(session, {}, {}, {}) }
            }
        }
        compose.onNodeWithTag("account-email").performTextReplacement("edited@example.com")
        compose.onNodeWithText("Change password").performScrollTo().performClick()
        for (field in listOf("New password", "Confirm new password", "Current password")) {
            compose.onNodeWithTag(field).performTextReplacement("temporary-password")
        }
        compose.runOnIdle { showSettings = false }
        compose.onNodeWithTag("account-email").assertDoesNotExist()
        compose.runOnIdle { showSettings = true }
        compose.onNodeWithText("edited@example.com").assertExists()
        for (field in listOf("New password", "Confirm new password", "Current password")) {
            compose.onNodeWithTag(field).assert(SemanticsMatcher.expectValue(
                androidx.compose.ui.semantics.SemanticsProperties.EditableText, androidx.compose.ui.text.AnnotatedString("")))
        }
    }

    @Test fun settingsPayloadMatchesTheSelectedIdentityCheck() = runBlocking {
        val account = session.account
        val profile = SettingsProfile(" New   Name ", " SETTINGS@EXAMPLE.COM ", " 1234567 ")
        val basic = AccountSettingsChange(account, profile, null, "unused").payload { error("Unexpected Google prompt") }
        assertEquals(setOf("displayName", "phoneNumber"), basic.keys().asSequence().toSet())
        assertEquals("New Name", basic.getString("displayName"))
        assertEquals("1234567", basic.getString("phoneNumber"))

        val clearEmail = AccountSettingsChange(account, profile.copy(email = ""), null, "old-password")
        val cleared = clearEmail.payload { error("Unexpected Google prompt") }
        assertFalse(clearEmail.errors.hasErrors)
        assertEquals("", cleared.getString("email"))
        assertEquals("old-password", cleared.getString("currentPassword"))

        val google = account.copy(signInMethods = listOf("google"))
        val addPassword = AccountSettingsChange(google, profile, PasswordDraft("new-password", "new-password"), "unused")
        val credentials = addPassword.payload { "fresh-google-token" }
        assertFalse(addPassword.errors.hasErrors)
        assertEquals(setOf("displayName", "phoneNumber", "newPassword", "googleIdToken"), credentials.keys().asSequence().toSet())
        assertEquals("new-password", credentials.getString("newPassword"))
        assertEquals("fresh-google-token", credentials.getString("googleIdToken"))
    }

    @Test fun notificationMasterPreservesIndividualChoicesAcrossNavigation() {
        openAccount()
        compose.onNodeWithTag("account-row-Notifications").performScrollTo().performClick()
        compose.onNodeWithTag("preference-Expense activity").performScrollTo().assertIsOn().performClick().assertIsOff()
        compose.onNodeWithTag("preference-Allow notifications").performScrollTo().performClick()
        compose.onNodeWithTag("preference-Expense activity").assertIsNotEnabled()
        Espresso.pressBack()
        compose.onNodeWithTag("account-row-Notifications").performScrollTo().performClick()
        compose.onNodeWithTag("preference-Allow notifications").assertIsOff().performClick()
        compose.onNodeWithTag("preference-Expense activity").assertIsOff().assertIsEnabled()
        val preferences = AccountPreferences(ApplicationProvider.getApplicationContext(), session.account.id)
        assertFalse(preferences.enabled(NotificationPreference.ExpenseActivity))
        assertTrue(preferences.notificationsEnabled)
        val otherAccount = AccountPreferences(ApplicationProvider.getApplicationContext(), "other-${UUID.randomUUID()}")
        assertTrue(otherAccount.enabled(NotificationPreference.ExpenseActivity))
    }

    @Test fun cancelAccountDeletionKeepsUserSignedIn() {
        openAccount()
        compose.onNodeWithTag("delete-account").performScrollTo().performClick()
        compose.onNodeWithText("Delete account?").assertIsDisplayed()
        compose.onNodeWithText("Cancel").performClick()
        compose.onNodeWithText("Delete account?").assertDoesNotExist()
        compose.onNodeWithTag("log-out").performScrollTo().assertIsDisplayed()
    }

    @Test fun supportIsReachableAndRatingFollowsStoreConfiguration() {
        openAccount()
        compose.onNodeWithTag("account-row-Contact Us").performScrollTo().performClick()
        compose.onNodeWithText("Open support page").assertIsDisplayed()
        Espresso.pressBack()
        if (BuildConfig.LEDGER_STORE_URL.isBlank()) {
            compose.onNodeWithTag("account-row-Rate Ledger").assertDoesNotExist()
        } else {
            compose.onNodeWithTag("account-row-Rate Ledger").performScrollTo().assertIsDisplayed()
        }
        compose.onNodeWithTag("log-out").performScrollTo().performClick()
        compose.onNodeWithText("Log out?").assertIsDisplayed()
        compose.onNodeWithText("Cancel").performClick()
    }
}

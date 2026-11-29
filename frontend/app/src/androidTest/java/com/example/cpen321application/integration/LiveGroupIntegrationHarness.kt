package com.example.cpen321application.integration

import com.example.cpen321application.e2e.FullStackUi
import androidx.test.platform.app.InstrumentationRegistry
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.example.cpen321application.MainActivity
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import com.example.cpen321application.SessionStorage
import org.json.JSONObject

/** Base for the full-stack tests: the real app, a backend client and the shared UI steps. */
internal abstract class LiveGroupIntegrationTestBase {
    val compose = createAndroidComposeRule<MainActivity>()
    // Reset only authentication before Activity launch; no previous test's session may leak in.
    private val sessionIsolation = object : ExternalResource() {
        override fun before() {
            FullStackBackend.assumeEnabled()
            SessionStorage(InstrumentationRegistry.getInstrumentation().targetContext).clear()
        }
        override fun after() {
            SessionStorage(InstrumentationRegistry.getInstrumentation().targetContext).clear()
        }
    }
    @get:Rule val rules: RuleChain = RuleChain.outerRule(sessionIsolation).around(compose)
    protected lateinit var backend: FullStackBackend
    protected val ui = FullStackUi(compose)

    @Before fun requireBackend() {
        FullStackBackend.assumeEnabled()
        backend = FullStackBackend()
    }

    @After fun closeSessions() {
        if (::backend.isInitialized) backend.close()
    }

    // The member's view of the group's only bill, with each member's share in cents.
    protected fun onlyBill(member: BackendAccount, groupId: String): Pair<JSONObject, Map<String, Long>> {
        val bill = objects(backend.summary(member, groupId).getJSONArray("expenses")).single()
        return bill to objects(bill.getJSONArray("shares")).associate { it.getString("userId") to it.getLong("amountCents") }
    }
}

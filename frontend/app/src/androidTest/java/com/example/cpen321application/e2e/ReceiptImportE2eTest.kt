package com.example.cpen321application.e2e

import android.content.ContentValues
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.filters.SdkSuppress
import androidx.test.platform.app.InstrumentationRegistry
import com.example.cpen321application.*
import com.example.cpen321application.integration.FullStackBackend
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import java.util.UUID

@SdkSuppress(minSdkVersion = 29)
internal class ReceiptImportE2eTest {
    private val compose = createAndroidComposeRule<MainActivity>()
    private val ui = FullStackUi(compose)
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private val storage get() = SessionStorage(context)
    private val id = UUID.randomUUID().toString().take(8)
    private var previous: Session? = null
    private lateinit var session: Session
    private lateinit var name: String
    private var document: android.net.Uri? = null
    private val list get() = compose.onNodeWithTag("ledger-import")

    private val fixture = object : ExternalResource() {
        override fun before() {
            FullStackBackend.assumeEnabled()
            check(BuildConfig.API_BASE_URL.trimEnd('/') == "http://10.0.2.2:3000")
            previous = storage.load()
            val account = TestAccount()
            session = AccountApi.register(account.name, account.password, account.password)
            storage.save(session)
        }

        override fun after() {
            try {
                document?.let { context.contentResolver.delete(it, null, null) }
                removeImportedRows()
            } finally {
                previous?.let(storage::save) ?: storage.clear()
                AccountApi.logout(session.token)
            }
        }
    }
    @get:Rule val rules: RuleChain = RuleChain.outerRule(fixture).around(compose)

    private fun removeImportedRows() {
        if (!::name.isInitialized) return
        LedgerRepository(context).use { repo ->
            val imported = repo.load().filter { it.sourceFileName == name }
            for (row in imported) repo.delete(row.id, row.revision)
        }
    }

    private fun publish(kind: String, oversized: Boolean = false) {
        name = "uc01-$kind-$id.pdf"
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, name)
            put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val uri = requireNotNull(resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values))
        document = uri
        requireNotNull(resolver.openOutputStream(uri)).use { out ->
            val pdf = PdfDocument()
            try {
                val page = pdf.startPage(PdfDocument.PageInfo.Builder(300, 300, 1).create())
                val paint = Paint().apply { textSize = 12f }
                listOf(name.removeSuffix(".pdf"), "2026-01-15", "Pasta 2 x 10.00", "Tax 1.00  Tip 3.00", "Total CAD 24.00")
                    .forEachIndexed { index, line -> page.canvas.drawText(line, 10f, 25f + index * 20, paint) }
                pdf.finishPage(page)
                pdf.writeTo(out)
            } finally {
                pdf.close()
            }
            if (oversized) {
                val padding = ByteArray(1024 * 1024)
                repeat(20) { out.write(padding) }
            }
        }
        resolver.update(uri, ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) }, null, null)
    }

    private fun openSource() {
        compose.waitUntil(20_000) { compose.activity.hasWindowFocus() }
        ui.waitFor("Add a bill")
        compose.onNodeWithText("Add a bill").performClick()
        ui.waitFor("Choose a file")
        compose.onNodeWithText("Take a photo").assertExists()
    }

    private fun pick() {
        compose.onNodeWithText("Choose a file").performClick()
        selectDocumentInPicker(name)
    }

    private fun calls() = AccountApi.request("GET", "/test/receipt-calls/$name", token = session.token).getInt("count")
    private fun saved() = LedgerRepository(context).use { repo -> repo.load().filter { it.sourceFileName == name } }
    private fun extract() {
        ui.waitFor("Extract with OpenAI")
        compose.onNodeWithText("Extract with OpenAI").assertIsEnabled().performClick()
    }

    @Test fun removingSelectedDocumentSkipsRecognition() {
        publish("success")
        openSource()
        pick()
        ui.waitFor("Extract with OpenAI")
        assertEquals(0, calls())
        list.performScrollToNode(hasText("Remove document"))
        compose.onNodeWithText("Remove document").performClick()
        compose.onNodeWithText("Extract with OpenAI").assertDoesNotExist()
        compose.onNodeWithText("Choose a file").assertIsEnabled()
        assertEquals(0, calls())
        assertEquals(0, saved().size)
    }

    @Test fun reviewsAndSavesPersonalReceipt() {
        publish("success")
        openSource()
        pick()
        assertEquals(0, calls())
        extract()
        ui.waitFor("Confirm import (1)")
        val merchant = name.removeSuffix(".pdf")
        list.performScrollToNode(hasText("1. $merchant"))
        compose.onNodeWithText("1. $merchant").assertExists()
        list.performScrollToNode(hasText("2026-01-15 · Food"))
        compose.onNodeWithText("CAD 24.00 · Expense").assertExists()
        assertEquals(1, calls())
        assertEquals(0, saved().size)
        list.performScrollToNode(hasText("Edit"))
        compose.onNodeWithText("Edit").performClick()
        compose.onNodeWithTag("ledger-editor").performScrollToNode(hasText("Amount"))
        compose.onNode(hasText("Amount") and hasSetTextAction()).performTextReplacement("25.00")
        compose.onNodeWithText("Apply changes").performClick()
        ui.waitFor("Confirm import (1)")
        list.performScrollToNode(hasText("CAD 25.00 · Expense"))
        assertEquals(0, saved().size)
        compose.onNodeWithText("Confirm import (1)").assertIsEnabled().performClick()
        ui.waitFor("1 transaction imported.")
        val row = saved().single()
        assertEquals(merchant, row.input.merchant)
        assertEquals("2026-01-15", row.input.date)
        assertEquals("Food", row.input.category)
        assertEquals("CAD", row.input.currency)
        assertEquals(2500L, row.amountMinor)
        assertEquals("receipt", row.source)
        compose.onNodeWithTag("ledger-dashboard").performScrollToNode(hasText(merchant))
    }

    @Test fun oversizedPdfReturnsToSourcesWithoutUploading() {
        publish("size", oversized = true)
        openSource()
        pick()
        ui.waitFor("This file is too large. Choose a file of 20 MB or smaller.")
        compose.onNodeWithText("OK").performClick()
        compose.onNodeWithText("Choose a file").assertIsEnabled()
        compose.onNodeWithText("Take a photo").assertIsEnabled()
        compose.onNodeWithText(name).assertDoesNotExist()
        assertEquals(0, calls())
        assertEquals(0, saved().size)
    }

    @Test fun recognitionOutageKeepsDocumentForRetry() {
        publish("retry")
        openSource()
        pick()
        extract()
        ui.waitFor("Document recognition failed. Check the server API configuration or try another document.")
        compose.onNodeWithText("OK").performClick()
        list.performScrollToNode(hasText(name))
        assertEquals(1, calls())
        assertEquals(0, saved().size)
        extract()
        ui.waitFor("Confirm import (1)")
        list.performScrollToNode(hasText("1. " + name.removeSuffix(".pdf")))
        assertEquals(2, calls())
        assertEquals(0, saved().size)
    }

    @Test fun groupReceiptPrefillsBillAndItemizedSplit() {
        publish("group")
        val group = GroupManagementApi.create(session.token, "Dinner $id", "", "CAD", UUID.randomUUID().toString()).group
        ui.openGroup(group.name)
        ui.button("+ Add a bill").performClick()
        ui.waitFor("Choose a file")
        pick()
        extract()
        ui.waitFor("Let’s Go Dutch")
        ui.waitFor(name.removeSuffix(".pdf"))
        ui.button("Let’s Go Dutch").performClick()
        ui.waitFor("Item name")
        fun field(label: String, value: String) {
            compose.onNode(hasText(label) and hasSetTextAction()).performScrollTo().assertTextContains(value)
        }
        field("Receipt total (CAD)", "24.00")
        field("Item name", "Pasta")
        field("Qty", "2")
        field("Each", "10.00")
        field("Tax (optional)", "1.00")
        field("Tip (optional)", "3.00")
        assertEquals(1, calls())
        assertEquals(0, saved().size)
    }
}

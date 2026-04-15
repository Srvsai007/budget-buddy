package com.budgetbuddy.android

import com.budgetbuddy.android.util.BillExtractorUtil
import com.budgetbuddy.android.util.PdfUtil
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths

class BillExtractionTest {
    @Test
    fun extracts_bill_details_from_invoice_pdf() {
        val pdfPath = findInvoicePath()
        val bytes = Files.readAllBytes(pdfPath)

        val text = PdfUtil.extractTextFromBytes(bytes)
        assertTrue(text.isNotBlank(), "Extracted PDF text should not be blank")

        val details = BillExtractorUtil.extractBillDetails(text)

        assertNotNull(details.transactionDate, "Transaction date should be extracted/defaulted")
        assertNotNull(details.paymentMode, "Payment mode should be extracted/defaulted")
        assertNotNull(details.itemName, "Item name should be extracted/defaulted")
        assertNotNull(details.itemType, "Item type should be extracted/defaulted")
        assertNotNull(details.amount, "Amount should be extracted/defaulted")
        assertTrue((details.amount ?: 0.0) >= 0.0, "Amount should be non-negative")

        // Basic sanity guard to ensure parser generated meaningful output.
        assertFalse(details.itemName.orEmpty().isBlank(), "Item name should not be empty")
    }

    private fun findInvoicePath(): Path {
        val candidates = listOf(
            Paths.get("invoice.pdf"),
            Paths.get("..", "invoice.pdf"),
            Paths.get("..", "..", "invoice.pdf"),
        )

        return candidates.firstOrNull { Files.exists(it) }
            ?: throw IllegalStateException("invoice.pdf not found in expected locations")
    }
}

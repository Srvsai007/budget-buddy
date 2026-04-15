package com.budgetbuddy.android.util

import java.text.SimpleDateFormat
import java.util.Locale

data class ExtractedBillDetails(
    val transactionDate: String?,
    val paymentMode: String?,
    val itemName: String?,
    val itemType: String?,
    val amount: Double?,
)

object BillExtractorUtil {
    private val datePatterns = listOf(
        "\\d{4}-\\d{2}-\\d{2}",
        "\\d{2}/\\d{2}/\\d{4}",
        "\\d{2}-\\d{2}-\\d{4}",
    )

    private val paymentModes = listOf(
        "UPI", "Credit Card", "Debit Card", "Cash", "Net Banking",
        "Google Pay", "PhonePe", "Paytm", "BHIM", "Card",
    )

    private val itemTypes = listOf(
        "Vegetables", "Apparel", "Clothing", "Food", "Fruits", "Groceries",
        "Beverages", "Dining", "Snacks", "Dairy", "Personal Care", "Stationery",
        "Bakery", "Books", "Home Decor", "Insurance", "Accessories", "Shopping",
        "Electronics", "Transport", "Utilities", "Fuel", "Entertainment",
        "Medicines", "Fitness", "Sports", "Education", "Travel", "Rent", "Bills",
    )

    fun extractBillDetails(pdfText: String): ExtractedBillDetails {
        val transactionDate = extractDate(pdfText)
        val paymentMode = extractPaymentMode(pdfText)
        val itemName = extractItemName(pdfText)
        val itemType = extractItemType(pdfText) ?: "Shopping"
        val amount = extractAmount(pdfText)

        return ExtractedBillDetails(
            transactionDate = transactionDate ?: currentDateString(),
            paymentMode = paymentMode ?: "Card",
            itemName = itemName ?: "Purchase",
            itemType = itemType,
            amount = amount ?: 0.0,
        )
    }

    private fun extractDate(text: String): String? {
        for (pattern in datePatterns) {
            val regex = Regex(pattern)
            val match = regex.find(text)
            if (match != null) {
                return match.value
            }
        }
        return null
    }

    private fun extractPaymentMode(text: String): String? {
        for (mode in paymentModes) {
            if (text.contains(mode, ignoreCase = true)) {
                return mode
            }
        }
        return null
    }

    private fun extractItemName(text: String): String? {
        val lines = text.split("\n")
        for (line in lines) {
            val trimmed = line.trim()
            if (trimmed.isNotBlank() && trimmed.length in 3..50 && !trimmed.all { it.isDigit() }) {
                if (!itemTypes.any { it.equals(trimmed, ignoreCase = true) }) {
                    return trimmed
                }
            }
        }
        return null
    }

    private fun extractItemType(text: String): String? {
        for (type in itemTypes) {
            if (text.contains(type, ignoreCase = true)) {
                return type
            }
        }
        return null
    }

    private fun extractAmount(text: String): Double? {
        val amountRegex = Regex("""[₹$]?\s*(\d+(?:,\d{3})*(?:\.\d{2})?)""")
        val matches = amountRegex.findAll(text)
        for (match in matches) {
            val amountStr = match.groupValues[1].replace(",", "")
            val amount = amountStr.toDoubleOrNull()
            if (amount != null && amount > 0) {
                return amount
            }
        }
        return null
    }

    private fun currentDateString(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(System.currentTimeMillis())
    }
}

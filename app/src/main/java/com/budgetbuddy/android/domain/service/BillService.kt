package com.budgetbuddy.android.domain.service

import android.content.Context
import android.net.Uri
import com.budgetbuddy.android.data.local.dao.PaymentDao
import com.budgetbuddy.android.util.BillExtractorUtil
import com.budgetbuddy.android.util.PdfUtil
import java.math.BigDecimal

class BillService(private val context: Context, private val paymentDao: PaymentDao) {
    suspend fun processBillPdf(uri: Uri, username: String): Result<Pair<Int, String>> {
        return try {
            // Extract text from PDF
            val pdfText = PdfUtil.extractTextFromPdf(context, uri)
            if (pdfText.isEmpty()) {
                return Result.failure(Exception("Could not extract text from PDF"))
            }

            // Parse bill details from extracted text
            val billDetails = BillExtractorUtil.extractBillDetails(pdfText)

            // Insert into database
            val payment = com.budgetbuddy.android.data.local.db.PaymentEntity(
                username = username,
                transactionDate = billDetails.transactionDate ?: "2024-01-01",
                paymentMode = billDetails.paymentMode ?: "Unknown",
                itemName = billDetails.itemName ?: "Item",
                itemType = billDetails.itemType ?: "Shopping",
                amount = BigDecimal.valueOf(billDetails.amount ?: 0.0),
            )
            paymentDao.insertPayment(payment)

            val summary = "Processed: ${billDetails.itemName ?: "Item"} | ₹${BigDecimal.valueOf(billDetails.amount ?: 0.0).toPlainString()} via ${billDetails.paymentMode ?: "Unknown"}"
            Result.success(Pair(1, summary))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun processBillFromBytes(
        fileBytes: ByteArray,
        username: String,
        fileName: String,
    ): Result<Pair<Int, String>> {
        return try {
            // Extract text from PDF bytes
            val pdfText = PdfUtil.extractTextFromBytes(fileBytes)
            if (pdfText.isEmpty()) {
                return Result.failure(Exception("Could not extract text from PDF"))
            }

            // Parse bill details from extracted text
            val billDetails = BillExtractorUtil.extractBillDetails(pdfText)

            // Insert into database - use defaults for null values
            val payment = com.budgetbuddy.android.data.local.db.PaymentEntity(
                username = username,
                transactionDate = billDetails.transactionDate ?: "2024-01-01",
                paymentMode = billDetails.paymentMode ?: "Unknown",
                itemName = billDetails.itemName ?: "Item",
                itemType = billDetails.itemType ?: "Shopping",
                amount = BigDecimal.valueOf(billDetails.amount ?: 0.0),
            )
            paymentDao.insertPayment(payment)

            val summary = "Processed: ${billDetails.itemName ?: "Item"} | ₹${BigDecimal.valueOf(billDetails.amount ?: 0.0).toPlainString()} via ${billDetails.paymentMode ?: "Unknown"}"
            Result.success(Pair(1, summary))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun manualAddPayment(
        username: String,
        transactionDate: String,
        paymentMode: String,
        itemName: String,
        itemType: String,
        amount: BigDecimal,
    ): Result<Pair<Int, String>> {
        return try {
            val payment = com.budgetbuddy.android.data.local.db.PaymentEntity(
                username = username,
                transactionDate = transactionDate,
                paymentMode = paymentMode,
                itemName = itemName,
                itemType = itemType,
                amount = amount,
            )
            paymentDao.insertPayment(payment)

            val summary = "Added: $itemName | ₹${amount.toPlainString()} via $paymentMode"
            Result.success(Pair(1, summary))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

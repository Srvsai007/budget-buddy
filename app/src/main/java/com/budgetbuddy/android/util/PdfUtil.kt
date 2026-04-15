package com.budgetbuddy.android.util

import android.content.Context
import android.net.Uri
import org.apache.pdfbox.Loader
import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.text.PDFTextStripper

object PdfUtil {
    fun extractTextFromPdf(context: Context, uri: Uri): String {
        return try {
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                val bytes = inputStream.readBytes()
                Loader.loadPDF(bytes).use { document ->
                    val stripper = PDFTextStripper()
                    stripper.getText(document)
                }
            } ?: ""
        } catch (e: Exception) {
            throw RuntimeException("Failed to read PDF: ${e.message}", e)
        }
    }

    fun extractTextFromBytes(bytes: ByteArray): String {
        return try {
            Loader.loadPDF(bytes).use { document ->
                val stripper = PDFTextStripper()
                stripper.getText(document)
            }
        } catch (e: Exception) {
            throw RuntimeException("Failed to read PDF: ${e.message}", e)
        }
    }
}

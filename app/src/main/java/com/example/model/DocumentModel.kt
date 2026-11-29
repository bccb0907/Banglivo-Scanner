package com.example.model

import androidx.compose.ui.geometry.Offset
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class DocumentCategory(val displayName: String) {
    ALL("All Docs"),
    ID_CARD("ID Card"),
    PDF("PDF"),
    BANGLA_OCR("Bangla OCR"),
    BOOK("Book")
}

enum class EnhanceMode(val title: String, val description: String) {
    MAGIC_COLOR("Magic Color", "CamScanner crisp vibrant enhancement"),
    BLACK_WHITE("B&W", "High contrast black and white text"),
    GRAYSCALE("Grayscale", "Smooth 256-level gray document"),
    LIGHTEN("Lighten", "Removes shadows and page tint"),
    ORIGINAL("Original", "Original captured camera image")
}

data class ScannedPage(
    val id: String = UUID.randomUUID().toString(),
    val pageNumber: Int = 1,
    val imageResId: Int? = null,
    val localUri: String? = null,
    val rotationDegrees: Int = 0,
    val enhanceMode: EnhanceMode = EnhanceMode.MAGIC_COLOR,
    val extractedBanglaText: String = ""
)

data class ScannedDocument(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val category: DocumentCategory = DocumentCategory.ALL,
    val createdAt: Long = System.currentTimeMillis(),
    val pages: List<ScannedPage> = listOf(),
    val fileSizeFormatted: String = "1.4 MB",
    val isSynced: Boolean = true,
    val isFavorite: Boolean = false,
    val folder: String = "Default"
) {
    val formattedDate: String
        get() {
            val formatter = SimpleDateFormat("MMM dd, yyyy  HH:mm", Locale.getDefault())
            return formatter.format(Date(createdAt))
        }

    val pageCount: Int
        get() = pages.size.coerceAtLeast(1)
}

data class CropQuad(
    val topLeft: Offset = Offset(0.1f, 0.12f),
    val topRight: Offset = Offset(0.9f, 0.12f),
    val bottomRight: Offset = Offset(0.88f, 0.88f),
    val bottomLeft: Offset = Offset(0.12f, 0.88f)
)

data class ScannerSettings(
    val autoCropEnabled: Boolean = true,
    val hdProcessingEnabled: Boolean = true,
    val defaultEnhanceMode: EnhanceMode = EnhanceMode.MAGIC_COLOR,
    val watermarkEnabled: Boolean = false,
    val watermarkText: String = "Banglivo Scanned",
    val pinLockEnabled: Boolean = false,
    val pinCode: String = "1234",
    val pdfExportQuality: String = "High (300 DPI)",
    val autoCloudSync: Boolean = true,
    val storageUsedMb: Float = 1843f,
    val storageTotalMb: Float = 10240f
)

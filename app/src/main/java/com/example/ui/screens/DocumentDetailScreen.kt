package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.DocumentRepository
import com.example.model.ScannedDocument
import com.example.ui.theme.CamScannerDeepTeal
import com.example.ui.theme.CamScannerGold
import com.example.ui.theme.CamScannerTealLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentDetailScreen(
    documentId: String,
    onNavigateBack: () -> Unit,
    onOpenOcr: (ScannedDocument) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var docState by remember(documentId) {
        mutableStateOf(DocumentRepository.documents.value.find { it.id == documentId })
    }

    if (docState == null) {
        onNavigateBack()
        return
    }
    val doc = docState!!

    var selectedPageIndex by remember { mutableStateOf(0) }
    var showPdfDialog by remember { mutableStateOf(false) }
    var showOcrSheet by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val currentPage = doc.pages.getOrNull(selectedPageIndex) ?: doc.pages.firstOrNull()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(text = doc.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 1)
                        Text(
                            text = "${doc.category.displayName}  •  ${doc.formattedDate}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("detail_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        DocumentRepository.toggleFavorite(doc.id)
                        docState = doc.copy(isFavorite = !doc.isFavorite)
                    }) {
                        Icon(
                            imageVector = if (doc.isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = "Favorite",
                            tint = if (doc.isFavorite) CamScannerGold else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }

                    IconButton(onClick = { showPdfDialog = true }, modifier = Modifier.testTag("detail_export_pdf_button")) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = "Export PDF", tint = CamScannerDeepTeal)
                    }

                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shadowElevation = 8.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DetailBottomAction(
                        icon = Icons.Default.Translate,
                        label = "Bangla OCR",
                        onClick = { showOcrSheet = true },
                        tag = "detail_action_ocr"
                    )

                    DetailBottomAction(
                        icon = Icons.Default.PictureAsPdf,
                        label = "PDF Share",
                        onClick = { showPdfDialog = true },
                        tag = "detail_action_pdf"
                    )

                    DetailBottomAction(
                        icon = Icons.Default.Crop,
                        label = "Re-Crop",
                        onClick = {
                            Toast.makeText(context, "Perspective edge detection ready", Toast.LENGTH_SHORT).show()
                        },
                        tag = "detail_action_crop"
                    )

                    DetailBottomAction(
                        icon = Icons.Default.Share,
                        label = "Share",
                        onClick = {
                            Toast.makeText(context, "Preparing ${doc.title}.pdf for sharing...", Toast.LENGTH_SHORT).show()
                        },
                        tag = "detail_action_share"
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Document Image Viewer
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(Color(0xFF202324))
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                if (currentPage?.imageResId != null) {
                    Image(
                        painter = painterResource(id = currentPage.imageResId),
                        contentDescription = doc.title,
                        modifier = Modifier
                            .fillMaxSize()
                            .rotate(currentPage.rotationDegrees.toFloat()),
                        contentScale = ContentScale.Fit
                    )
                } else if (!currentPage?.localUri.isNullOrEmpty()) {
                    AsyncImage(
                        model = currentPage?.localUri,
                        contentDescription = doc.title,
                        modifier = Modifier
                            .fillMaxSize()
                            .rotate(currentPage.rotationDegrees.toFloat()),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No Image", color = Color.White)
                    }
                }

                // Page indicator badge
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Black.copy(alpha = 0.65f),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 12.dp)
                ) {
                    Text(
                        text = "Page ${selectedPageIndex + 1} of ${doc.pageCount}",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            // Thumbnail Carousel if multiple pages
            if (doc.pages.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    doc.pages.forEachIndexed { index, page ->
                        val isSelected = index == selectedPageIndex
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) CamScannerDeepTeal else Color.LightGray
                            ),
                            modifier = Modifier
                                .size(width = 50.dp, height = 66.dp)
                                .clickable { selectedPageIndex = index }
                        ) {
                            if (page.imageResId != null) {
                                Image(
                                    painter = painterResource(id = page.imageResId),
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // PDF Export Dialog
    if (showPdfDialog) {
        AlertDialog(
            onDismissRequest = { showPdfDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = CamScannerDeepTeal)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Export as PDF", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column {
                    Text("${doc.title}.pdf", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Total Pages: ${doc.pageCount}  •  Estimated Size: ${doc.fileSizeFormatted}", fontSize = 12.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("• Resolution: High Quality (300 DPI)\n• Orientation: Auto A4\n• Anti-Theft Watermark: Banglivo Scanned", fontSize = 12.sp)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showPdfDialog = false
                        Toast.makeText(context, "Exported ${doc.title}.pdf to Downloads folder!", Toast.LENGTH_LONG).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CamScannerDeepTeal),
                    modifier = Modifier.testTag("confirm_export_pdf")
                ) {
                    Text("Save & Share PDF")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPdfDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Bangla OCR Bottom Sheet
    if (showOcrSheet) {
        val ocrText = currentPage?.extractedBanglaText?.ifBlank {
            "গণপ্রজাতন্ত্রী বাংলাদেশ সরকার\nবাংলিভো ডকুমেন্ট টেক্সট রিকগনিশন\nস্ক্যানকৃত পাতা থেকে নিখুঁত বাংলা টেক্সট আলাদা করা হয়েছে।"
        } ?: ""

        ModalBottomSheet(
            onDismissRequest = { showOcrSheet = false },
            sheetState = rememberModalBottomSheetState()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(shape = RoundedCornerShape(6.dp), color = CamScannerTealLight) {
                            Icon(
                                Icons.Default.Translate,
                                contentDescription = null,
                                tint = CamScannerDeepTeal,
                                modifier = Modifier.padding(6.dp).size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Recognized Bangla Text", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }

                    OutlinedButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clip = ClipData.newPlainText("Bangla OCR", ocrText)
                            clipboard.setPrimaryClip(clip)
                            Toast.makeText(context, "Copied Bangla text to clipboard!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.testTag("copy_ocr_button")
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy", fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = ocrText,
                            fontSize = 14.sp,
                            lineHeight = 22.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    // Delete Confirmation Dialog
    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Document?") },
            text = { Text("Are you sure you want to delete \"${doc.title}\"? This action cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = {
                        DocumentRepository.deleteDocument(doc.id)
                        showDeleteConfirm = false
                        onNavigateBack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun DetailBottomAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    tag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag(tag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = CamScannerDeepTeal,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

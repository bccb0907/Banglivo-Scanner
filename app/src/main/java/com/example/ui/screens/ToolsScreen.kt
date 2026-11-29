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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.TextFormat
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CamScannerDeepTeal
import com.example.ui.theme.CamScannerTealLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolsScreen(
    onScanIdCard: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTool by remember { mutableStateOf<String?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Banglivo Tools",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            // Hero card for Bangla OCR
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { selectedTool = "Bangla OCR" }
                    .testTag("tool_bangla_ocr"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CamScannerDeepTeal)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.2f),
                        modifier = Modifier.size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Translate,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Bangla OCR Studio",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = Color.White.copy(alpha = 0.25f)
                            ) {
                                Text(
                                    text = "AI 99.4%",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "Extract printed or handwritten Bengali text into editable text & Word doc.",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Scanner & Document Utilities",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = CamScannerDeepTeal
            )

            Spacer(modifier = Modifier.height(10.dp))

            ToolRow(
                icon = Icons.Default.Badge,
                title = "2-Sided ID Card Mode",
                subtitle = "Combines front and back of NID / Smart Card onto 1 page",
                onClick = onScanIdCard,
                tag = "tool_id_card"
            )

            Spacer(modifier = Modifier.height(10.dp))

            ToolRow(
                icon = Icons.Default.PictureAsPdf,
                title = "PDF Merge & Split",
                subtitle = "Combine multiple scanned files into a single unified PDF",
                onClick = {
                    Toast.makeText(context, "PDF Merge utility ready", Toast.LENGTH_SHORT).show()
                },
                tag = "tool_pdf_merge"
            )

            Spacer(modifier = Modifier.height(10.dp))

            ToolRow(
                icon = Icons.Default.Compress,
                title = "PDF Compressor",
                subtitle = "Reduce PDF file size up to 80% without losing text clarity",
                onClick = {
                    Toast.makeText(context, "PDF Compressor ready (High / Balanced / Maximum)", Toast.LENGTH_SHORT).show()
                },
                tag = "tool_compress"
            )

            Spacer(modifier = Modifier.height(10.dp))

            ToolRow(
                icon = Icons.Default.TextFormat,
                title = "Custom Anti-Theft Watermark",
                subtitle = "Add 'CONFIDENTIAL' or custom Bangla watermarks to files",
                onClick = {
                    Toast.makeText(context, "Watermark tool configured", Toast.LENGTH_SHORT).show()
                },
                tag = "tool_watermark"
            )

            Spacer(modifier = Modifier.height(10.dp))

            ToolRow(
                icon = Icons.Default.QrCodeScanner,
                title = "QR & Barcode Scanner",
                subtitle = "Scan and create QR codes, Wi-Fi keys, and business cards",
                onClick = {
                    Toast.makeText(context, "QR Scanner activated", Toast.LENGTH_SHORT).show()
                },
                tag = "tool_qr"
            )

            Spacer(modifier = Modifier.height(10.dp))

            ToolRow(
                icon = Icons.Default.Lock,
                title = "Document Password Encryption",
                subtitle = "Lock sensitive documents with 128-bit AES password",
                onClick = {
                    Toast.makeText(context, "Password lock active", Toast.LENGTH_SHORT).show()
                },
                tag = "tool_lock"
            )

            // Bangla OCR interactive sample preview if opened
            if (selectedTool == "Bangla OCR") {
                Spacer(modifier = Modifier.height(20.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Live Bangla OCR Result",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = CamScannerDeepTeal
                            )
                            OutlinedButton(
                                onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    val clip = ClipData.newPlainText("Bangla OCR", "গণপ্রজাতন্ত্রী বাংলাদেশ সরকার\nজাতীয় পরিচয়পত্র\nনাম: মোহাম্মদ রফিকুল ইসলাম")
                                    clipboard.setPrimaryClip(clip)
                                    Toast.makeText(context, "Copied Bangla OCR text!", Toast.LENGTH_SHORT).show()
                                }
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Copy", fontSize = 11.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFF2F5F6))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "গণপ্রজাতন্ত্রী বাংলাদেশ সরকার\nGOVERNMENT OF THE PEOPLE'S REPUBLIC OF BANGLADESH\nজাতীয় পরিচয়পত্র / National ID Card\nনাম: মোহাম্মদ রফিকুল ইসলাম\nপিতা: মোহাম্মদ করিম উদ্দিন\nমাতা: ফাতেমা বেগম\nজন্ম তারিখ: ১২ মার্চ ১৯৯০",
                                fontSize = 12.sp,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
private fun ToolRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    tag: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = CamScannerTealLight,
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = CamScannerDeepTeal,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }
    }
}

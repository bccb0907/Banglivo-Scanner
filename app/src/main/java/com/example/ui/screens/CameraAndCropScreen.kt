package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CropFree
import androidx.compose.material.icons.filled.FlashAuto
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.DocumentRepository
import com.example.model.CropQuad
import com.example.model.DocumentCategory
import com.example.model.EnhanceMode
import com.example.model.ScannedDocument
import com.example.model.ScannedPage
import com.example.ui.components.InteractiveCropOverlay
import com.example.ui.theme.CamScannerDeepTeal
import com.example.ui.theme.CamScannerGold
import com.example.ui.theme.CamScannerTealAccent

enum class ScannerStep {
    CAMERA,
    CROP,
    ENHANCE
}

@Composable
fun CameraAndCropScreen(
    onDismiss: () -> Unit,
    onDocumentCreated: (ScannedDocument) -> Unit,
    modifier: Modifier = Modifier
) {
    var step by remember { mutableStateOf(ScannerStep.CAMERA) }

    // Camera settings
    var flashMode by remember { mutableStateOf(0) } // 0: Auto, 1: On, 2: Off
    var scanMode by remember { mutableStateOf("Document") } // Document, ID Card, Bangla OCR, Book
    var selectedImageRes by remember { mutableStateOf<Int?>(R.drawable.sample_bangla_doc) }
    var pickedImageUri by remember { mutableStateOf<Uri?>(null) }

    // Crop settings
    var cropQuad by remember {
        mutableStateOf(
            CropQuad(
                topLeft = Offset(0.08f, 0.10f),
                topRight = Offset(0.92f, 0.10f),
                bottomRight = Offset(0.90f, 0.90f),
                bottomLeft = Offset(0.10f, 0.90f)
            )
        )
    }
    var rotationDegrees by remember { mutableStateOf(0) }

    // Enhance settings
    var selectedEnhanceMode by remember { mutableStateOf(EnhanceMode.MAGIC_COLOR) }
    var documentTitle by remember { mutableStateOf("Banglivo_Scan_${System.currentTimeMillis() % 10000}") }
    var showSaveDialog by remember { mutableStateOf(false) }

    // Gallery photo picker launcher
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            pickedImageUri = uri
            selectedImageRes = null
            step = ScannerStep.CROP
        }
    }

    // Laser animation in viewfinder
    val laserY = remember { Animatable(0f) }
    LaunchedEffect(step) {
        if (step == ScannerStep.CAMERA) {
            laserY.animateTo(
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(2000, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                )
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("camera_and_crop_screen")
    ) {
        when (step) {
            // STEP 1: Full-Screen Camera Viewfinder Interface
            ScannerStep.CAMERA -> {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Simulated realistic viewfinder background showing the document to be captured
                    val currentPreviewRes = if (scanMode == "ID Card") R.drawable.sample_id_card else R.drawable.sample_bangla_doc
                    Image(
                        painter = painterResource(id = currentPreviewRes),
                        contentDescription = "Camera Viewfinder",
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("camera_viewfinder_image"),
                        contentScale = ContentScale.Crop
                    )

                    // Viewfinder Document Guide Box & Scanning Laser
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp, vertical = 90.dp)
                            .border(2.dp, CamScannerTealAccent.copy(alpha = 0.8f), RoundedCornerShape(12.dp))
                    ) {
                        // Animated Scanning Laser Beam
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .align(Alignment.TopCenter)
                                .padding(top = (laserY.value * 450).dp)
                                .background(CamScannerTealAccent)
                        )

                        // Smart Boundary Auto-Detect hint
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.Black.copy(alpha = 0.65f),
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = CamScannerTealAccent,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Auto Edge Detection: Active",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    // Top Camera Controls Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .padding(top = 40.dp, start = 16.dp, end = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("camera_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Flash mode toggle
                            IconButton(onClick = { flashMode = (flashMode + 1) % 3 }) {
                                Icon(
                                    imageVector = when (flashMode) {
                                        1 -> Icons.Default.FlashOn
                                        2 -> Icons.Default.FlashOff
                                        else -> Icons.Default.FlashAuto
                                    },
                                    contentDescription = "Flash",
                                    tint = if (flashMode == 1) CamScannerGold else Color.White
                                )
                            }

                            // Grid toggle
                            IconButton(onClick = { /* toggle grid guide */ }) {
                                Icon(
                                    imageVector = Icons.Default.GridOn,
                                    contentDescription = "Grid",
                                    tint = Color.White
                                )
                            }
                        }
                    }

                    // Bottom Camera Controls
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .background(Color.Black.copy(alpha = 0.75f))
                            .padding(vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Scan mode selector bar (Docs, ID Card, Bangla OCR, Book)
                        Row(
                            modifier = Modifier
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            listOf("Document", "ID Card", "Bangla OCR", "Book").forEach { mode ->
                                val isSelected = scanMode == mode
                                Text(
                                    text = mode,
                                    color = if (isSelected) CamScannerTealAccent else Color.LightGray,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 13.sp,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { scanMode = mode }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                        .testTag("mode_$mode")
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Capture buttons row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 32.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Gallery import button
                            IconButton(
                                onClick = { photoPickerLauncher.launch("image/*") },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("gallery_picker_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PhotoLibrary,
                                    contentDescription = "Import from Gallery",
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            // Central Shutter Button
                            Surface(
                                shape = CircleShape,
                                color = Color.White,
                                modifier = Modifier
                                    .size(74.dp)
                                    .clickable {
                                        selectedImageRes = if (scanMode == "ID Card") R.drawable.sample_id_card else R.drawable.sample_bangla_doc
                                        pickedImageUri = null
                                        step = ScannerStep.CROP
                                    }
                                    .testTag("camera_shutter_button"),
                                shadowElevation = 6.dp
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(6.dp)
                                        .border(3.dp, CamScannerDeepTeal, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CameraAlt,
                                        contentDescription = "Capture Document",
                                        tint = CamScannerDeepTeal,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }

                            // Batch / Single toggle
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = CamScannerDeepTeal.copy(alpha = 0.5f),
                                modifier = Modifier
                                    .clickable { /* Toggle batch */ }
                                    .padding(4.dp)
                            ) {
                                Text(
                                    text = "Single",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // STEP 2: Edge Detection & Crop Screen
            ScannerStep.CROP -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Top Bar for Crop
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 40.dp, start = 16.dp, end = 16.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = { step = ScannerStep.CAMERA },
                            modifier = Modifier.testTag("crop_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Retake",
                                tint = Color.White
                            )
                        }

                        Text(
                            text = "Edge Detection & Crop",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )

                        // Confirmation Checkmark Button
                        IconButton(
                            onClick = { step = ScannerStep.ENHANCE },
                            modifier = Modifier.testTag("crop_confirm_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Confirm Crop",
                                tint = CamScannerTealAccent,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    // Main Image Crop View with Interactive Overlay
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(16.dp)
                            .background(Color(0xFF1E1E1E), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        // Display captured image with current rotation
                        if (selectedImageRes != null) {
                            Image(
                                painter = painterResource(id = selectedImageRes!!),
                                contentDescription = "Scanned Page",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .rotate(rotationDegrees.toFloat()),
                                contentScale = ContentScale.Fit
                            )
                        } else if (pickedImageUri != null) {
                            AsyncImage(
                                model = pickedImageUri,
                                contentDescription = "Scanned Page",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .rotate(rotationDegrees.toFloat()),
                                contentScale = ContentScale.Fit
                            )
                        }

                        // Interactive Draggable Crop Overlay with 4 Corner Handles
                        InteractiveCropOverlay(
                            cropQuad = cropQuad,
                            onQuadChange = { cropQuad = it }
                        )
                    }

                    // Bottom Editing Toolbar: Rotate, Full Screen, Auto-Crop, Checkmark
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0xFF121414),
                        shadowElevation = 8.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            // Rotate 90° button
                            ToolbarItem(
                                title = "Rotate",
                                icon = Icons.Default.RotateRight,
                                onClick = { rotationDegrees = (rotationDegrees + 90) % 360 },
                                tag = "crop_rotate_button"
                            )

                            // Full Screen button
                            ToolbarItem(
                                title = "Full Screen",
                                icon = Icons.Default.Fullscreen,
                                onClick = {
                                    cropQuad = CropQuad(
                                        topLeft = Offset(0.02f, 0.02f),
                                        topRight = Offset(0.98f, 0.02f),
                                        bottomRight = Offset(0.98f, 0.98f),
                                        bottomLeft = Offset(0.02f, 0.98f)
                                    )
                                },
                                tag = "crop_fullscreen_button"
                            )

                            // Auto-Crop button (Smart boundary snap)
                            ToolbarItem(
                                title = "Auto-Crop",
                                icon = Icons.Default.CropFree,
                                onClick = {
                                    cropQuad = CropQuad(
                                        topLeft = Offset(0.08f, 0.10f),
                                        topRight = Offset(0.92f, 0.10f),
                                        bottomRight = Offset(0.90f, 0.90f),
                                        bottomLeft = Offset(0.10f, 0.90f)
                                    )
                                },
                                tag = "crop_autocrop_button"
                            )

                            // Next / Confirm button
                            ToolbarItem(
                                title = "Next",
                                icon = Icons.Default.Check,
                                onClick = { step = ScannerStep.ENHANCE },
                                highlight = true,
                                tag = "crop_next_button"
                            )
                        }
                    }
                }
            }

            // STEP 3: Enhance Mode & Save Screen (CamScanner signature filters)
            ScannerStep.ENHANCE -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Top Bar for Enhance
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 40.dp, start = 16.dp, end = 16.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = { step = ScannerStep.CROP }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back to Crop",
                                tint = Color.White
                            )
                        }

                        Text(
                            text = "Enhancement & Filter",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )

                        // Save Document button
                        IconButton(
                            onClick = { showSaveDialog = true },
                            modifier = Modifier.testTag("enhance_save_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Save,
                                contentDescription = "Save",
                                tint = CamScannerTealAccent,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }

                    // Enhanced Document Preview
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(16.dp)
                            .background(Color(0xFF222222), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        // Apply filter effect via ColorFilter / ColorMatrix
                        val colorFilter = when (selectedEnhanceMode) {
                            EnhanceMode.BLACK_WHITE -> {
                                val matrix = ColorMatrix().apply {
                                    setToSaturation(0f)
                                    // High contrast
                                    val contrast = 1.6f
                                    val scale = contrast
                                    val translate = (-0.5f * contrast + 0.5f) * 255f
                                    val m = floatArrayOf(
                                        scale, 0f, 0f, 0f, translate,
                                        0f, scale, 0f, 0f, translate,
                                        0f, 0f, scale, 0f, translate,
                                        0f, 0f, 0f, 1f, 0f
                                    )
                                    set(ColorMatrix(m))
                                }
                                ColorFilter.colorMatrix(matrix)
                            }
                            EnhanceMode.GRAYSCALE -> {
                                ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
                            }
                            EnhanceMode.LIGHTEN -> {
                                val matrix = ColorMatrix().apply {
                                    // Slight brightness boost
                                    val m = floatArrayOf(
                                        1.15f, 0f, 0f, 0f, 25f,
                                        0f, 1.15f, 0f, 0f, 25f,
                                        0f, 0f, 1.15f, 0f, 25f,
                                        0f, 0f, 0f, 1f, 0f
                                    )
                                    set(ColorMatrix(m))
                                }
                                ColorFilter.colorMatrix(matrix)
                            }
                            EnhanceMode.MAGIC_COLOR -> {
                                // CamScanner Magic Color: Increased contrast, vibrant saturation, clean paper whites
                                val matrix = ColorMatrix().apply {
                                    setToSaturation(1.3f)
                                }
                                ColorFilter.colorMatrix(matrix)
                            }
                            EnhanceMode.ORIGINAL -> null
                        }

                        if (selectedImageRes != null) {
                            Image(
                                painter = painterResource(id = selectedImageRes!!),
                                contentDescription = "Enhanced Page",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .rotate(rotationDegrees.toFloat()),
                                contentScale = ContentScale.Fit,
                                colorFilter = colorFilter
                            )
                        } else if (pickedImageUri != null) {
                            AsyncImage(
                                model = pickedImageUri,
                                contentDescription = "Enhanced Page",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .rotate(rotationDegrees.toFloat()),
                                contentScale = ContentScale.Fit,
                                colorFilter = colorFilter
                            )
                        }

                        // Watermark preview if active
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = Color.Black.copy(alpha = 0.45f),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "Scanned with Banglivo Scanner",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    // Enhance Mode Selector (Magic Color, B&W, Grayscale, Lighten, Original)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0xFF141818),
                        shadowElevation = 8.dp
                    ) {
                        Column(modifier = Modifier.padding(vertical = 12.dp)) {
                            Text(
                                text = "CamScanner Enhancement Modes:",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                EnhanceMode.values().forEach { mode ->
                                    val isSelected = selectedEnhanceMode == mode
                                    Card(
                                        shape = RoundedCornerShape(10.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isSelected) CamScannerDeepTeal else Color(0xFF242A2A)
                                        ),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { selectedEnhanceMode = mode }
                                            .testTag("enhance_mode_${mode.name.lowercase()}")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = mode.title,
                                                color = Color.White,
                                                fontSize = 12.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                            }

                            // Save & OCR Action Buttons
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Button(
                                    onClick = { showSaveDialog = true },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(46.dp)
                                        .testTag("save_and_finish_button"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = CamScannerDeepTeal
                                    ),
                                    shape = RoundedCornerShape(23.dp)
                                ) {
                                    Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Save Document", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Save Dialog
    if (showSaveDialog) {
        val categoryOptions = DocumentCategory.values().filter { it != DocumentCategory.ALL }
        var selectedCat by remember {
            mutableStateOf(
                if (scanMode == "ID Card") DocumentCategory.ID_CARD
                else if (scanMode == "Bangla OCR") DocumentCategory.BANGLA_OCR
                else DocumentCategory.PDF
            )
        }

        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Save Scanned Document", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(
                        value = documentTitle,
                        onValueChange = { documentTitle = it },
                        label = { Text("Document Title") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_doc_title_field")
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text("Category:", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categoryOptions.forEach { cat ->
                            val isSel = cat == selectedCat
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (isSel) CamScannerDeepTeal else Color.LightGray.copy(alpha = 0.3f),
                                modifier = Modifier
                                    .clickable { selectedCat = cat }
                            ) {
                                Text(
                                    text = cat.displayName,
                                    color = if (isSel) Color.White else Color.Black,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val sampleOcrText = if (selectedCat == DocumentCategory.ID_CARD) {
                            "গণপ্রজাতন্ত্রী বাংলাদেশ সরকার\nজাতীয় পরিচয়পত্র\nনাম: মোহাম্মদ রফিকুল ইসলাম\nপিতা: মোহাম্মদ করিম উদ্দিন\nআইডি নং: 19902692019000123"
                        } else {
                            "বাংলিভো স্ক্যানার - বাংলা টেক্সট রিকগনিশন\nদলিলপত্র ও সার্টিফিকেট ডিজিটালাইজেশন সম্পন্ন।"
                        }

                        val newDoc = ScannedDocument(
                            title = documentTitle.ifBlank { "Scanned Doc" },
                            category = selectedCat,
                            pages = listOf(
                                ScannedPage(
                                    pageNumber = 1,
                                    imageResId = selectedImageRes,
                                    localUri = pickedImageUri?.toString(),
                                    rotationDegrees = rotationDegrees,
                                    enhanceMode = selectedEnhanceMode,
                                    extractedBanglaText = sampleOcrText
                                )
                            ),
                            fileSizeFormatted = "1.5 MB",
                            isSynced = true
                        )

                        DocumentRepository.addDocument(newDoc)
                        showSaveDialog = false
                        onDocumentCreated(newDoc)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CamScannerDeepTeal),
                    modifier = Modifier.testTag("confirm_save_button")
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun ToolbarItem(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    highlight: Boolean = false,
    tag: String = ""
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag(tag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = if (highlight) CamScannerTealAccent else Color.White,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = title,
            color = if (highlight) CamScannerTealAccent else Color.White,
            fontSize = 11.sp,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.Medium
        )
    }
}

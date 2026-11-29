package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import com.example.model.CropQuad
import com.example.ui.theme.CamScannerDeepTeal
import com.example.ui.theme.CamScannerTealAccent

enum class DragHandle {
    NONE, TOP_LEFT, TOP_RIGHT, BOTTOM_RIGHT, BOTTOM_LEFT,
    EDGE_TOP, EDGE_RIGHT, EDGE_BOTTOM, EDGE_LEFT
}

@Composable
fun InteractiveCropOverlay(
    cropQuad: CropQuad,
    onQuadChange: (CropQuad) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeHandle by remember { mutableStateOf(DragHandle.NONE) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("interactive_crop_overlay")
            .pointerInput(cropQuad) {
                detectDragGestures(
                    onDragStart = { touchOffset ->
                        val w = size.width.toFloat()
                        val h = size.height.toFloat()
                        if (w <= 0 || h <= 0) return@detectDragGestures

                        val normX = touchOffset.x / w
                        val normY = touchOffset.y / h
                        val touch = Offset(normX, normY)

                        val threshold = 0.08f

                        // Determine which handle was touched
                        val dTL = (touch - cropQuad.topLeft).getDistance()
                        val dTR = (touch - cropQuad.topRight).getDistance()
                        val dBR = (touch - cropQuad.bottomRight).getDistance()
                        val dBL = (touch - cropQuad.bottomLeft).getDistance()

                        val topMid = (cropQuad.topLeft + cropQuad.topRight) / 2f
                        val rightMid = (cropQuad.topRight + cropQuad.bottomRight) / 2f
                        val bottomMid = (cropQuad.bottomRight + cropQuad.bottomLeft) / 2f
                        val leftMid = (cropQuad.bottomLeft + cropQuad.topLeft) / 2f

                        val dTM = (touch - topMid).getDistance()
                        val dRM = (touch - rightMid).getDistance()
                        val dBM = (touch - bottomMid).getDistance()
                        val dLM = (touch - leftMid).getDistance()

                        activeHandle = when {
                            dTL <= threshold -> DragHandle.TOP_LEFT
                            dTR <= threshold -> DragHandle.TOP_RIGHT
                            dBR <= threshold -> DragHandle.BOTTOM_RIGHT
                            dBL <= threshold -> DragHandle.BOTTOM_LEFT
                            dTM <= threshold -> DragHandle.EDGE_TOP
                            dRM <= threshold -> DragHandle.EDGE_RIGHT
                            dBM <= threshold -> DragHandle.EDGE_BOTTOM
                            dLM <= threshold -> DragHandle.EDGE_LEFT
                            else -> DragHandle.NONE
                        }
                    },
                    onDragEnd = {
                        activeHandle = DragHandle.NONE
                    },
                    onDragCancel = {
                        activeHandle = DragHandle.NONE
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val w = size.width.toFloat()
                        val h = size.height.toFloat()
                        if (w <= 0 || h <= 0) return@detectDragGestures

                        val dx = dragAmount.x / w
                        val dy = dragAmount.y / h

                        val newQuad = when (activeHandle) {
                            DragHandle.TOP_LEFT -> cropQuad.copy(
                                topLeft = Offset(
                                    (cropQuad.topLeft.x + dx).coerceIn(0.02f, cropQuad.topRight.x - 0.05f),
                                    (cropQuad.topLeft.y + dy).coerceIn(0.02f, cropQuad.bottomLeft.y - 0.05f)
                                )
                            )
                            DragHandle.TOP_RIGHT -> cropQuad.copy(
                                topRight = Offset(
                                    (cropQuad.topRight.x + dx).coerceIn(cropQuad.topLeft.x + 0.05f, 0.98f),
                                    (cropQuad.topRight.y + dy).coerceIn(0.02f, cropQuad.bottomRight.y - 0.05f)
                                )
                            )
                            DragHandle.BOTTOM_RIGHT -> cropQuad.copy(
                                bottomRight = Offset(
                                    (cropQuad.bottomRight.x + dx).coerceIn(cropQuad.bottomLeft.x + 0.05f, 0.98f),
                                    (cropQuad.bottomRight.y + dy).coerceIn(cropQuad.topRight.y + 0.05f, 0.98f)
                                )
                            )
                            DragHandle.BOTTOM_LEFT -> cropQuad.copy(
                                bottomLeft = Offset(
                                    (cropQuad.bottomLeft.x + dx).coerceIn(0.02f, cropQuad.bottomRight.x - 0.05f),
                                    (cropQuad.bottomLeft.y + dy).coerceIn(cropQuad.topLeft.y + 0.05f, 0.98f)
                                )
                            )
                            DragHandle.EDGE_TOP -> cropQuad.copy(
                                topLeft = Offset(cropQuad.topLeft.x, (cropQuad.topLeft.y + dy).coerceIn(0.02f, 0.8f)),
                                topRight = Offset(cropQuad.topRight.x, (cropQuad.topRight.y + dy).coerceIn(0.02f, 0.8f))
                            )
                            DragHandle.EDGE_BOTTOM -> cropQuad.copy(
                                bottomLeft = Offset(cropQuad.bottomLeft.x, (cropQuad.bottomLeft.y + dy).coerceIn(0.2f, 0.98f)),
                                bottomRight = Offset(cropQuad.bottomRight.x, (cropQuad.bottomRight.y + dy).coerceIn(0.2f, 0.98f))
                            )
                            DragHandle.EDGE_LEFT -> cropQuad.copy(
                                topLeft = Offset((cropQuad.topLeft.x + dx).coerceIn(0.02f, 0.8f), cropQuad.topLeft.y),
                                bottomLeft = Offset((cropQuad.bottomLeft.x + dx).coerceIn(0.02f, 0.8f), cropQuad.bottomLeft.y)
                            )
                            DragHandle.EDGE_RIGHT -> cropQuad.copy(
                                topRight = Offset((cropQuad.topRight.x + dx).coerceIn(0.2f, 0.98f), cropQuad.topRight.y),
                                bottomRight = Offset((cropQuad.bottomRight.x + dx).coerceIn(0.2f, 0.98f), cropQuad.bottomRight.y)
                            )
                            DragHandle.NONE -> cropQuad
                        }
                        onQuadChange(newQuad)
                    }
                )
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            val tl = Offset(cropQuad.topLeft.x * w, cropQuad.topLeft.y * h)
            val tr = Offset(cropQuad.topRight.x * w, cropQuad.topRight.y * h)
            val br = Offset(cropQuad.bottomRight.x * w, cropQuad.bottomRight.y * h)
            val bl = Offset(cropQuad.bottomLeft.x * w, cropQuad.bottomLeft.y * h)

            // Dim outside area
            val quadPath = Path().apply {
                moveTo(tl.x, tl.y)
                lineTo(tr.x, tr.y)
                lineTo(br.x, br.y)
                lineTo(bl.x, bl.y)
                close()
            }

            // Draw full semi-transparent mask with inverted clip
            // Or draw subtle shading outside
            // Draw quad border
            drawPath(
                path = quadPath,
                color = CamScannerTealAccent,
                style = Stroke(width = 3.5f)
            )

            // Draw Rule-of-thirds grid lines inside quad
            val topMid1 = Offset(tl.x + (tr.x - tl.x) / 3f, tl.y + (tr.y - tl.y) / 3f)
            val topMid2 = Offset(tl.x + 2 * (tr.x - tl.x) / 3f, tl.y + 2 * (tr.y - tl.y) / 3f)
            val botMid1 = Offset(bl.x + (br.x - bl.x) / 3f, bl.y + (br.y - bl.y) / 3f)
            val botMid2 = Offset(bl.x + 2 * (br.x - bl.x) / 3f, bl.y + 2 * (br.y - bl.y) / 3f)

            val leftMid1 = Offset(tl.x + (bl.x - tl.x) / 3f, tl.y + (bl.y - tl.y) / 3f)
            val leftMid2 = Offset(tl.x + 2 * (bl.x - tl.x) / 3f, tl.y + 2 * (bl.y - tl.y) / 3f)
            val rightMid1 = Offset(tr.x + (br.x - tr.x) / 3f, tr.y + (br.y - tr.y) / 3f)
            val rightMid2 = Offset(tr.x + 2 * (br.x - tr.x) / 3f, tr.y + 2 * (br.y - tr.y) / 3f)

            val gridColor = CamScannerTealAccent.copy(alpha = 0.45f)
            val dashStyle = Stroke(
                width = 1.5f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
            )

            drawLine(gridColor, topMid1, botMid1, strokeWidth = 1.5f, pathEffect = dashStyle.pathEffect)
            drawLine(gridColor, topMid2, botMid2, strokeWidth = 1.5f, pathEffect = dashStyle.pathEffect)
            drawLine(gridColor, leftMid1, rightMid1, strokeWidth = 1.5f, pathEffect = dashStyle.pathEffect)
            drawLine(gridColor, leftMid2, rightMid2, strokeWidth = 1.5f, pathEffect = dashStyle.pathEffect)

            // Draw Corner Handles
            drawCornerHandle(tl, activeHandle == DragHandle.TOP_LEFT)
            drawCornerHandle(tr, activeHandle == DragHandle.TOP_RIGHT)
            drawCornerHandle(br, activeHandle == DragHandle.BOTTOM_RIGHT)
            drawCornerHandle(bl, activeHandle == DragHandle.BOTTOM_LEFT)

            // Draw Edge Handles
            drawEdgeHandle((tl + tr) / 2f, activeHandle == DragHandle.EDGE_TOP)
            drawEdgeHandle((tr + br) / 2f, activeHandle == DragHandle.EDGE_RIGHT)
            drawEdgeHandle((br + bl) / 2f, activeHandle == DragHandle.EDGE_BOTTOM)
            drawEdgeHandle((bl + tl) / 2f, activeHandle == DragHandle.EDGE_LEFT)
        }
    }
}

private fun DrawScope.drawCornerHandle(center: Offset, isActive: Boolean) {
    val outerRadius = if (isActive) 24f else 18f
    val innerRadius = if (isActive) 12f else 8f

    // Outer ring with glow
    drawCircle(
        color = if (isActive) CamScannerDeepTeal else CamScannerTealAccent,
        radius = outerRadius,
        center = center
    )
    drawCircle(
        color = Color.White,
        radius = outerRadius - 4f,
        center = center
    )
    drawCircle(
        color = if (isActive) CamScannerDeepTeal else CamScannerTealAccent,
        radius = innerRadius,
        center = center
    )
}

private fun DrawScope.drawEdgeHandle(center: Offset, isActive: Boolean) {
    val radius = if (isActive) 12f else 8f
    drawCircle(
        color = if (isActive) CamScannerDeepTeal else CamScannerTealAccent,
        radius = radius,
        center = center
    )
    drawCircle(
        color = Color.White,
        radius = radius - 3f,
        center = center
    )
}

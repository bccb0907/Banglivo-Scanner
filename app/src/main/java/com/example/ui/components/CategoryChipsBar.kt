package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DocumentCategory
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CamScannerEmerald
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.TextMuted

@Composable
fun CategoryChipsBar(
    selectedCategory: DocumentCategory,
    onCategorySelected: (DocumentCategory) -> Unit,
    categoryCounts: Map<DocumentCategory, Int>,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .horizontalScroll(scrollState)
            .padding(horizontal = 12.dp, vertical = 2.dp)
            .testTag("category_chips_bar"),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DocumentCategory.values().forEach { category ->
            val isSelected = category == selectedCategory
            val count = categoryCounts[category] ?: 0

            val labelText = if (category == DocumentCategory.ALL || category == DocumentCategory.ID_CARD || category == DocumentCategory.PDF) {
                "${category.displayName} ($count)"
            } else {
                category.displayName
            }

            FilterChip(
                selected = isSelected,
                onClick = { onCategorySelected(category) },
                shape = RoundedCornerShape(20.dp),
                label = {
                    Text(
                        text = labelText,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = CamScannerEmerald,
                    selectedLabelColor = Color.White,
                    containerColor = DarkSurface,
                    labelColor = TextMuted
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = BorderSubtle,
                    selectedBorderColor = CamScannerEmerald
                ),
                modifier = Modifier.testTag("chip_${category.name.lowercase()}")
            )
        }
    }
}

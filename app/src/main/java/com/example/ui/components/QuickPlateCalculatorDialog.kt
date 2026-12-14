package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.screens.PlateCount
import com.example.ui.screens.VisualBarbell
import com.example.ui.theme.PlateTokens
import com.example.ui.theme.SpaceGrotesk
import com.example.ui.theme.TelemetryNumeralStyle
import kotlin.math.max

/**
 * Quick Plate Calculator Dialog accessible during active workout sessions.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuickPlateCalculatorDialog(
    initialWeight: Float,
    exerciseName: String = "Barbell Exercise",
    onApplyWeight: ((Float) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    var barWeight by remember { mutableDoubleStateOf(45.0) }
    var currentWeightText by remember { mutableStateOf(if (initialWeight > 0f) "${initialWeight.toInt()}" else "135") }
    val totalWeight = currentWeightText.toDoubleOrNull() ?: 135.0

    val availablePlates = remember {
        listOf(
            Triple(45.0, "45 lbs", PlateTokens.PlateRed),
            Triple(35.0, "35 lbs", PlateTokens.PlateYellow),
            Triple(25.0, "25 lbs", PlateTokens.PlateGreen),
            Triple(10.0, "10 lbs", PlateTokens.PlateBlue),
            Triple(5.0, "5 lbs", PlateTokens.PlatePurple),
            Triple(2.5, "2.5 lbs", PlateTokens.PlateGray),
            Triple(1.25, "1.25 lbs", PlateTokens.PlateDarkGray)
        )
    }

    val netWeight = max(0.0, totalWeight - barWeight)
    val weightPerSide = netWeight / 2.0

    val plateBreakdown = remember(weightPerSide) {
        val result = mutableListOf<PlateCount>()
        var remaining = weightPerSide
        for ((plateWeight, _, color) in availablePlates) {
            val count = (remaining / plateWeight).toInt()
            if (count > 0) {
                result.add(PlateCount(plateWeight, count, color))
                remaining -= count * plateWeight
                remaining = (remaining * 100).toInt() / 100.0
            }
        }
        result
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("quick_plate_calculator_dialog"),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.FitnessCenter,
                                contentDescription = "Barbell Plate Calc",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Plate Calculator",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = exerciseName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close Plate Calculator",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Total Weight Adjuster Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "TOTAL TARGET WEIGHT",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            IconButton(
                                onClick = {
                                    val current = currentWeightText.toDoubleOrNull() ?: 135.0
                                    val next = max(barWeight, current - 5.0)
                                    currentWeightText = if (next % 1.0 == 0.0) "${next.toInt()}" else "$next"
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(MaterialTheme.colorScheme.surface, CircleShape)
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Minus 5 lbs", tint = MaterialTheme.colorScheme.primary)
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Text(
                                text = "${currentWeightText.ifBlank { "0" }} lbs",
                                style = TelemetryNumeralStyle.copy(
                                    fontSize = 32.sp,
                                    lineHeight = 36.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            IconButton(
                                onClick = {
                                    val current = currentWeightText.toDoubleOrNull() ?: 135.0
                                    val next = current + 5.0
                                    currentWeightText = if (next % 1.0 == 0.0) "${next.toInt()}" else "$next"
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(MaterialTheme.colorScheme.surface, CircleShape)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Plus 5 lbs", tint = MaterialTheme.colorScheme.primary)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Quick Steppers
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(-25, -10, +10, +25).forEach { delta ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clickable {
                                            val current = currentWeightText.toDoubleOrNull() ?: 135.0
                                            val next = max(barWeight, current + delta)
                                            currentWeightText = if (next % 1.0 == 0.0) "${next.toInt()}" else "$next"
                                        }
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 12.dp)
                                    ) {
                                        Text(
                                            text = if (delta > 0) "+$delta lbs" else "$delta lbs",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Barbell Selection Chips
                Text(
                    text = "Select Barbell / Equipment Tare:",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val bars = listOf(
                        45.0 to "45 lb Olympic Bar",
                        33.0 to "33 lb Bar",
                        25.0 to "25 lb EZ/Short",
                        15.0 to "15 lb Light Bar"
                    )
                    bars.forEach { (weight, label) ->
                        val isSelected = barWeight == weight
                        VitalFilterChip(
                            selected = isSelected,
                            onClick = { barWeight = weight },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Visual Barbell Graphic
                VisualBarbell(
                    plateBreakdown = plateBreakdown,
                    barWeightLbs = barWeight,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Plates Breakdown Summary
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Load Needed Each Side",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${if (weightPerSide % 1.0 == 0.0) weightPerSide.toInt() else weightPerSide} lbs",
                                style = TelemetryNumeralStyle.copy(
                                    fontSize = 18.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                        Spacer(modifier = Modifier.height(8.dp))

                        if (plateBreakdown.isEmpty()) {
                            Text(
                                text = if (totalWeight <= barWeight) "Bar weight only (No plates needed)" else "No standard plates fit this weight",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            CustomFlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalSpacing = 8.dp,
                                verticalSpacing = 6.dp
                            ) {
                                plateBreakdown.forEach { p ->
                                    val isLightBadge = p.color == PlateTokens.PlateYellow || p.plateWeight == 35.0
                                    val plateLabel = if (p.plateWeight % 1.0 == 0.0) "${p.plateWeight.toInt()}" else "${p.plateWeight}"
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isLightBadge) p.color.copy(alpha = 0.28f) else p.color.copy(alpha = 0.18f),
                                        border = BorderStroke(1.dp, if (isLightBadge) Color(0xFFF57F17) else p.color.copy(alpha = 0.6f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(12.dp)
                                                    .clip(CircleShape)
                                                    .background(p.color)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "${p.count} × $plateLabel lb",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (onApplyWeight != null) {
                Button(
                    onClick = {
                        onApplyWeight(totalWeight.toFloat())
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Apply to Set", fontWeight = FontWeight.Bold)
                }
            } else {
                Button(onClick = onDismiss) {
                    Text("Done", fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Close")
            }
        },
        shape = RoundedCornerShape(20.dp)
    )
}

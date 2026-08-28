package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.components.VisualMapCanvas
import com.example.ui.theme.*

@Composable
fun KeyMappingEditorScreen(
    activeProfile: GameProfile?,
    selectedMapping: KeyMapping?,
    onSelectMapping: (KeyMapping) -> Unit,
    onUpdatePosition: (String, Float, Float) -> Unit,
    onUpdateMapping: (KeyMapping) -> Unit,
    onAddNewMapping: (Float, Float) -> Unit,
    onDeleteMapping: (String) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var editNameDialog by remember { mutableStateOf(false) }

    if (activeProfile == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Pilih profil game terlebih dahulu", color = TextSecondary)
        }
        return
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 10.dp, bottom = 90.dp)
    ) {
        // Top Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(CyberSurface)
                            .border(1.dp, CyberBorder, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = CyberCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "VISUAL KEYMAPPER",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            ),
                            color = TextPrimary
                        )
                        Text(
                            text = activeProfile.gameName,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = CyberCyan
                        )
                    }
                }

                Button(
                    onClick = { onAddNewMapping(0.5f, 0.5f) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberCyan,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("add_key_header_btn")
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Tambah Tombol", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Interactive Visual Map Canvas
        item {
            VisualMapCanvas(
                mappings = activeProfile.keyMappings,
                selectedMappingId = selectedMapping?.id,
                onSelectMapping = onSelectMapping,
                onUpdateMappingPosition = onUpdatePosition,
                onAddNewMappingAt = onAddNewMapping
            )
        }

        // Selected Mapping Inspector / Property Sheet
        if (selectedMapping != null) {
            item {
                KeyMappingInspectorCard(
                    mapping = selectedMapping,
                    onUpdate = onUpdateMapping,
                    onDelete = { onDeleteMapping(selectedMapping.id) }
                )
            }
        } else {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CyberSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, CyberBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.TouchApp,
                            contentDescription = null,
                            tint = CyberCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Sentuh salah satu tombol di atas atau klik '+ Tambah Tombol' untuk mengonfigurasi pemetaan.",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        // List of all mapped keys in this profile
        item {
            Text(
                text = "DAFTAR TOMBOL TERPETAKAN (${activeProfile.keyMappings.size})",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                ),
                color = CyberCyan
            )
        }

        items(activeProfile.keyMappings, key = { it.id }) { mapping ->
            val isSelected = mapping.id == selectedMapping?.id
            Surface(
                onClick = { onSelectMapping(mapping) },
                shape = RoundedCornerShape(10.dp),
                color = if (isSelected) CyberSurfaceVariant else CyberSurface,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (isSelected) CyberCyan else CyberBorder
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = CyberCyan.copy(alpha = 0.2f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, CyberCyan)
                        ) {
                            Text(
                                text = mapping.button.codeName,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 10.sp
                                ),
                                color = CyberCyan,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        Column {
                            Text(
                                text = mapping.actionName,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                ),
                                color = TextPrimary
                            )
                            Text(
                                text = "${mapping.actionType.label} • X: ${(mapping.normalizedX * 100).toInt()}%, Y: ${(mapping.normalizedY * 100).toInt()}%",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                                color = TextSecondary
                            )
                        }
                    }

                    IconButton(
                        onClick = { onDeleteMapping(mapping.id) },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Delete",
                            tint = NeonCrimson.copy(alpha = 0.8f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KeyMappingInspectorCard(
    mapping: KeyMapping,
    onUpdate: (KeyMapping) -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CyberSurface),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, CyberCyan.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "KONFIGURASI TOMBOL [${mapping.button.displayName}]",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    ),
                    color = CyberCyan
                )

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Hapus",
                        tint = NeonCrimson,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Gamepad Button Selection Chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Pilih Tombol Gamepad:",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(GamepadButton.values()) { btn ->
                        val isSel = mapping.button == btn
                        Surface(
                            onClick = { onUpdate(mapping.copy(button = btn, actionName = "Action ${btn.codeName}")) },
                            shape = RoundedCornerShape(6.dp),
                            color = if (isSel) CyberCyan else CyberSurfaceVariant,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSel) CyberCyan else CyberBorder
                            )
                        ) {
                            Text(
                                text = btn.codeName,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                ),
                                color = if (isSel) Color.Black else TextPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Action Type Selection
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Tipe Aksi Layar:",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(ActionType.SINGLE_TAP, ActionType.RAPID_FIRE, ActionType.ANALOG_JOYSTICK, ActionType.SWIPE_CAMERA).forEach { type ->
                        val isSel = mapping.actionType == type
                        Surface(
                            onClick = { onUpdate(mapping.copy(actionType = type)) },
                            shape = RoundedCornerShape(6.dp),
                            color = if (isSel) ElectricPurple else CyberSurfaceVariant,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSel) ElectricPurple else CyberBorder
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = type.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.sp
                                    ),
                                    color = if (isSel) Color.White else TextPrimary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Rapid Fire Turbo Slider (if Rapid Fire selected)
            if (mapping.actionType == ActionType.RAPID_FIRE) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Kecepatan Turbo (CPS)", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text(text = "${mapping.rapidFireCps} Klik/Detik", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = NeonAmber)
                    }
                    Slider(
                        value = mapping.rapidFireCps.toFloat(),
                        onValueChange = { onUpdate(mapping.copy(rapidFireCps = it.toInt())) },
                        valueRange = 5f..30f,
                        steps = 25,
                        colors = SliderDefaults.colors(thumbColor = NeonAmber, activeTrackColor = NeonAmber)
                    )
                }
            }

            // Joystick Deadzone / Sensitivity (if Joystick selected)
            if (mapping.actionType == ActionType.ANALOG_JOYSTICK || mapping.actionType == ActionType.SWIPE_CAMERA) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Deadzone Inner Circle", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text(text = "${mapping.deadzonePercent.toInt()}%", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CyberCyan)
                    }
                    Slider(
                        value = mapping.deadzonePercent,
                        onValueChange = { onUpdate(mapping.copy(deadzonePercent = it)) },
                        valueRange = 2f..30f,
                        colors = SliderDefaults.colors(thumbColor = CyberCyan, activeTrackColor = CyberCyan)
                    )
                }
            }

            // Touch Radius Slider
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Ukuran Radius Sentuh", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Text(text = "${mapping.radiusDp.toInt()} dp", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                }
                Slider(
                    value = mapping.radiusDp,
                    onValueChange = { onUpdate(mapping.copy(radiusDp = it)) },
                    valueRange = 24f..80f,
                    colors = SliderDefaults.colors(thumbColor = CyberCyan, activeTrackColor = CyberCyan)
                )
            }
        }
    }
}

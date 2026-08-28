package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import com.example.data.model.AntiRecoilConfig
import com.example.data.model.GameProfile
import com.example.data.model.WeaponRecoilPreset
import com.example.ui.components.RecoilSimulator
import com.example.ui.theme.*

@Composable
fun RecoilTuningScreen(
    activeProfile: GameProfile?,
    onUpdateConfig: (AntiRecoilConfig) -> Unit,
    onApplyWeaponPreset: (WeaponRecoilPreset) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (activeProfile == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Pilih profil game terlebih dahulu", color = TextSecondary)
        }
        return
    }

    val config = activeProfile.antiRecoilConfig

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 10.dp, bottom = 90.dp)
    ) {
        // Header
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
                            tint = NeonGreen,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "LESS RECOIL ENGINE",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            ),
                            color = TextPrimary
                        )
                        Text(
                            text = "Anti-Recoil Pull-down & Gyro Balancing",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = NeonGreen
                        )
                    }
                }

                // Master Toggle Switch
                Switch(
                    checked = config.enabled,
                    onCheckedChange = { onUpdateConfig(config.copy(enabled = it)) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.Black,
                        checkedTrackColor = NeonGreen,
                        uncheckedTrackColor = CyberSurfaceVariant
                    ),
                    modifier = Modifier.testTag("recoil_master_switch")
                )
            }
        }

        // Live Firing Range Simulator
        item {
            RecoilSimulator(config = config)
        }

        // Weapon Presets Carousel
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "PRESET KALIBRASI SENJATA",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    ),
                    color = CyberCyan
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(config.presets) { preset ->
                        val isSelected = config.selectedWeapon == preset.weaponName
                        Surface(
                            onClick = { onApplyWeaponPreset(preset) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) NeonGreen.copy(alpha = 0.15f) else CyberSurface,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSelected) NeonGreen else CyberBorder
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Shield,
                                        contentDescription = null,
                                        tint = if (isSelected) NeonGreen else TextSecondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = preset.weaponName,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        ),
                                        color = if (isSelected) NeonGreen else TextPrimary
                                    )
                                }
                                Text(
                                    text = "Pull: ${preset.verticalPullSpeed} px/tick • Delay: ${preset.startDelayMs}ms",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.sp),
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Fine Tuning Sliders Card
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CyberSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, CyberBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "PARAMETER PENGATURAN HALUS (FINE TUNING)",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = NeonGreen
                    )

                    // Vertical Pull Down Intensity
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Kekuatan Tarikan Vertikal (Vertical Pull-down)",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                            Text(
                                text = "${config.verticalIntensity.toInt()} px/tick",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = NeonGreen
                            )
                        }
                        Slider(
                            value = config.verticalIntensity,
                            onValueChange = { onUpdateConfig(config.copy(verticalIntensity = it)) },
                            valueRange = 0f..40f,
                            colors = SliderDefaults.colors(
                                thumbColor = NeonGreen,
                                activeTrackColor = NeonGreen
                            )
                        )
                    }

                    // Initial Burst Compensation
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Kompensasi Hentakan Awal (Burst Kick Dampener)",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                            Text(
                                text = "+${config.initialBurstCompensation.toInt()} px",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = CyberCyan
                            )
                        }
                        Slider(
                            value = config.initialBurstCompensation,
                            onValueChange = { onUpdateConfig(config.copy(initialBurstCompensation = it)) },
                            valueRange = 0f..30f,
                            colors = SliderDefaults.colors(
                                thumbColor = CyberCyan,
                                activeTrackColor = CyberCyan
                            )
                        )
                    }

                    // Horizontal Correction Balance
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Koreksi Drift Horisontal (Left / Right)",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                            Text(
                                text = "${if (config.horizontalCorrection > 0) "+" else ""}${config.horizontalCorrection.toInt()} px",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = TextSecondary
                            )
                        }
                        Slider(
                            value = config.horizontalCorrection,
                            onValueChange = { onUpdateConfig(config.copy(horizontalCorrection = it)) },
                            valueRange = -15f..15f,
                            colors = SliderDefaults.colors(
                                thumbColor = TextPrimary,
                                activeTrackColor = TextPrimary
                            )
                        )
                    }

                    // Delay before recoil starts
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Jeda Waktu Mulai (Start Delay)",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                            Text(
                                text = "${config.delayMs} ms",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = NeonAmber
                            )
                        }
                        Slider(
                            value = config.delayMs.toFloat(),
                            onValueChange = { onUpdateConfig(config.copy(delayMs = it.toLong())) },
                            valueRange = 0f..150f,
                            steps = 15,
                            colors = SliderDefaults.colors(
                                thumbColor = NeonAmber,
                                activeTrackColor = NeonAmber
                            )
                        )
                    }

                    Divider(color = CyberBorder)

                    // Gyro Assist Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Smart Gyroscope Assist",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Text(
                                text = "Menggunakan sensor gyro HP untuk menstabilkan recoil",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                                color = TextSecondary
                            )
                        }
                        Switch(
                            checked = config.gyroAssistEnabled,
                            onCheckedChange = { onUpdateConfig(config.copy(gyroAssistEnabled = it)) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.Black,
                                checkedTrackColor = CyberCyan
                            )
                        )
                    }
                }
            }
        }
    }
}

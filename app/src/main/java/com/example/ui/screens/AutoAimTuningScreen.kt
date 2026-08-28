package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.data.model.AimAssistMode
import com.example.data.model.AutoAimConfig
import com.example.data.model.GameProfile
import com.example.ui.components.AutoAimVisualizer
import com.example.ui.theme.*

@Composable
fun AutoAimTuningScreen(
    activeProfile: GameProfile?,
    onUpdateConfig: (AutoAimConfig) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (activeProfile == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Pilih profil game terlebih dahulu", color = TextSecondary)
        }
        return
    }

    val config = activeProfile.autoAimConfig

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
                            tint = CyberCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "SMART AUTO AIM ASSIST",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            ),
                            color = TextPrimary
                        )
                        Text(
                            text = "Dynamic Sticky Crosshair & Target Magnetism",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = CyberCyan
                        )
                    }
                }

                // Master Toggle Switch
                Switch(
                    checked = config.enabled,
                    onCheckedChange = { onUpdateConfig(config.copy(enabled = it)) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.Black,
                        checkedTrackColor = CyberCyan,
                        uncheckedTrackColor = CyberSurfaceVariant
                    ),
                    modifier = Modifier.testTag("autoaim_master_switch")
                )
            }
        }

        // Live Aim Visualizer Target Radar
        item {
            AutoAimVisualizer(config = config)
        }

        // Assist Mode Selection
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "MODE AIM ASSIST:",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    ),
                    color = CyberCyan
                )

                AimAssistMode.values().forEach { mode ->
                    val isSel = config.mode == mode
                    Surface(
                        onClick = { onUpdateConfig(config.copy(mode = mode)) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSel) CyberCyan.copy(alpha = 0.15f) else CyberSurface,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isSel) CyberCyan else CyberBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            RadioButton(
                                selected = isSel,
                                onClick = { onUpdateConfig(config.copy(mode = mode)) },
                                colors = RadioButtonDefaults.colors(selectedColor = CyberCyan)
                            )
                            Column {
                                Text(
                                    text = mode.displayName,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = if (isSel) CyberCyan else TextPrimary
                                )
                                Text(
                                    text = when (mode) {
                                        AimAssistMode.STICKY_FRICTION -> "Memperlambat pergerakan crosshair saat melintasi musuh untuk akurasi micro-aim."
                                        AimAssistMode.MAGNETIC_PULL -> "Menarik crosshair otomatis ke arah hitbox tengah musuh dalam radius FOV."
                                        AimAssistMode.ADS_STABILIZER -> "Stabilisasi presisi ekstra saat tombol bidik (L2 ADS) ditekan."
                                        AimAssistMode.DYNAMIC_HEAD_TRACKER -> "Kompensasi sudut otomatis mengarah ke bagian kepala (Headshot priority)."
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Sliders Card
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
                        text = "PARAMETER RADIUS & KEKUATAN",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = CyberCyan
                    )

                    // FOV Radius Angle
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Radius Kerucut Pandang (FOV Assist Angle)",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                            Text(
                                text = "${config.fovRadiusDegree.toInt()}°",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = CyberCyan
                            )
                        }
                        Slider(
                            value = config.fovRadiusDegree,
                            onValueChange = { onUpdateConfig(config.copy(fovRadiusDegree = it)) },
                            valueRange = 10f..80f,
                            colors = SliderDefaults.colors(
                                thumbColor = CyberCyan,
                                activeTrackColor = CyberCyan
                            )
                        )
                    }

                    // Friction Strength
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Kekuatan Sticky Friction (Perlambatan Bidik)",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                            Text(
                                text = "${config.frictionStrength.toInt()}%",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = NeonGreen
                            )
                        }
                        Slider(
                            value = config.frictionStrength,
                            onValueChange = { onUpdateConfig(config.copy(frictionStrength = it)) },
                            valueRange = 10f..90f,
                            colors = SliderDefaults.colors(
                                thumbColor = NeonGreen,
                                activeTrackColor = NeonGreen
                            )
                        )
                    }

                    // Smoothness
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Kehalusan Gerakan (Aim Smoothness)",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                            Text(
                                text = "${config.aimSmoothnessPercent.toInt()}%",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = ElectricPurple
                            )
                        }
                        Slider(
                            value = config.aimSmoothnessPercent,
                            onValueChange = { onUpdateConfig(config.copy(aimSmoothnessPercent = it)) },
                            valueRange = 20f..100f,
                            colors = SliderDefaults.colors(
                                thumbColor = ElectricPurple,
                                activeTrackColor = ElectricPurple
                            )
                        )
                    }

                    Divider(color = CyberBorder)

                    // Trigger Conditions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Hanya Aktif Saat ADS Scope (L2)",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Text(
                                text = "Mencegah perlambatan kamera saat berlari bebas",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                                color = TextSecondary
                            )
                        }
                        Switch(
                            checked = config.triggerOnAdsOnly,
                            onCheckedChange = { onUpdateConfig(config.copy(triggerOnAdsOnly = it)) },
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

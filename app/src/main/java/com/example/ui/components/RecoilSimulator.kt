package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AntiRecoilConfig
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.random.Random

data class BulletImpact(
    val offset: Offset,
    val timestamp: Long = System.currentTimeMillis()
)

@Composable
fun RecoilSimulator(
    config: AntiRecoilConfig,
    isFiringExternal: Boolean = false,
    modifier: Modifier = Modifier
) {
    var isHoldingFire by remember { mutableStateOf(false) }
    var crosshairOffset by remember { mutableStateOf(Offset.Zero) }
    var bulletImpacts by remember { mutableStateOf(listOf<BulletImpact>()) }
    var shotsFired by remember { mutableStateOf(0) }
    var totalPulldownPx by remember { mutableStateOf(0f) }

    val activeFiring = isHoldingFire || isFiringExternal

    // Recoil spray simulation loop
    LaunchedEffect(activeFiring, config) {
        if (activeFiring) {
            var fireTick = 0
            while (true) {
                fireTick++
                shotsFired++

                // Natural upward recoil force
                val baseRecoilUp = Random.nextFloat() * 7f + 5f
                val naturalDriftX = (Random.nextFloat() - 0.48f) * 4f

                // Anti-recoil compensation
                val compensationY = if (config.enabled) {
                    val burstBonus = if (fireTick < 5) config.initialBurstCompensation * 0.4f else 0f
                    (config.verticalIntensity * 0.7f + burstBonus)
                } else 0f

                val compensationX = if (config.enabled) {
                    config.horizontalCorrection * 0.5f
                } else 0f

                // Net offset
                val netDy = -baseRecoilUp + compensationY
                val netDx = naturalDriftX - compensationX

                totalPulldownPx += compensationY

                crosshairOffset = Offset(
                    x = (crosshairOffset.x + netDx).coerceIn(-120f, 120f),
                    y = (crosshairOffset.y + netDy).coerceIn(-140f, 80f)
                )

                // Add bullet impact relative to center
                val newImpact = BulletImpact(
                    Offset(crosshairOffset.x + (Random.nextFloat() - 0.5f) * 6f, crosshairOffset.y + (Random.nextFloat() - 0.5f) * 6f)
                )
                bulletImpacts = (bulletImpacts + newImpact).takeLast(30)

                delay(65L) // ~900 RPM
            }
        } else {
            // Decay back to center
            while (crosshairOffset != Offset.Zero) {
                crosshairOffset = Offset(
                    x = crosshairOffset.x * 0.8f,
                    y = crosshairOffset.y * 0.8f
                )
                if (Math.abs(crosshairOffset.x) < 1f && Math.abs(crosshairOffset.y) < 1f) {
                    crosshairOffset = Offset.Zero
                }
                delay(30L)
            }
        }
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CyberSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, CyberBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.GpsFixed,
                        contentDescription = null,
                        tint = if (config.enabled) NeonGreen else NeonAmber,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "LIVE FIRING RANGE SIMULATOR",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = TextPrimary
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (config.enabled) NeonGreen.copy(alpha = 0.2f) else CyberSurfaceVariant,
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (config.enabled) NeonGreen else CyberBorder)
                ) {
                    Text(
                        text = if (config.enabled) "ANTI-RECOIL ACTIVE" else "RECOIL NATURAL",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp
                        ),
                        color = if (config.enabled) NeonGreen else TextSecondary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            // Target Canvas Range
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF060910))
                    .border(1.dp, CyberBorder, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f

                    // Target rings (Escalating concentric rings)
                    drawCircle(color = Color(0xFF1E293B), radius = 80f, center = Offset(cx, cy))
                    drawCircle(color = Color(0xFF334155), radius = 55f, center = Offset(cx, cy))
                    drawCircle(color = Color(0xFF475569), radius = 30f, center = Offset(cx, cy))
                    drawCircle(color = NeonCrimson, radius = 10f, center = Offset(cx, cy))

                    // Draw bullet impacts
                    bulletImpacts.forEach { impact ->
                        val impactCenter = Offset(cx + impact.offset.x, cy + impact.offset.y)
                        drawCircle(
                            color = NeonAmber.copy(alpha = 0.85f),
                            radius = 3.5f,
                            center = impactCenter
                        )
                    }

                    // Draw Active Reticle / Crosshair
                    val reticleCenter = Offset(cx + crosshairOffset.x, cy + crosshairOffset.y)
                    drawCircle(
                        color = if (config.enabled) CyberCyan else NeonAmber,
                        radius = 16f,
                        center = reticleCenter,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f)
                    )
                    drawLine(
                        color = CyberCyan,
                        start = Offset(reticleCenter.x - 22, reticleCenter.y),
                        end = Offset(reticleCenter.x - 8, reticleCenter.y),
                        strokeWidth = 2f
                    )
                    drawLine(
                        color = CyberCyan,
                        start = Offset(reticleCenter.x + 8, reticleCenter.y),
                        end = Offset(reticleCenter.x + 22, reticleCenter.y),
                        strokeWidth = 2f
                    )
                    drawLine(
                        color = CyberCyan,
                        start = Offset(reticleCenter.x, reticleCenter.y - 22),
                        end = Offset(reticleCenter.x, reticleCenter.y - 8),
                        strokeWidth = 2f
                    )
                    drawLine(
                        color = CyberCyan,
                        start = Offset(reticleCenter.x, reticleCenter.y + 8),
                        end = Offset(reticleCenter.x, reticleCenter.y + 22),
                        strokeWidth = 2f
                    )
                }

                // Range overlay labels
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = CyberSurface.copy(alpha = 0.8f),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "Shots: $shotsFired",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = TextPrimary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Surface(
                        color = CyberSurface.copy(alpha = 0.8f),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "Stability: ${if (config.enabled) "94.8%" else "41.2%"}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (config.enabled) NeonGreen else NeonCrimson,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                // Reset Button
                IconButton(
                    onClick = {
                        bulletImpacts = emptyList()
                        shotsFired = 0
                        totalPulldownPx = 0f
                        crosshairOffset = Offset.Zero
                    },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Clear Targets",
                        tint = TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Interactive Trigger Hold Button
            Button(
                onClick = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onPress = {
                                isHoldingFire = true
                                tryAwaitRelease()
                                isHoldingFire = false
                            }
                        )
                    }
                    .testTag("simulator_fire_trigger_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (activeFiring) NeonCrimson else CyberCyan,
                    contentColor = Color.Black
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalFireDepartment,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = if (activeFiring) "HOLDING FIRE (TESTING SPRAY...)" else "TEKAN & TAHAN UNTUK UJI RECOIL (R2)",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                    )
                }
            }
        }
    }
}

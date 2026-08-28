package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AimAssistMode
import com.example.data.model.AutoAimConfig
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun AutoAimVisualizer(
    config: AutoAimConfig,
    modifier: Modifier = Modifier
) {
    var userCrosshairPos by remember { mutableStateOf(Offset(180f, 150f)) }
    var targetDummyPos by remember { mutableStateOf(Offset(260f, 130f)) }
    var targetVelocityX by remember { mutableStateOf(2.5f) }
    var isTargetLocked by remember { mutableStateOf(false) }
    var frictionSlowdownActive by remember { mutableStateOf(false) }

    // Patrol loop for target dummy
    LaunchedEffect(Unit) {
        while (true) {
            targetDummyPos = Offset(
                x = targetDummyPos.x + targetVelocityX,
                y = 120f + (Math.sin(System.currentTimeMillis() / 400.0) * 30f).toFloat()
            )
            if (targetDummyPos.x > 320f) {
                targetVelocityX = -2.5f
            } else if (targetDummyPos.x < 80f) {
                targetVelocityX = 2.5f
            }
            delay(25L)
        }
    }

    // Auto aim physics calculation
    LaunchedEffect(userCrosshairPos, targetDummyPos, config) {
        val dx = targetDummyPos.x - userCrosshairPos.x
        val dy = targetDummyPos.y - userCrosshairPos.y
        val distance = Math.hypot(dx.toDouble(), dy.toDouble()).toFloat()

        val fovRadiusPx = config.fovRadiusDegree * 2.8f
        val inFov = distance < fovRadiusPx

        if (config.enabled && inFov) {
            frictionSlowdownActive = true
            if (distance < 50f || config.mode == AimAssistMode.MAGNETIC_PULL) {
                isTargetLocked = true
                // Magnetic snap pull
                val pullSpeed = (config.aimSmoothnessPercent / 100f) * 0.4f
                userCrosshairPos = Offset(
                    x = userCrosshairPos.x + dx * pullSpeed,
                    y = userCrosshairPos.y + dy * pullSpeed
                )
            } else {
                isTargetLocked = false
            }
        } else {
            frictionSlowdownActive = false
            isTargetLocked = false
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
                        imageVector = Icons.Default.CenterFocusStrong,
                        contentDescription = null,
                        tint = if (isTargetLocked) NeonGreen else CyberCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "SMART AIM ASSIST TRACKER",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = TextPrimary
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (isTargetLocked) NeonGreen.copy(alpha = 0.2f) else if (frictionSlowdownActive) CyberCyan.copy(alpha = 0.2f) else CyberSurfaceVariant,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isTargetLocked) NeonGreen else if (frictionSlowdownActive) CyberCyan else CyberBorder
                    )
                ) {
                    Text(
                        text = if (isTargetLocked) "TARGET LOCKED" else if (frictionSlowdownActive) "STICKY FRICTION" else "SEARCHING",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp
                        ),
                        color = if (isTargetLocked) NeonGreen else if (frictionSlowdownActive) CyberCyan else TextSecondary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            // Radar Simulation Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF070B13))
                    .border(1.dp, CyberBorder, RoundedCornerShape(12.dp))
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            val dampening = if (config.enabled && frictionSlowdownActive) {
                                (100f - config.frictionStrength) / 100f
                            } else 1.0f

                            userCrosshairPos = Offset(
                                x = (userCrosshairPos.x + dragAmount.x * dampening).coerceIn(20f, 360f),
                                y = (userCrosshairPos.y + dragAmount.y * dampening).coerceIn(20f, 180f)
                            )
                        }
                    }
                    .testTag("auto_aim_canvas")
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val fovRadiusPx = config.fovRadiusDegree * 2.8f

                    // Grid / scan lines
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 8f), 0f)
                    drawCircle(
                        color = CyberCyan.copy(alpha = 0.15f),
                        radius = fovRadiusPx,
                        center = userCrosshairPos,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(
                            width = 1.5f,
                            pathEffect = dashEffect
                        )
                    )

                    // Target Enemy Dummy
                    drawCircle(
                        color = NeonCrimson.copy(alpha = 0.35f),
                        radius = 24f,
                        center = targetDummyPos
                    )
                    drawCircle(
                        color = NeonCrimson,
                        radius = 12f,
                        center = targetDummyPos
                    )
                    // Headshot anchor
                    drawCircle(
                        color = Color.Yellow,
                        radius = 4f,
                        center = Offset(targetDummyPos.x, targetDummyPos.y - 12)
                    )

                    // Target Lock Ray Line
                    if (isTargetLocked || frictionSlowdownActive) {
                        drawLine(
                            color = if (isTargetLocked) NeonGreen else CyberCyan,
                            start = userCrosshairPos,
                            end = targetDummyPos,
                            strokeWidth = 2f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                        )
                    }

                    // User Reticle
                    val reticleColor = if (isTargetLocked) NeonGreen else CyberCyan
                    drawCircle(
                        color = reticleColor,
                        radius = 18f,
                        center = userCrosshairPos,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f)
                    )
                    drawLine(
                        color = reticleColor,
                        start = Offset(userCrosshairPos.x - 24, userCrosshairPos.y),
                        end = Offset(userCrosshairPos.x + 24, userCrosshairPos.y),
                        strokeWidth = 1.5f
                    )
                    drawLine(
                        color = reticleColor,
                        start = Offset(userCrosshairPos.x, userCrosshairPos.y - 24),
                        end = Offset(userCrosshairPos.x, userCrosshairPos.y + 24),
                        strokeWidth = 1.5f
                    )
                }

                // Help banner
                Surface(
                    color = CyberSurface.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 6.dp)
                ) {
                    Text(
                        text = "Geser jari di atas layar untuk menguji Sticky Friction & Snap",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                        color = TextSecondary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // Metrics readout
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Text(
                    text = "Mode: ${config.mode.displayName}",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                    color = CyberCyan
                )
                Text(
                    text = "FOV Cone: ${config.fovRadiusDegree.toInt()}°",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                    color = NeonGreen
                )
                Text(
                    text = "Friction: ${config.frictionStrength.toInt()}%",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                    color = ElectricPurple
                )
            }
        }
    }
}

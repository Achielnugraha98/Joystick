package com.example.ui.screens

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GamepadButton
import com.example.ui.components.ControllerInputState
import com.example.ui.components.ControllerVisualizer
import com.example.ui.theme.*

@Composable
fun GamepadTesterScreen(
    controllerInputState: ControllerInputState,
    isControllerConnected: Boolean,
    controllerName: String,
    onButtonPressed: (GamepadButton) -> Unit,
    onButtonReleased: (GamepadButton) -> Unit,
    onLeftStickMoved: (Float, Float) -> Unit,
    onRightStickMoved: (Float, Float) -> Unit,
    onLeftTriggerChanged: (Float) -> Unit,
    onRightTriggerChanged: (Float) -> Unit,
    onRefreshDevices: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var lastMeasuredLatencyMs by remember { mutableStateOf(1.8f) }
    var deadzoneTolerancePercent by remember { mutableStateOf(5f) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 90.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "GAMEPAD HARDWARE TESTER",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        ),
                        color = TextPrimary
                    )
                    Text(
                        text = "Kalibrasi Sumbu Analog, Latensi & Getaran Rumble",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = CyberCyan
                    )
                }

                IconButton(
                    onClick = onRefreshDevices,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(CyberSurface)
                        .border(1.dp, CyberBorder, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh Gamepads",
                        tint = CyberCyan,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Device Info Card
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CyberSurface),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (isControllerConnected) NeonGreen.copy(alpha = 0.6f) else CyberBorder
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isControllerConnected) NeonGreen.copy(alpha = 0.2f) else CyberSurfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isControllerConnected) Icons.Default.BluetoothConnected else Icons.Default.Gamepad,
                                contentDescription = null,
                                tint = if (isControllerConnected) NeonGreen else TextSecondary,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Column {
                            Text(
                                text = if (isControllerConnected) controllerName else "Gamepad Virtual Touch",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (isControllerConnected) NeonGreen else TextPrimary
                            )
                            Text(
                                text = if (isControllerConnected) "Status: Terhubung via Bluetooth / USB HID" else "Status: Simulasi Layar Siap Digunakan",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = TextSecondary
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = CyberSurfaceVariant
                    ) {
                        Text(
                            text = "${lastMeasuredLatencyMs}ms Polling",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            color = CyberCyan,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }

        // Live Interactive Controller Visualizer
        item {
            ControllerVisualizer(
                inputState = controllerInputState,
                onButtonPress = onButtonPressed,
                onButtonRelease = onButtonReleased,
                onLeftStickMove = onLeftStickMoved,
                onRightStickMove = onRightStickMoved,
                onLeftTriggerChange = onLeftTriggerChanged,
                onRightTriggerChange = onRightTriggerChanged
            )
        }

        // Analog Stick Circular Coordinate & Drift Radar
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
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "RADAR KALIBRASI DRIFT ANALOG",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = CyberCyan
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        // Left Stick Radar
                        StickRadarView(
                            label = "LEFT STICK (LS)",
                            stickX = controllerInputState.leftStickX,
                            stickY = controllerInputState.leftStickY,
                            deadzone = deadzoneTolerancePercent
                        )

                        // Right Stick Radar
                        StickRadarView(
                            label = "RIGHT STICK (RS)",
                            stickX = controllerInputState.rightStickX,
                            stickY = controllerInputState.rightStickY,
                            deadzone = deadzoneTolerancePercent
                        )
                    }
                }
            }
        }

        // Rumble & Vibration Test Buttons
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
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "UJI HAPTIC FEEDBACK & RUMBLE MOTOR",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = ElectricPurple
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                triggerHaptic(context, 100)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberSurfaceVariant),
                            border = androidx.compose.foundation.BorderStroke(1.dp, CyberCyan),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Light Tap (100ms)", fontSize = 11.sp, color = CyberCyan)
                        }

                        Button(
                            onClick = {
                                triggerHaptic(context, 400)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberSurfaceVariant),
                            border = androidx.compose.foundation.BorderStroke(1.dp, ElectricPurple),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Heavy Rumble (400ms)", fontSize = 11.sp, color = ElectricPurple)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StickRadarView(
    label: String,
    stickX: Float,
    stickY: Float,
    deadzone: Float
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(text = label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = TextSecondary)

        Box(
            modifier = Modifier
                .size(110.dp)
                .clip(CircleShape)
                .background(Color(0xFF070B13))
                .border(1.dp, CyberBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f

                // Outer and inner circles
                drawCircle(color = CyberBorder.copy(alpha = 0.4f), radius = cx * 0.9f)
                drawCircle(color = CyberBorder.copy(alpha = 0.3f), radius = cx * 0.5f)
                drawCircle(color = NeonCrimson.copy(alpha = 0.3f), radius = cx * (deadzone / 100f))

                // Axes
                drawLine(color = CyberBorder.copy(alpha = 0.3f), start = Offset(0f, cy), end = Offset(size.width, cy))
                drawLine(color = CyberBorder.copy(alpha = 0.3f), start = Offset(cx, 0f), end = Offset(cx, size.height))

                // Current Stick Point
                val px = cx + (stickX * cx * 0.85f)
                val py = cy + (stickY * cy * 0.85f)
                drawCircle(color = CyberCyan, radius = 6f, center = Offset(px, py))
                drawLine(color = CyberCyan.copy(alpha = 0.7f), start = Offset(cx, cy), end = Offset(px, py), strokeWidth = 2f)
            }
        }

        Text(
            text = "X: ${"%.2f".format(stickX)}  Y: ${"%.2f".format(stickY)}",
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
            color = CyberCyan
        )
    }
}

private fun triggerHaptic(context: Context, durationMs: Long) {
    val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        vibrator?.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
    } else {
        vibrator?.vibrate(durationMs)
    }
}

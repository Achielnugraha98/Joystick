package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GamepadButton
import com.example.ui.theme.*

data class ControllerInputState(
    val pressedButtons: Set<GamepadButton> = emptySet(),
    val leftStickX: Float = 0f, // -1.0 to 1.0
    val leftStickY: Float = 0f, // -1.0 to 1.0
    val rightStickX: Float = 0f, // -1.0 to 1.0
    val rightStickY: Float = 0f, // -1.0 to 1.0
    val leftTriggerPressure: Float = 0f, // 0.0 to 1.0
    val rightTriggerPressure: Float = 0f // 0.0 to 1.0
)

@Composable
fun ControllerVisualizer(
    inputState: ControllerInputState,
    onButtonPress: (GamepadButton) -> Unit,
    onButtonRelease: (GamepadButton) -> Unit,
    onLeftStickMove: (Float, Float) -> Unit,
    onRightStickMove: (Float, Float) -> Unit,
    onLeftTriggerChange: (Float) -> Unit = {},
    onRightTriggerChange: (Float) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = CyberSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, CyberBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header with triggers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Bumpers/Triggers
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TriggerButton(
                        label = "L2",
                        button = GamepadButton.TRIGGER_L2,
                        isPressed = inputState.pressedButtons.contains(GamepadButton.TRIGGER_L2) || inputState.leftTriggerPressure > 0.1f,
                        analogValue = inputState.leftTriggerPressure,
                        onPress = { onButtonPress(GamepadButton.TRIGGER_L2) },
                        onRelease = { onButtonRelease(GamepadButton.TRIGGER_L2) }
                    )
                    BumperButton(
                        label = "L1",
                        button = GamepadButton.BUMPER_L1,
                        isPressed = inputState.pressedButtons.contains(GamepadButton.BUMPER_L1),
                        onPress = { onButtonPress(GamepadButton.BUMPER_L1) },
                        onRelease = { onButtonRelease(GamepadButton.BUMPER_L1) }
                    )
                }

                Text(
                    text = "CONTROLLER TEST PAD",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    ),
                    color = CyberCyan
                )

                // Right Bumpers/Triggers
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BumperButton(
                        label = "R1",
                        button = GamepadButton.BUMPER_R1,
                        isPressed = inputState.pressedButtons.contains(GamepadButton.BUMPER_R1),
                        onPress = { onButtonPress(GamepadButton.BUMPER_R1) },
                        onRelease = { onButtonRelease(GamepadButton.BUMPER_R1) }
                    )
                    TriggerButton(
                        label = "R2",
                        button = GamepadButton.TRIGGER_R2,
                        isPressed = inputState.pressedButtons.contains(GamepadButton.TRIGGER_R2) || inputState.rightTriggerPressure > 0.1f,
                        analogValue = inputState.rightTriggerPressure,
                        onPress = { onButtonPress(GamepadButton.TRIGGER_R2) },
                        onRelease = { onButtonRelease(GamepadButton.TRIGGER_R2) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Main Controller Body
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.verticalGradient(listOf(CyberSurfaceVariant, CyberBackground))
                    )
                    .border(1.dp, CyberBorder.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Side: Left Thumbstick + D-Pad
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "LS (Move)",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = TextSecondary
                    )
                    InteractiveThumbstick(
                        label = "L3",
                        stickX = inputState.leftStickX,
                        stickY = inputState.leftStickY,
                        isClickPressed = inputState.pressedButtons.contains(GamepadButton.THUMB_L3),
                        onMove = onLeftStickMove,
                        onStickClick = { onButtonPress(GamepadButton.THUMB_L3) },
                        onStickRelease = { onButtonRelease(GamepadButton.THUMB_L3) }
                    )

                    // D-Pad
                    DPadView(
                        pressedButtons = inputState.pressedButtons,
                        onPress = onButtonPress,
                        onRelease = onButtonRelease
                    )
                }

                // Middle: Select / Start & System Logo
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        SmallSystemButton(
                            label = "SELECT",
                            button = GamepadButton.BUTTON_SELECT,
                            isPressed = inputState.pressedButtons.contains(GamepadButton.BUTTON_SELECT),
                            onPress = { onButtonPress(GamepadButton.BUTTON_SELECT) },
                            onRelease = { onButtonRelease(GamepadButton.BUTTON_SELECT) }
                        )
                        SmallSystemButton(
                            label = "START",
                            button = GamepadButton.BUTTON_START,
                            isPressed = inputState.pressedButtons.contains(GamepadButton.BUTTON_START),
                            onPress = { onButtonPress(GamepadButton.BUTTON_START) },
                            onRelease = { onButtonRelease(GamepadButton.BUTTON_START) }
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(CyberSurface)
                            .border(1.5.dp, CyberCyan, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Adjust,
                            contentDescription = null,
                            tint = CyberCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Text(
                        text = "Touch or Connect",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                        color = TextTertiary
                    )
                }

                // Right Side: Action Buttons (ABXY) + Right Thumbstick (Aim)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // ABXY Diamond
                    AbxyCluster(
                        pressedButtons = inputState.pressedButtons,
                        onPress = onButtonPress,
                        onRelease = onButtonRelease
                    )

                    Text(
                        text = "RS (Aim/Look)",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = TextSecondary
                    )

                    InteractiveThumbstick(
                        label = "R3",
                        stickX = inputState.rightStickX,
                        stickY = inputState.rightStickY,
                        isClickPressed = inputState.pressedButtons.contains(GamepadButton.THUMB_R3),
                        onMove = onRightStickMove,
                        onStickClick = { onButtonPress(GamepadButton.THUMB_R3) },
                        onStickRelease = { onButtonRelease(GamepadButton.THUMB_R3) }
                    )
                }
            }

            // Real-time telemetry summary bar
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Text(
                    text = "LS: (${(inputState.leftStickX * 100).toInt()}%, ${(inputState.leftStickY * 100).toInt()}%)",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                    color = CyberCyan
                )
                Text(
                    text = "RS: (${(inputState.rightStickX * 100).toInt()}%, ${(inputState.rightStickY * 100).toInt()}%)",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                    color = NeonGreen
                )
                Text(
                    text = "L2: ${(inputState.leftTriggerPressure * 100).toInt()}%  R2: ${(inputState.rightTriggerPressure * 100).toInt()}%",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                    color = ElectricPurple
                )
            }
        }
    }
}

@Composable
private fun TriggerButton(
    label: String,
    button: GamepadButton,
    isPressed: Boolean,
    analogValue: Float,
    onPress: () -> Unit,
    onRelease: () -> Unit
) {
    val bgColor by animateColorAsState(
        if (isPressed) GamepadTriggerColor else CyberSurfaceVariant,
        label = "trigger_bg"
    )

    Surface(
        onClick = { onPress(); onRelease() },
        shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
        color = bgColor,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isPressed) CyberCyan else CyberBorder
        ),
        modifier = Modifier.size(width = 46.dp, height = 30.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (isPressed) Color.White else TextPrimary
            )
        }
    }
}

@Composable
private fun BumperButton(
    label: String,
    button: GamepadButton,
    isPressed: Boolean,
    onPress: () -> Unit,
    onRelease: () -> Unit
) {
    val bgColor by animateColorAsState(
        if (isPressed) CyberCyan else CyberSurface,
        label = "bumper_bg"
    )

    Surface(
        onClick = { onPress(); onRelease() },
        shape = RoundedCornerShape(6.dp),
        color = bgColor,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isPressed) CyberCyan else CyberBorder
        ),
        modifier = Modifier.size(width = 44.dp, height = 26.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (isPressed) Color.Black else TextPrimary
            )
        }
    }
}

@Composable
private fun SmallSystemButton(
    label: String,
    button: GamepadButton,
    isPressed: Boolean,
    onPress: () -> Unit,
    onRelease: () -> Unit
) {
    Surface(
        onClick = { onPress(); onRelease() },
        shape = RoundedCornerShape(4.dp),
        color = if (isPressed) CyberCyan else CyberSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, CyberBorder),
        modifier = Modifier.size(width = 42.dp, height = 18.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.Bold),
                color = if (isPressed) Color.Black else TextSecondary
            )
        }
    }
}

@Composable
private fun InteractiveThumbstick(
    label: String,
    stickX: Float,
    stickY: Float,
    isClickPressed: Boolean,
    onMove: (Float, Float) -> Unit,
    onStickClick: () -> Unit,
    onStickRelease: () -> Unit
) {
    var offsetX by remember { mutableStateOf(0f) }
    var offsetY by remember { mutableStateOf(0f) }

    // Sync if external stick values are given
    LaunchedEffect(stickX, stickY) {
        offsetX = stickX * 24f
        offsetY = stickY * 24f
    }

    Box(
        modifier = Modifier
            .size(72.dp)
            .clip(CircleShape)
            .background(CyberSurface)
            .border(1.5.dp, CyberBorder, CircleShape)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        offsetX = 0f
                        offsetY = 0f
                        onMove(0f, 0f)
                    },
                    onDragCancel = {
                        offsetX = 0f
                        offsetY = 0f
                        onMove(0f, 0f)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val newX = (offsetX + dragAmount.x).coerceIn(-24f, 24f)
                        val newY = (offsetY + dragAmount.y).coerceIn(-24f, 24f)
                        offsetX = newX
                        offsetY = newY
                        onMove(newX / 24f, newY / 24f)
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        // Outer Radar Rings
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(color = CyberBorder.copy(alpha = 0.5f), radius = size.minDimension / 2.5f)
            drawLine(
                color = CyberBorder.copy(alpha = 0.3f),
                start = Offset(0f, size.height / 2),
                end = Offset(size.width, size.height / 2)
            )
            drawLine(
                color = CyberBorder.copy(alpha = 0.3f),
                start = Offset(size.width / 2, 0f),
                end = Offset(size.width / 2, size.height)
            )
        }

        // Inner Stick Cap
        Box(
            modifier = Modifier
                .offset(x = offsetX.dp, y = offsetY.dp)
                .size(34.dp)
                .clip(CircleShape)
                .background(
                    if (isClickPressed) CyberCyan else GamepadStickColor.copy(alpha = 0.85f)
                )
                .border(2.dp, if (isClickPressed) Color.White else CyberCyan, CircleShape)
                .clickable {
                    onStickClick()
                    onStickRelease()
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 9.sp),
                color = if (isClickPressed) Color.Black else Color.White
            )
        }
    }
}

@Composable
private fun DPadView(
    pressedButtons: Set<GamepadButton>,
    onPress: (GamepadButton) -> Unit,
    onRelease: (GamepadButton) -> Unit
) {
    Box(
        modifier = Modifier.size(68.dp),
        contentAlignment = Alignment.Center
    ) {
        // Up
        DPadArm(
            button = GamepadButton.DPAD_UP,
            isPressed = pressedButtons.contains(GamepadButton.DPAD_UP),
            icon = Icons.Default.KeyboardArrowUp,
            modifier = Modifier.align(Alignment.TopCenter),
            onPress = onPress,
            onRelease = onRelease
        )
        // Down
        DPadArm(
            button = GamepadButton.DPAD_DOWN,
            isPressed = pressedButtons.contains(GamepadButton.DPAD_DOWN),
            icon = Icons.Default.KeyboardArrowDown,
            modifier = Modifier.align(Alignment.BottomCenter),
            onPress = onPress,
            onRelease = onRelease
        )
        // Left
        DPadArm(
            button = GamepadButton.DPAD_LEFT,
            isPressed = pressedButtons.contains(GamepadButton.DPAD_LEFT),
            icon = Icons.Default.KeyboardArrowLeft,
            modifier = Modifier.align(Alignment.CenterStart),
            onPress = onPress,
            onRelease = onRelease
        )
        // Right
        DPadArm(
            button = GamepadButton.DPAD_RIGHT,
            isPressed = pressedButtons.contains(GamepadButton.DPAD_RIGHT),
            icon = Icons.Default.KeyboardArrowRight,
            modifier = Modifier.align(Alignment.CenterEnd),
            onPress = onPress,
            onRelease = onRelease
        )

        // Center hub
        Box(
            modifier = Modifier
                .size(20.dp)
                .background(CyberSurfaceVariant)
        )
    }
}

@Composable
private fun DPadArm(
    button: GamepadButton,
    isPressed: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onPress: (GamepadButton) -> Unit,
    onRelease: (GamepadButton) -> Unit
) {
    Surface(
        onClick = { onPress(button); onRelease(button) },
        shape = RoundedCornerShape(3.dp),
        color = if (isPressed) CyberCyan else CyberSurfaceVariant,
        border = androidx.compose.foundation.BorderStroke(1.dp, CyberBorder),
        modifier = modifier.size(22.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isPressed) Color.Black else TextSecondary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun AbxyCluster(
    pressedButtons: Set<GamepadButton>,
    onPress: (GamepadButton) -> Unit,
    onRelease: (GamepadButton) -> Unit
) {
    Box(
        modifier = Modifier.size(68.dp),
        contentAlignment = Alignment.Center
    ) {
        // Y (Top - Yellow)
        AbxyButton(
            label = "Y",
            button = GamepadButton.BUTTON_Y,
            color = GamepadButtonY,
            isPressed = pressedButtons.contains(GamepadButton.BUTTON_Y),
            modifier = Modifier.align(Alignment.TopCenter),
            onPress = onPress,
            onRelease = onRelease
        )
        // A (Bottom - Green)
        AbxyButton(
            label = "A",
            button = GamepadButton.BUTTON_A,
            color = GamepadButtonA,
            isPressed = pressedButtons.contains(GamepadButton.BUTTON_A),
            modifier = Modifier.align(Alignment.BottomCenter),
            onPress = onPress,
            onRelease = onRelease
        )
        // X (Left - Blue)
        AbxyButton(
            label = "X",
            button = GamepadButton.BUTTON_X,
            color = GamepadButtonX,
            isPressed = pressedButtons.contains(GamepadButton.BUTTON_X),
            modifier = Modifier.align(Alignment.CenterStart),
            onPress = onPress,
            onRelease = onRelease
        )
        // B (Right - Red)
        AbxyButton(
            label = "B",
            button = GamepadButton.BUTTON_B,
            color = GamepadButtonB,
            isPressed = pressedButtons.contains(GamepadButton.BUTTON_B),
            modifier = Modifier.align(Alignment.CenterEnd),
            onPress = onPress,
            onRelease = onRelease
        )
    }
}

@Composable
private fun AbxyButton(
    label: String,
    button: GamepadButton,
    color: Color,
    isPressed: Boolean,
    modifier: Modifier = Modifier,
    onPress: (GamepadButton) -> Unit,
    onRelease: (GamepadButton) -> Unit
) {
    Surface(
        onClick = { onPress(button); onRelease(button) },
        shape = CircleShape,
        color = if (isPressed) color else CyberSurfaceVariant,
        border = androidx.compose.foundation.BorderStroke(
            1.5.dp,
            if (isPressed) Color.White else color.copy(alpha = 0.8f)
        ),
        modifier = modifier.size(24.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = 11.sp
                ),
                color = if (isPressed) Color.White else color
            )
        }
    }
}

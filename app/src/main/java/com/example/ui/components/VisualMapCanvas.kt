package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.theme.*

@Composable
fun VisualMapCanvas(
    mappings: List<KeyMapping>,
    selectedMappingId: String?,
    onSelectMapping: (KeyMapping) -> Unit,
    onUpdateMappingPosition: (String, Float, Float) -> Unit,
    onAddNewMappingAt: (Float, Float) -> Unit,
    activePressedButton: GamepadButton? = null,
    modifier: Modifier = Modifier
) {
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var showGrid by remember { mutableStateOf(true) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(280.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF070B12))
            .border(1.5.dp, CyberBorder, RoundedCornerShape(16.dp))
            .onSizeChanged { canvasSize = it }
            .pointerInput(canvasSize) {
                detectDragGestures(
                    onDragStart = { offset ->
                        if (canvasSize.width > 0 && canvasSize.height > 0) {
                            val normX = (offset.x / canvasSize.width).coerceIn(0.05f, 0.95f)
                            val normY = (offset.y / canvasSize.height).coerceIn(0.05f, 0.95f)
                            // check if clicked on existing node
                            val hit = mappings.find {
                                val dx = (it.normalizedX * canvasSize.width) - offset.x
                                val dy = (it.normalizedY * canvasSize.height) - offset.y
                                Math.sqrt((dx * dx + dy * dy).toDouble()) < 60
                            }
                            if (hit != null) {
                                onSelectMapping(hit)
                            }
                        }
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        selectedMappingId?.let { selId ->
                            val current = mappings.find { it.id == selId }
                            if (current != null && canvasSize.width > 0 && canvasSize.height > 0) {
                                val newX = ((current.normalizedX * canvasSize.width + dragAmount.x) / canvasSize.width).coerceIn(0.05f, 0.95f)
                                val newY = ((current.normalizedY * canvasSize.height + dragAmount.y) / canvasSize.height).coerceIn(0.05f, 0.95f)
                                onUpdateMappingPosition(selId, newX, newY)
                            }
                        }
                    }
                )
            }
            .testTag("visual_map_canvas")
    ) {
        // Game HUD Canvas Background Graphic
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            if (showGrid) {
                val gridSpacing = 40f
                val dashPathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 10f), 0f)

                var x = gridSpacing
                while (x < width) {
                    drawLine(
                        color = CyberBorder.copy(alpha = 0.25f),
                        start = Offset(x, 0f),
                        end = Offset(x, height),
                        strokeWidth = 1f,
                        pathEffect = dashPathEffect
                    )
                    x += gridSpacing
                }

                var y = gridSpacing
                while (y < height) {
                    drawLine(
                        color = CyberBorder.copy(alpha = 0.25f),
                        start = Offset(0f, y),
                        end = Offset(width, y),
                        strokeWidth = 1f,
                        pathEffect = dashPathEffect
                    )
                    y += gridSpacing
                }
            }

            // Crosshair in center
            val cx = width / 2f
            val cy = height / 2f
            drawCircle(color = CyberCyan.copy(alpha = 0.25f), radius = 30f, center = Offset(cx, cy))
            drawLine(color = CyberCyan.copy(alpha = 0.4f), start = Offset(cx - 20, cy), end = Offset(cx + 20, cy))
            drawLine(color = CyberCyan.copy(alpha = 0.4f), start = Offset(cx, cy - 20), end = Offset(cx, cy + 20))

            // Simulated Game UI Anchors (Mini map top-right, Health bar bottom-left)
            drawRect(
                color = Color(0x3300F0FF),
                topLeft = Offset(width - 70f, 15f),
                size = androidx.compose.ui.geometry.Size(55f, 40f)
            )
            drawRect(
                color = Color(0x3300FF88),
                topLeft = Offset(15f, height - 25f),
                size = androidx.compose.ui.geometry.Size(80f, 12f)
            )
        }

        // Overlay Key Mapping Nodes
        if (canvasSize.width > 0 && canvasSize.height > 0) {
            mappings.forEach { mapping ->
                val isSelected = mapping.id == selectedMappingId
                val isLivePressed = activePressedButton == mapping.button
                val nodeX = mapping.normalizedX * canvasSize.width
                val nodeY = mapping.normalizedY * canvasSize.height

                KeyMappingNode(
                    mapping = mapping,
                    isSelected = isSelected,
                    isLivePressed = isLivePressed,
                    pixelX = nodeX,
                    pixelY = nodeY,
                    onClick = { onSelectMapping(mapping) }
                )
            }
        }

        // Canvas Controls Floating Bar
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
                .background(CyberSurface.copy(alpha = 0.85f), RoundedCornerShape(8.dp))
                .border(1.dp, CyberBorder, RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "OVERLAY CANVAS",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                ),
                color = CyberCyan
            )
            Text(
                text = "${mappings.size} Keys Mapped",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                color = TextSecondary
            )
            IconButton(
                onClick = { showGrid = !showGrid },
                modifier = Modifier.size(24.dp)
            ) {
                Icon(
                    imageVector = if (showGrid) Icons.Default.GridOn else Icons.Default.GridOff,
                    contentDescription = "Toggle Grid",
                    tint = if (showGrid) CyberCyan else TextTertiary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // Add Quick Key Button
        FloatingActionButton(
            onClick = { onAddNewMappingAt(0.5f, 0.5f) },
            containerColor = CyberCyan,
            contentColor = Color.Black,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(10.dp)
                .size(42.dp)
                .testTag("add_key_canvas_button")
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = "Add Key")
        }
    }
}

@Composable
private fun KeyMappingNode(
    mapping: KeyMapping,
    isSelected: Boolean,
    isLivePressed: Boolean,
    pixelX: Float,
    pixelY: Float,
    onClick: () -> Unit
) {
    val buttonColor = when (mapping.button) {
        GamepadButton.BUTTON_A -> GamepadButtonA
        GamepadButton.BUTTON_B -> GamepadButtonB
        GamepadButton.BUTTON_X -> GamepadButtonX
        GamepadButton.BUTTON_Y -> GamepadButtonY
        GamepadButton.TRIGGER_L2, GamepadButton.TRIGGER_R2 -> GamepadTriggerColor
        GamepadButton.STICK_LEFT, GamepadButton.STICK_RIGHT -> GamepadStickColor
        else -> CyberCyan
    }

    val isJoystick = mapping.actionType == ActionType.ANALOG_JOYSTICK || mapping.actionType == ActionType.SWIPE_CAMERA

    Box(
        modifier = Modifier
            .offset(
                x = (pixelX - (if (isJoystick) 48 else 24)).dp,
                y = (pixelY - (if (isJoystick) 48 else 24)).dp
            )
            .size(if (isJoystick) 96.dp else 48.dp)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (isJoystick) {
            // Large Joystick Circle with Deadzone visualization
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = buttonColor.copy(alpha = if (isSelected) 0.35f else 0.15f),
                    radius = size.minDimension / 2
                )
                drawCircle(
                    color = buttonColor.copy(alpha = if (isSelected) 0.9f else 0.5f),
                    radius = size.minDimension / 2,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = if (isSelected) 2.5f else 1.5f)
                )
                // Deadzone center circle
                drawCircle(
                    color = Color.Red.copy(alpha = 0.4f),
                    radius = (size.minDimension / 2) * (mapping.deadzonePercent / 100f)
                )
            }
        }

        // Inner Button Badge
        Box(
            modifier = Modifier
                .size(if (isJoystick) 36.dp else 40.dp)
                .clip(CircleShape)
                .background(
                    if (isLivePressed) NeonGreen else if (isSelected) buttonColor else CyberSurface
                )
                .border(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isLivePressed) Color.White else if (isSelected) CyberCyan else buttonColor.copy(alpha = 0.8f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = mapping.button.codeName,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp
                    ),
                    color = if (isLivePressed) Color.Black else if (isSelected) Color.Black else Color.White
                )
                if (!isJoystick && mapping.actionType == ActionType.RAPID_FIRE) {
                    Text(
                        text = "TURBO",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 6.sp
                        ),
                        color = if (isSelected) Color.Black else NeonAmber
                    )
                }
            }
        }
    }
}

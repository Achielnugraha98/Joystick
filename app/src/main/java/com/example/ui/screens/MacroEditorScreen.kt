package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.ui.theme.*
import java.util.UUID

@Composable
fun MacroEditorScreen(
    activeProfile: GameProfile?,
    executionLogs: List<String>,
    onSaveMacro: (MacroSequence) -> Unit,
    onDeleteMacro: (String) -> Unit,
    onExecuteMacro: (MacroSequence) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var editingMacro by remember { mutableStateOf<MacroSequence?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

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
                            tint = ElectricPurple,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "ADVANCED MACRO ENGINE",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            ),
                            color = TextPrimary
                        )
                        Text(
                            text = "Multi-Action Sequence & Combo Executions",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = ElectricPurple
                        )
                    }
                }

                Button(
                    onClick = { showCreateDialog = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricPurple,
                        contentColor = PrimaryNavy
                    ),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("add_macro_btn")
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Buat Makro", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Live Macro Real-time Execution Log Box
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CyberSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, CyberBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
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
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(NeonGreen)
                            )
                            Text(
                                text = "REAL-TIME SEQUENCE LOGGER",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                ),
                                color = TextSecondary
                            )
                        }
                        Text(
                            text = "Milidetik Akurat",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.sp),
                            color = TextTertiary
                        )
                    }

                    Divider(color = CyberBorder)

                    if (executionLogs.isEmpty()) {
                        Text(
                            text = "Tekan tombol uji pada salah satu makro di bawah untuk melihat eksekusi sekuensial langsung.",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = TextTertiary
                        )
                    } else {
                        executionLogs.forEach { log ->
                            Text(
                                text = log,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 11.sp,
                                    fontWeight = if (log.startsWith("▶") || log.startsWith("✔")) FontWeight.Bold else FontWeight.Normal
                                ),
                                color = if (log.startsWith("✔")) NeonGreen else if (log.startsWith("▶")) ElectricPurple else TextPrimary
                            )
                        }
                    }
                }
            }
        }

        // Macro Sequence List
        item {
            Text(
                text = "SEKUENS MAKRO TERPASANG (${activeProfile.macros.size})",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                ),
                color = ElectricPurple
            )
        }

        if (activeProfile.macros.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CyberSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, CyberBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(imageVector = Icons.Default.FlashOff, contentDescription = null, tint = TextTertiary, modifier = Modifier.size(32.dp))
                        Text(text = "Belum ada makro terdaftar untuk game ini", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                }
            }
        } else {
            items(activeProfile.macros, key = { it.id }) { macro ->
                MacroItemCard(
                    macro = macro,
                    onExecute = { onExecuteMacro(macro) },
                    onEdit = { editingMacro = macro },
                    onDelete = { onDeleteMacro(macro.id) }
                )
            }
        }
    }

    // Edit or Create Macro Dialog / Sheet
    if (editingMacro != null) {
        MacroDetailDialog(
            macro = editingMacro!!,
            onDismiss = { editingMacro = null },
            onSave = { updated ->
                onSaveMacro(updated)
                editingMacro = null
            }
        )
    }

    if (showCreateDialog) {
        CreateMacroDialog(
            onDismiss = { showCreateDialog = false },
            onConfirm = { name, trigger, desc ->
                val newMacro = MacroSequence(
                    id = "macro_${UUID.randomUUID().toString().take(6)}",
                    name = name,
                    triggerButton = trigger,
                    description = desc,
                    steps = listOf(
                        MacroStep(1, MacroStepType.TAP_COORDINATE, coordinateX = 0.85f, coordinateY = 0.65f, durationMs = 30, note = "Action 1"),
                        MacroStep(2, MacroStepType.WAIT_DELAY, durationMs = 50, note = "Wait Combo"),
                        MacroStep(3, MacroStepType.TAP_COORDINATE, coordinateX = 0.88f, coordinateY = 0.40f, durationMs = 30, note = "Action 2")
                    )
                )
                onSaveMacro(newMacro)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun MacroItemCard(
    macro: MacroSequence,
    onExecute: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = CyberSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, CyberBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = SlateContainer,
                        border = androidx.compose.foundation.BorderStroke(1.dp, CyberBorder)
                    ) {
                        Text(
                            text = macro.triggerButton.codeName,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                letterSpacing = 1.sp
                            ),
                            color = ElectricPurple,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Column {
                        Text(
                            text = macro.name,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrimary
                        )
                        Text(
                            text = "${macro.steps.size} Langkah Sekuens • Jeda Total: ${macro.steps.sumOf { it.durationMs }}ms",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = TextSecondary
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = onEdit, modifier = Modifier.size(34.dp)) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit", tint = TextSecondary, modifier = Modifier.size(16.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                        Icon(imageVector = Icons.Default.DeleteOutline, contentDescription = "Hapus", tint = NeonCrimson, modifier = Modifier.size(16.dp))
                    }
                }
            }

            if (macro.description.isNotBlank()) {
                Text(
                    text = macro.description,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = TextSecondary
                )
            }

            // Timeline Steps Flow
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                macro.steps.take(4).forEachIndexed { index, step ->
                    Surface(
                        shape = CircleShape,
                        color = CyberSurfaceVariant,
                        border = androidx.compose.foundation.BorderStroke(1.dp, CyberBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${index + 1}.",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = CyberCyan
                            )
                            Text(
                                text = step.type.name.replace("_", " "),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = TextPrimary
                            )
                        }
                    }
                    if (index < macro.steps.size - 1 && index < 3) {
                        Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = TextTertiary, modifier = Modifier.size(12.dp))
                    }
                }
                if (macro.steps.size > 4) {
                    Text(text = "+${macro.steps.size - 4}", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = TextTertiary)
                }
            }

            // Quick Test Button
            Button(
                onClick = onExecute,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SlateContainer,
                    contentColor = ElectricPurple
                ),
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth().height(38.dp)
            ) {
                Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "Uji Eksekusi Makro", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun MacroDetailDialog(
    macro: MacroSequence,
    onDismiss: () -> Unit,
    onSave: (MacroSequence) -> Unit
) {
    var name by remember { mutableStateOf(macro.name) }
    var description by remember { mutableStateOf(macro.description) }
    var triggerButton by remember { mutableStateOf(macro.triggerButton) }
    var steps by remember { mutableStateOf(macro.steps) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Edit Sekuens Makro", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = ElectricPurple)
        },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 400.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nama Makro") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ElectricPurple)
                    )
                }

                item {
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Deskripsi Aksi") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ElectricPurple)
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Langkah-Langkah (${steps.size}):", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        TextButton(
                            onClick = {
                                val newStep = MacroStep(
                                    stepOrder = steps.size + 1,
                                    type = MacroStepType.TAP_COORDINATE,
                                    coordinateX = 0.5f,
                                    coordinateY = 0.5f,
                                    durationMs = 40,
                                    note = "Step ${steps.size + 1}"
                                )
                                steps = steps + newStep
                            }
                        ) {
                            Text("+ Tambah Step", color = ElectricPurple, fontSize = 11.sp)
                        }
                    }
                }

                items(steps.size) { index ->
                    val step = steps[index]
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = CyberSurfaceVariant,
                        border = androidx.compose.foundation.BorderStroke(1.dp, CyberBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "Step #${index + 1}: ${step.type.name}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CyberCyan)
                                IconButton(
                                    onClick = { steps = steps.filterIndexed { i, _ -> i != index } },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.Close, contentDescription = "Hapus", tint = NeonCrimson, modifier = Modifier.size(14.dp))
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                MacroStepType.values().take(3).forEach { t ->
                                    FilterChip(
                                        selected = step.type == t,
                                        onClick = {
                                            steps = steps.toMutableList().also { it[index] = step.copy(type = t) }
                                        },
                                        label = { Text(t.name, fontSize = 8.sp) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(macro.copy(name = name, description = description, triggerButton = triggerButton, steps = steps)) },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple)
            ) {
                Text("Simpan Perubahan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal", color = TextSecondary) }
        },
        containerColor = CyberSurface,
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
private fun CreateMacroDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, GamepadButton, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedButton by remember { mutableStateOf(GamepadButton.COMBO_L2_R2) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Buat Makro Baru", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = ElectricPurple)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Makro (misal: Quick Scope)") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ElectricPurple)
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Keterangan Kombo") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ElectricPurple)
                )

                Text(text = "Pilih Tombol Pemicu Gamepad:", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(GamepadButton.COMBO_L2_R2, GamepadButton.BUMPER_R1, GamepadButton.BUTTON_Y, GamepadButton.THUMB_R3).forEach { btn ->
                        FilterChip(
                            selected = selectedButton == btn,
                            onClick = { selectedButton = btn },
                            label = { Text(btn.codeName, fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ElectricPurple)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) onConfirm(name, selectedButton, description)
                },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple)
            ) {
                Text("Buat Makro")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal", color = TextSecondary) }
        },
        containerColor = CyberSurface,
        shape = RoundedCornerShape(16.dp)
    )
}

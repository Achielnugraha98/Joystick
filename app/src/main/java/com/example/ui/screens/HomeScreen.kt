package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.GameCategory
import com.example.data.model.GameProfile
import com.example.ui.components.ControllerInputState
import com.example.ui.components.ControllerVisualizer
import com.example.ui.theme.*

@Composable
fun HomeScreen(
    activeProfile: GameProfile?,
    allProfiles: List<GameProfile>,
    controllerInputState: ControllerInputState,
    onButtonPressed: (com.example.data.model.GamepadButton) -> Unit,
    onButtonReleased: (com.example.data.model.GamepadButton) -> Unit,
    onLeftStickMoved: (Float, Float) -> Unit,
    onRightStickMoved: (Float, Float) -> Unit,
    onSelectProfile: (GameProfile) -> Unit,
    onCreateNewProfile: (String, GameCategory) -> Unit,
    onDuplicateProfile: (GameProfile) -> Unit,
    onDeleteProfile: (String) -> Unit,
    onNavigateToKeymap: () -> Unit,
    onNavigateToRecoil: () -> Unit,
    onNavigateToAutoAim: () -> Unit,
    onNavigateToMacro: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showCreateDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 90.dp)
    ) {
        // Hero Card
        item {
            HeroBannerCard(
                activeProfile = activeProfile,
                onConfigureKeymap = onNavigateToKeymap
            )
        }

        // Active Profile Quick Performance Tuning Grid
        if (activeProfile != null) {
            item {
                ActiveProfileStatusCard(
                    profile = activeProfile,
                    onNavigateToRecoil = onNavigateToRecoil,
                    onNavigateToAutoAim = onNavigateToAutoAim,
                    onNavigateToMacro = onNavigateToMacro
                )
            }
        }

        // Controller Live Test Pad Visualizer
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "CONTROLLER TESTER & DIAGNOSTICS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.5.sp,
                        fontSize = 11.sp
                    ),
                    color = CyberCyan
                )
                ControllerVisualizer(
                    inputState = controllerInputState,
                    onButtonPress = onButtonPressed,
                    onButtonRelease = onButtonReleased,
                    onLeftStickMove = onLeftStickMoved,
                    onRightStickMove = onRightStickMoved
                )
            }
        }

        // Game Profiles Section Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PROFIL GAME TERSIMPAN",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp
                    ),
                    color = TextSecondary
                )

                FilledTonalButton(
                    onClick = { showCreateDialog = true },
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = SlateContainer,
                        contentColor = ElectricPurple
                    ),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("create_profile_btn")
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Buat Baru", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Profile Cards
        items(allProfiles, key = { it.id }) { profile ->
            GameProfileItemCard(
                profile = profile,
                isActive = profile.id == activeProfile?.id,
                onActivate = { onSelectProfile(profile) },
                onDuplicate = { onDuplicateProfile(profile) },
                onDelete = { onDeleteProfile(profile.id) },
                onEdit = {
                    onSelectProfile(profile)
                    onNavigateToKeymap()
                }
            )
        }
    }

    if (showCreateDialog) {
        CreateProfileDialog(
            onDismiss = { showCreateDialog = false },
            onConfirm = { name, category ->
                onCreateNewProfile(name, category)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun HeroBannerCard(
    activeProfile: GameProfile?,
    onConfigureKeymap: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = CyberSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, CyberBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hero_banner_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(175.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_gamepad_hero),
                contentDescription = "Nexus Gamepad Hero",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // Gradient Overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                CyberBackground.copy(alpha = 0.94f),
                                CyberBackground.copy(alpha = 0.70f),
                                Color.Transparent
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Surface(
                        shape = CircleShape,
                        color = SlateContainer,
                        border = androidx.compose.foundation.BorderStroke(1.dp, CyberBorder)
                    ) {
                        Text(
                            text = "ELITE TOUCH ENGINE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                letterSpacing = 1.sp
                            ),
                            color = ElectricPurple,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = activeProfile?.gameName ?: "Nexus Keymapper Pro",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp
                        ),
                        color = TextPrimary
                    )

                    Text(
                        text = "Anti-Recoil • Smart Auto Aim • Advanced Macro",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = TextSecondary
                    )
                }

                Button(
                    onClick = onConfigureKeymap,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricPurple,
                        contentColor = PrimaryNavy
                    ),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("hero_edit_map_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Buka Visual Keymap Editor",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveProfileStatusCard(
    profile: GameProfile,
    onNavigateToRecoil: () -> Unit,
    onNavigateToAutoAim: () -> Unit,
    onNavigateToMacro: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = CyberSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, CyberBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Current Profile",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 17.sp
                        ),
                        color = ElectricPurple
                    )
                    Text(
                        text = "${profile.gameName} • ${profile.keyMappings.size} Tombol",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = TextSecondary
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = SlateContainer,
                    border = androidx.compose.foundation.BorderStroke(1.dp, CyberBorder)
                ) {
                    Text(
                        text = "ACTIVE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            letterSpacing = 1.sp
                        ),
                        color = ElectricPurple,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Anti-Recoil Quick Card
                FeatureQuickStatusBox(
                    title = "No Recoil",
                    statusText = if (profile.antiRecoilConfig.enabled) "${profile.antiRecoilConfig.verticalIntensity.toInt()} px/s" else "Disabled",
                    isActive = profile.antiRecoilConfig.enabled,
                    icon = Icons.Default.GpsFixed,
                    onClick = onNavigateToRecoil,
                    modifier = Modifier.weight(1f)
                )

                // Auto-Aim Quick Card
                FeatureQuickStatusBox(
                    title = "Auto Aim",
                    statusText = if (profile.autoAimConfig.enabled) "${profile.autoAimConfig.fovRadiusDegree.toInt()}° FOV" else "Disabled",
                    isActive = profile.autoAimConfig.enabled,
                    icon = Icons.Default.CenterFocusStrong,
                    onClick = onNavigateToAutoAim,
                    modifier = Modifier.weight(1f)
                )

                // Macro Quick Card
                FeatureQuickStatusBox(
                    title = "Makro",
                    statusText = "${profile.macros.size} Aktif",
                    isActive = profile.macros.isNotEmpty(),
                    icon = Icons.Default.FlashOn,
                    onClick = onNavigateToMacro,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun FeatureQuickStatusBox(
    title: String,
    statusText: String,
    isActive: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = CyberSurfaceVariant,
        border = androidx.compose.foundation.BorderStroke(1.dp, CyberBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isActive) IconBadgeBg else CyberSurfaceHighlight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isActive) ElectricPurple else TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                // Minimalist Pill Toggle
                Box(
                    modifier = Modifier
                        .width(28.dp)
                        .height(16.dp)
                        .clip(CircleShape)
                        .background(if (isActive) CyberCyan else CyberBorder)
                        .padding(2.dp),
                    contentAlignment = if (isActive) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(if (isActive) PrimaryNavy else TextSecondary)
                    )
                }
            }

            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    ),
                    color = ElectricPurple
                )
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun GameProfileItemCard(
    profile: GameProfile,
    isActive: Boolean,
    onActivate: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    onEdit: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) CyberSurfaceVariant else CyberSurface
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isActive) CyberCyan.copy(alpha = 0.6f) else CyberBorder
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
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(if (isActive) SlateContainer else CyberSurfaceVariant)
                        .border(1.dp, if (isActive) CyberCyan else CyberBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.SportsEsports,
                        contentDescription = null,
                        tint = if (isActive) ElectricPurple else TextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = profile.gameName,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            ),
                            color = if (isActive) ElectricPurple else TextPrimary
                        )
                        if (isActive) {
                            Surface(
                                shape = CircleShape,
                                color = SlateContainer,
                                border = androidx.compose.foundation.BorderStroke(1.dp, CyberBorder)
                            ) {
                                Text(
                                    text = "ACTIVE",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 8.sp
                                    ),
                                    color = ElectricPurple,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = "${profile.category.name} • ${profile.keyMappings.size} Tombol • ${profile.macros.size} Makro",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = TextSecondary
                    )

                    if (profile.isCloudSynced) {
                        Text(
                            text = "Cloud ID: ${profile.cloudSyncId}",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.sp),
                            color = CyberCyan
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (!isActive) {
                    IconButton(
                        onClick = onActivate,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Aktifkan",
                            tint = CyberCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Keymap",
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                IconButton(
                    onClick = onDuplicate,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Duplikat",
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Hapus",
                        tint = NeonCrimson.copy(alpha = 0.8f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CreateProfileDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, GameCategory) -> Unit
) {
    var gameName by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(GameCategory.BATTLE_ROYALE) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Buat Profil Game Baru",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = ElectricPurple
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = gameName,
                    onValueChange = { gameName = it },
                    label = { Text("Nama Game (misal: PUBG, Apex, FF)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = CyberBorder
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Kategori Game:",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(GameCategory.BATTLE_ROYALE, GameCategory.FPS, GameCategory.RPG, GameCategory.RACING).forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat.name, fontSize = 10.sp) },
                            shape = CircleShape,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricPurple,
                                selectedLabelColor = PrimaryNavy
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (gameName.isNotBlank()) {
                        onConfirm(gameName, selectedCategory)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple, contentColor = PrimaryNavy),
                shape = CircleShape
            ) {
                Text("Buat Profil", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = TextSecondary)
            }
        },
        containerColor = CyberSurface,
        shape = RoundedCornerShape(24.dp)
    )
}

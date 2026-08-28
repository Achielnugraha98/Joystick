package com.example

import android.os.Bundle
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.EsportsHeader
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.KeymapperViewModel
import kotlinx.coroutines.flow.collectLatest

enum class ScreenTab(val title: String, val icon: ImageVector) {
    HOME("Beranda", Icons.Default.Dashboard),
    KEYMAP("Keymap", Icons.Default.Tune),
    RECOIL("Recoil", Icons.Default.GpsFixed),
    AUTOAIM("Auto Aim", Icons.Default.CenterFocusStrong),
    MACRO("Makro", Icons.Default.FlashOn),
    TESTER("Tester", Icons.Default.Gamepad),
    CLOUD("Cloud", Icons.Default.CloudSync)
}

class MainActivity : ComponentActivity() {
    private val viewModel: KeymapperViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            NexusMapperTheme {
                MainAppContent(viewModel = viewModel)
            }
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (viewModel.handleKeyEvent(event)) {
            return true
        }
        return super.dispatchKeyEvent(event)
    }

    override fun dispatchGenericMotionEvent(event: MotionEvent): Boolean {
        if (viewModel.handleMotionEvent(event)) {
            return true
        }
        return super.dispatchGenericMotionEvent(event)
    }
}

@Composable
fun MainAppContent(viewModel: KeymapperViewModel) {
    val context = LocalContext.current
    var currentTab by remember { mutableStateOf(ScreenTab.HOME) }

    val activeProfile by viewModel.activeProfile.collectAsStateWithLifecycle()
    val allProfiles by viewModel.allProfiles.collectAsStateWithLifecycle()
    val controllerInputState by viewModel.controllerInputState.collectAsStateWithLifecycle()
    val isControllerConnected by viewModel.isControllerConnected.collectAsStateWithLifecycle()
    val controllerName by viewModel.controllerName.collectAsStateWithLifecycle()
    val isOverlayActive by viewModel.isOverlayActive.collectAsStateWithLifecycle()
    val selectedMapping by viewModel.selectedMapping.collectAsStateWithLifecycle()
    val communityProfiles by viewModel.communityProfiles.collectAsStateWithLifecycle()
    val macroExecutionLogs by viewModel.macroExecutionLog.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.toastMessage.collectLatest { message ->
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = CyberBackground,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = CyberSurface,
                    contentColor = CyberCyan,
                    shape = RoundedCornerShape(10.dp)
                )
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = CyberSurface,
                tonalElevation = 0.dp,
                modifier = Modifier
                    .border(
                        width = 1.dp,
                        color = CyberBorder,
                        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                    )
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                    .testTag("main_bottom_nav")
            ) {
                ScreenTab.values().forEach { tab ->
                    val isSelected = currentTab == tab
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { currentTab = tab },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.title,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        label = {
                            Text(
                                text = tab.title,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 10.sp
                                )
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryNavy,
                            selectedTextColor = ElectricPurple,
                            indicatorColor = ElectricPurple,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary
                        ),
                        modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Global Esports Header
            EsportsHeader(
                activeProfile = activeProfile,
                allProfiles = allProfiles,
                isControllerConnected = isControllerConnected,
                controllerName = controllerName,
                isOverlayServiceRunning = isOverlayActive,
                onToggleOverlay = { viewModel.toggleOverlayService() },
                onSelectProfile = { viewModel.selectActiveProfile(it) },
                onOpenCloudSync = { currentTab = ScreenTab.CLOUD }
            )

            // Screen Content with Animated Crossfade
            AnimatedContent(
                targetState = currentTab,
                label = "ScreenNavigation"
            ) { targetScreen ->
                when (targetScreen) {
                    ScreenTab.HOME -> {
                        HomeScreen(
                            activeProfile = activeProfile,
                            allProfiles = allProfiles,
                            controllerInputState = controllerInputState,
                            onButtonPressed = { viewModel.onButtonPressed(it) },
                            onButtonReleased = { viewModel.onButtonReleased(it) },
                            onLeftStickMoved = { x, y -> viewModel.onLeftStickMoved(x, y) },
                            onRightStickMoved = { x, y -> viewModel.onRightStickMoved(x, y) },
                            onSelectProfile = { viewModel.selectActiveProfile(it) },
                            onCreateNewProfile = { name, cat -> viewModel.createNewProfile(name, cat) },
                            onDuplicateProfile = { viewModel.duplicateProfile(it) },
                            onDeleteProfile = { viewModel.deleteProfile(it) },
                            onNavigateToKeymap = { currentTab = ScreenTab.KEYMAP },
                            onNavigateToRecoil = { currentTab = ScreenTab.RECOIL },
                            onNavigateToAutoAim = { currentTab = ScreenTab.AUTOAIM },
                            onNavigateToMacro = { currentTab = ScreenTab.MACRO }
                        )
                    }
                    ScreenTab.KEYMAP -> {
                        KeyMappingEditorScreen(
                            activeProfile = activeProfile,
                            selectedMapping = selectedMapping,
                            onSelectMapping = { viewModel.selectKeyMapping(it) },
                            onUpdatePosition = { id, x, y -> viewModel.updateKeyMappingPosition(id, x, y) },
                            onUpdateMapping = { viewModel.updateSelectedMapping(it) },
                            onAddNewMapping = { x, y -> viewModel.addNewKeyMapping(x, y) },
                            onDeleteMapping = { viewModel.deleteKeyMapping(it) },
                            onNavigateBack = { currentTab = ScreenTab.HOME }
                        )
                    }
                    ScreenTab.RECOIL -> {
                        RecoilTuningScreen(
                            activeProfile = activeProfile,
                            onUpdateConfig = { viewModel.updateAntiRecoilConfig(it) },
                            onApplyWeaponPreset = { viewModel.applyWeaponPreset(it) },
                            onNavigateBack = { currentTab = ScreenTab.HOME }
                        )
                    }
                    ScreenTab.AUTOAIM -> {
                        AutoAimTuningScreen(
                            activeProfile = activeProfile,
                            onUpdateConfig = { viewModel.updateAutoAimConfig(it) },
                            onNavigateBack = { currentTab = ScreenTab.HOME }
                        )
                    }
                    ScreenTab.MACRO -> {
                        MacroEditorScreen(
                            activeProfile = activeProfile,
                            executionLogs = macroExecutionLogs,
                            onSaveMacro = { viewModel.saveMacro(it) },
                            onDeleteMacro = { viewModel.deleteMacro(it) },
                            onExecuteMacro = { viewModel.executeMacro(it) },
                            onNavigateBack = { currentTab = ScreenTab.HOME }
                        )
                    }
                    ScreenTab.TESTER -> {
                        GamepadTesterScreen(
                            controllerInputState = controllerInputState,
                            isControllerConnected = isControllerConnected,
                            controllerName = controllerName,
                            onButtonPressed = { viewModel.onButtonPressed(it) },
                            onButtonReleased = { viewModel.onButtonReleased(it) },
                            onLeftStickMoved = { x, y -> viewModel.onLeftStickMoved(x, y) },
                            onRightStickMoved = { x, y -> viewModel.onRightStickMoved(x, y) },
                            onLeftTriggerChanged = { viewModel.onLeftTriggerChanged(it) },
                            onRightTriggerChanged = { viewModel.onRightTriggerChanged(it) },
                            onRefreshDevices = { viewModel.checkConnectedGamepads(context) }
                        )
                    }
                    ScreenTab.CLOUD -> {
                        CloudSyncScreen(
                            activeProfile = activeProfile,
                            communityProfiles = communityProfiles,
                            onSyncCurrentToCloud = { viewModel.syncCurrentProfileToCloud() },
                            onImportCommunityProfile = { viewModel.importCommunityProfile(it) },
                            onExportJson = { viewModel.exportActiveProfileJson() },
                            onImportJson = { viewModel.importProfileJson(it) },
                            onNavigateBack = { currentTab = ScreenTab.HOME }
                        )
                    }
                }
            }
        }
    }
}

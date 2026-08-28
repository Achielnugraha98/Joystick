package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.model.*
import com.example.data.repository.CommunityProfile
import com.example.data.repository.ProfileRepository
import com.example.ui.components.ControllerInputState
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

class KeymapperViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: ProfileRepository

    val allProfiles: StateFlow<List<GameProfile>>
    val activeProfile: StateFlow<GameProfile?>

    private val _controllerInputState = MutableStateFlow(ControllerInputState())
    val controllerInputState: StateFlow<ControllerInputState> = _controllerInputState.asStateFlow()

    private val _isControllerConnected = MutableStateFlow(false)
    val isControllerConnected: StateFlow<Boolean> = _isControllerConnected.asStateFlow()

    private val _controllerName = MutableStateFlow("Simulasi Virtual")
    val controllerName: StateFlow<String> = _controllerName.asStateFlow()

    private val _isOverlayActive = MutableStateFlow(true)
    val isOverlayActive: StateFlow<Boolean> = _isOverlayActive.asStateFlow()

    private val _selectedMapping = MutableStateFlow<KeyMapping?>(null)
    val selectedMapping: StateFlow<KeyMapping?> = _selectedMapping.asStateFlow()

    private val _communityProfiles = MutableStateFlow<List<CommunityProfile>>(emptyList())
    val communityProfiles: StateFlow<List<CommunityProfile>> = _communityProfiles.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>()
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    private val _macroExecutionLog = MutableStateFlow<List<String>>(emptyList())
    val macroExecutionLog: StateFlow<List<String>> = _macroExecutionLog.asStateFlow()

    init {
        val db = AppDatabase.getDatabase(application)
        repository = ProfileRepository(db.profileDao())

        allProfiles = repository.allProfiles.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        activeProfile = repository.activeProfile.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

        viewModelScope.launch {
            repository.checkAndSeedDefaults()
            _communityProfiles.value = repository.getCommunityVaultProfiles()
            checkConnectedGamepads(application)
        }
    }

    fun checkConnectedGamepads(context: Context) {
        val deviceIds = InputDevice.getDeviceIds()
        var foundGamepad = false
        for (id in deviceIds) {
            val device = InputDevice.getDevice(id) ?: continue
            val sources = device.sources
            if ((sources and InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD ||
                (sources and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK
            ) {
                _isControllerConnected.value = true
                _controllerName.value = device.name ?: "Gamepad Terkoneksi"
                foundGamepad = true
                break
            }
        }
        if (!foundGamepad) {
            _isControllerConnected.value = false
            _controllerName.value = "Virtual Touch Pad"
        }
    }

    // Input Handling for Gamepad Controller
    fun onButtonPressed(button: GamepadButton) {
        val current = _controllerInputState.value.pressedButtons
        _controllerInputState.value = _controllerInputState.value.copy(
            pressedButtons = current + button
        )

        // Check if there is an associated macro or action
        activeProfile.value?.macros?.find { it.triggerButton == button }?.let { macro ->
            executeMacro(macro)
        }
    }

    fun onButtonReleased(button: GamepadButton) {
        val current = _controllerInputState.value.pressedButtons
        _controllerInputState.value = _controllerInputState.value.copy(
            pressedButtons = current - button
        )
    }

    fun onLeftStickMoved(x: Float, y: Float) {
        _controllerInputState.value = _controllerInputState.value.copy(
            leftStickX = x,
            leftStickY = y
        )
    }

    fun onRightStickMoved(x: Float, y: Float) {
        _controllerInputState.value = _controllerInputState.value.copy(
            rightStickX = x,
            rightStickY = y
        )
    }

    fun onLeftTriggerChanged(pressure: Float) {
        _controllerInputState.value = _controllerInputState.value.copy(
            leftTriggerPressure = pressure
        )
    }

    fun onRightTriggerChanged(pressure: Float) {
        _controllerInputState.value = _controllerInputState.value.copy(
            rightTriggerPressure = pressure
        )
    }

    // Physical Hardware Key Event Dispatcher
    fun handleKeyEvent(event: KeyEvent): Boolean {
        val isDown = event.action == KeyEvent.ACTION_DOWN
        val button = when (event.keyCode) {
            KeyEvent.KEYCODE_BUTTON_A -> GamepadButton.BUTTON_A
            KeyEvent.KEYCODE_BUTTON_B -> GamepadButton.BUTTON_B
            KeyEvent.KEYCODE_BUTTON_X -> GamepadButton.BUTTON_X
            KeyEvent.KEYCODE_BUTTON_Y -> GamepadButton.BUTTON_Y
            KeyEvent.KEYCODE_BUTTON_L1 -> GamepadButton.BUMPER_L1
            KeyEvent.KEYCODE_BUTTON_R1 -> GamepadButton.BUMPER_R1
            KeyEvent.KEYCODE_BUTTON_L2 -> GamepadButton.TRIGGER_L2
            KeyEvent.KEYCODE_BUTTON_R2 -> GamepadButton.TRIGGER_R2
            KeyEvent.KEYCODE_BUTTON_THUMBL -> GamepadButton.THUMB_L3
            KeyEvent.KEYCODE_BUTTON_THUMBR -> GamepadButton.THUMB_R3
            KeyEvent.KEYCODE_DPAD_UP -> GamepadButton.DPAD_UP
            KeyEvent.KEYCODE_DPAD_DOWN -> GamepadButton.DPAD_DOWN
            KeyEvent.KEYCODE_DPAD_LEFT -> GamepadButton.DPAD_LEFT
            KeyEvent.KEYCODE_DPAD_RIGHT -> GamepadButton.DPAD_RIGHT
            KeyEvent.KEYCODE_BUTTON_SELECT -> GamepadButton.BUTTON_SELECT
            KeyEvent.KEYCODE_BUTTON_START -> GamepadButton.BUTTON_START
            else -> null
        }

        if (button != null) {
            if (isDown) onButtonPressed(button) else onButtonReleased(button)
            return true
        }
        return false
    }

    fun handleMotionEvent(event: MotionEvent): Boolean {
        if ((event.source and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK) {
            val lsX = event.getAxisValue(MotionEvent.AXIS_X)
            val lsY = event.getAxisValue(MotionEvent.AXIS_Y)
            val rsX = event.getAxisValue(MotionEvent.AXIS_Z)
            val rsY = event.getAxisValue(MotionEvent.AXIS_RZ)
            val lt = event.getAxisValue(MotionEvent.AXIS_BRAKE)
            val rt = event.getAxisValue(MotionEvent.AXIS_GAS)

            onLeftStickMoved(lsX, lsY)
            onRightStickMoved(rsX, rsY)
            onLeftTriggerChanged(lt)
            onRightTriggerChanged(rt)
            return true
        }
        return false
    }

    // Profile Management
    fun selectActiveProfile(profile: GameProfile) {
        viewModelScope.launch {
            repository.setActiveProfile(profile.id)
            _toastMessage.emit("Profil ${profile.gameName} diaktifkan")
        }
    }

    fun createNewProfile(name: String, category: GameCategory) {
        viewModelScope.launch {
            val newProfile = GameProfile(
                id = UUID.randomUUID().toString(),
                gameName = name,
                packageName = "com.custom.game.${System.currentTimeMillis() % 1000}",
                category = category,
                isCurrentActive = true,
                keyMappings = listOf(
                    KeyMapping("k1", GamepadButton.STICK_LEFT, "Movement", ActionType.ANALOG_JOYSTICK, 0.2f, 0.7f),
                    KeyMapping("k2", GamepadButton.STICK_RIGHT, "Camera Look", ActionType.SWIPE_CAMERA, 0.78f, 0.5f),
                    KeyMapping("k3", GamepadButton.BUTTON_A, "Action 1", ActionType.SINGLE_TAP, 0.88f, 0.75f),
                    KeyMapping("k4", GamepadButton.TRIGGER_R2, "Primary Attack", ActionType.SINGLE_TAP, 0.88f, 0.60f)
                )
            )
            repository.setActiveProfile(newProfile.id)
            repository.saveProfile(newProfile)
            _toastMessage.emit("Profil baru dibuat: $name")
        }
    }

    fun duplicateProfile(profile: GameProfile) {
        viewModelScope.launch {
            val dup = repository.duplicateProfile(profile, "${profile.gameName} (Salinan)")
            repository.setActiveProfile(dup.id)
            _toastMessage.emit("Profil berhasil diduplikat")
        }
    }

    fun deleteProfile(profileId: String) {
        viewModelScope.launch {
            repository.deleteProfile(profileId)
            _toastMessage.emit("Profil dihapus")
        }
    }

    fun toggleOverlayService() {
        _isOverlayActive.value = !_isOverlayActive.value
        viewModelScope.launch {
            _toastMessage.emit(
                if (_isOverlayActive.value) "Overlay HUD Gamepad Aktif" else "Overlay HUD Dinonaktifkan"
            )
        }
    }

    // Key Mapping Editor operations
    fun selectKeyMapping(mapping: KeyMapping) {
        _selectedMapping.value = mapping
    }

    fun updateKeyMappingPosition(mappingId: String, x: Float, y: Float) {
        val current = activeProfile.value ?: return
        val updated = current.keyMappings.map {
            if (it.id == mappingId) it.copy(normalizedX = x, normalizedY = y) else it
        }
        saveCurrentProfile(current.copy(keyMappings = updated))
    }

    fun updateSelectedMapping(updatedMapping: KeyMapping) {
        val current = activeProfile.value ?: return
        val updated = current.keyMappings.map {
            if (it.id == updatedMapping.id) updatedMapping else it
        }
        _selectedMapping.value = updatedMapping
        saveCurrentProfile(current.copy(keyMappings = updated))
    }

    fun addNewKeyMapping(x: Float, y: Float) {
        val current = activeProfile.value ?: return
        val newId = "key_${UUID.randomUUID().toString().take(6)}"
        val newMapping = KeyMapping(
            id = newId,
            button = GamepadButton.BUTTON_X,
            actionName = "Custom Action",
            actionType = ActionType.SINGLE_TAP,
            normalizedX = x,
            normalizedY = y
        )
        val updated = current.keyMappings + newMapping
        _selectedMapping.value = newMapping
        saveCurrentProfile(current.copy(keyMappings = updated))
    }

    fun deleteKeyMapping(mappingId: String) {
        val current = activeProfile.value ?: return
        val updated = current.keyMappings.filter { it.id != mappingId }
        _selectedMapping.value = null
        saveCurrentProfile(current.copy(keyMappings = updated))
    }

    // Anti-Recoil Tuning
    fun updateAntiRecoilConfig(config: AntiRecoilConfig) {
        val current = activeProfile.value ?: return
        saveCurrentProfile(current.copy(antiRecoilConfig = config))
    }

    fun applyWeaponPreset(preset: WeaponRecoilPreset) {
        val current = activeProfile.value ?: return
        val updatedConfig = current.antiRecoilConfig.copy(
            selectedWeapon = preset.weaponName,
            verticalIntensity = preset.verticalPullSpeed,
            horizontalCorrection = preset.horizontalPullSpeed,
            delayMs = preset.startDelayMs
        )
        saveCurrentProfile(current.copy(antiRecoilConfig = updatedConfig))
        viewModelScope.launch {
            _toastMessage.emit("Preset Senjata ${preset.weaponName} Diterapkan")
        }
    }

    // Auto Aim Tuning
    fun updateAutoAimConfig(config: AutoAimConfig) {
        val current = activeProfile.value ?: return
        saveCurrentProfile(current.copy(autoAimConfig = config))
    }

    // Macro Sequence Operations
    fun saveMacro(macro: MacroSequence) {
        val current = activeProfile.value ?: return
        val exists = current.macros.any { it.id == macro.id }
        val updatedMacros = if (exists) {
            current.macros.map { if (it.id == macro.id) macro else it }
        } else {
            current.macros + macro
        }
        saveCurrentProfile(current.copy(macros = updatedMacros))
        viewModelScope.launch {
            _toastMessage.emit("Makro ${macro.name} Disimpan")
        }
    }

    fun deleteMacro(macroId: String) {
        val current = activeProfile.value ?: return
        val updatedMacros = current.macros.filter { it.id != macroId }
        saveCurrentProfile(current.copy(macros = updatedMacros))
        viewModelScope.launch {
            _toastMessage.emit("Makro Dihapus")
        }
    }

    fun executeMacro(macro: MacroSequence) {
        viewModelScope.launch {
            val logs = mutableListOf<String>()
            logs.add("▶ Memulai Makro [${macro.name}] (${macro.steps.size} Langkah)...")
            _macroExecutionLog.value = logs

            macro.steps.forEach { step ->
                kotlinx.coroutines.delay(step.durationMs)
                val stepLog = when (step.type) {
                    MacroStepType.TAP_COORDINATE -> "• Tap Koordinat (${(step.coordinateX * 100).toInt()}%, ${(step.coordinateY * 100).toInt()}%)"
                    MacroStepType.TOUCH_DOWN -> "• Sentuh Bawah di (${(step.coordinateX * 100).toInt()}%, ${(step.coordinateY * 100).toInt()}%)"
                    MacroStepType.TOUCH_UP -> "• Lepas Sentuhan"
                    MacroStepType.WAIT_DELAY -> "• Tunggu Jeda ${step.durationMs}ms"
                    MacroStepType.ANALOG_MOVE -> "• Geser Analog Vector (${(step.coordinateX * 100).toInt()}%)"
                    MacroStepType.KEY_PRESS -> "• Tekan Tombol ${step.targetButton?.codeName ?: "Key"}"
                }
                logs.add(stepLog)
                _macroExecutionLog.value = logs.takeLast(10)
            }
            logs.add("✔ Selesai Eksekusi Makro!")
            _macroExecutionLog.value = logs.takeLast(10)
        }
    }

    // Cloud Sync Operations
    fun syncCurrentProfileToCloud() {
        val current = activeProfile.value ?: return
        viewModelScope.launch {
            val updated = repository.syncProfileToCloud(current)
            _toastMessage.emit("Profil disinkronkan ke Cloud! Kode Berbagi: ${updated.cloudSyncId}")
        }
    }

    fun importCommunityProfile(community: CommunityProfile) {
        viewModelScope.launch {
            repository.saveProfile(community.profile)
            repository.setActiveProfile(community.profile.id)
            _toastMessage.emit("Profil Komunitas '${community.title}' Berhasil Diunduh & Diaktifkan")
        }
    }

    fun exportActiveProfileJson(): String {
        val current = activeProfile.value ?: return ""
        return repository.exportProfileToJson(current)
    }

    fun importProfileJson(json: String) {
        viewModelScope.launch {
            val result = repository.importProfileFromJson(json)
            result.onSuccess {
                repository.setActiveProfile(it.id)
                _toastMessage.emit("Profil ${it.gameName} Berhasil Diimpor!")
            }.onFailure {
                _toastMessage.emit("Gagal mengimpor: ${it.message}")
            }
        }
    }

    private fun saveCurrentProfile(profile: GameProfile) {
        viewModelScope.launch {
            repository.saveProfile(profile)
        }
    }
}

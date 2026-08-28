package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

enum class GameCategory {
    FPS, BATTLE_ROYALE, RPG, RACING, MOBA, FIGHTING, ACTION
}

enum class GamepadButton(val displayName: String, val codeName: String) {
    BUTTON_A("Button A", "A"),
    BUTTON_B("Button B", "B"),
    BUTTON_X("Button X", "X"),
    BUTTON_Y("Button Y", "Y"),
    DPAD_UP("D-Pad Up", "UP"),
    DPAD_DOWN("D-Pad Down", "DOWN"),
    DPAD_LEFT("D-Pad Left", "LEFT"),
    DPAD_RIGHT("D-Pad Right", "RIGHT"),
    BUMPER_L1("LB / L1", "L1"),
    BUMPER_R1("RB / R1", "R1"),
    TRIGGER_L2("LT / L2", "L2"),
    TRIGGER_R2("RT / R2", "R2"),
    THUMB_L3("L3 (Left Stick Click)", "L3"),
    THUMB_R3("R3 (Right Stick Click)", "R3"),
    STICK_LEFT("Left Analog (Movement)", "LS"),
    STICK_RIGHT("Right Analog (Aim/Look)", "RS"),
    BUTTON_SELECT("Select / Back", "SELECT"),
    BUTTON_START("Start / Menu", "START"),
    COMBO_L1_R1("L1 + R1 Combo", "L1+R1"),
    COMBO_L2_R2("L2 + R2 Combo", "L2+R2")
}

enum class ActionType(val label: String) {
    SINGLE_TAP("Single Tap"),
    RAPID_FIRE("Rapid Fire (Turbo)"),
    ANALOG_JOYSTICK("Analog Joystick"),
    SWIPE_CAMERA("Camera / Aim Swipe"),
    HOLD_ACTION("Continuous Hold"),
    MACRO_EXECUTE("Execute Macro Sequence")
}

@JsonClass(generateAdapter = true)
data class KeyMapping(
    val id: String,
    val button: GamepadButton,
    val actionName: String,
    val actionType: ActionType = ActionType.SINGLE_TAP,
    val normalizedX: Float, // 0.0 to 1.0 on screen
    val normalizedY: Float, // 0.0 to 1.0 on screen
    val radiusDp: Float = 44f,
    val rapidFireCps: Int = 12,
    val deadzonePercent: Float = 10f,
    val sensitivity: Float = 1.0f,
    val associatedMacroId: String? = null
)

@JsonClass(generateAdapter = true)
data class WeaponRecoilPreset(
    val weaponName: String,
    val verticalPullSpeed: Float, // px per tick (1 to 20)
    val horizontalPullSpeed: Float, // -10 to +10
    val startDelayMs: Long = 40,
    val compensationDurationMs: Long = 2000,
    val burstCompensation: Boolean = true,
    val dynamicCurve: Boolean = true
)

@JsonClass(generateAdapter = true)
data class AntiRecoilConfig(
    val enabled: Boolean = true,
    val selectedWeapon: String = "M416 (Balanced)",
    val verticalIntensity: Float = 12.5f, // 0 to 50
    val horizontalCorrection: Float = 0.0f, // -20 to +20
    val initialBurstCompensation: Float = 18.0f,
    val delayMs: Long = 35L,
    val gyroAssistEnabled: Boolean = true,
    val gyroSensitivity: Float = 1.2f,
    val presets: List<WeaponRecoilPreset> = listOf(
        WeaponRecoilPreset("M416 (Balanced)", verticalPullSpeed = 12.5f, horizontalPullSpeed = 1.0f, startDelayMs = 30),
        WeaponRecoilPreset("AKM / Beryl (Heavy)", verticalPullSpeed = 22.0f, horizontalPullSpeed = -2.5f, startDelayMs = 25),
        WeaponRecoilPreset("SMG / Vector (Fast)", verticalPullSpeed = 9.0f, horizontalPullSpeed = 0.5f, startDelayMs = 15),
        WeaponRecoilPreset("DMR Tap (Rapid Pull)", verticalPullSpeed = 16.0f, horizontalPullSpeed = 0.0f, startDelayMs = 10),
        WeaponRecoilPreset("Sniper Quick-Center", verticalPullSpeed = 28.0f, horizontalPullSpeed = 0.0f, startDelayMs = 0)
    )
)

enum class AimAssistMode(val displayName: String) {
    STICKY_FRICTION("Sticky Friction Zone"),
    MAGNETIC_PULL("Magnetic Snap & Lock"),
    ADS_STABILIZER("ADS Precision Stabilizer"),
    DYNAMIC_HEAD_TRACKER("Dynamic Headshot Angle")
}

@JsonClass(generateAdapter = true)
data class AutoAimConfig(
    val enabled: Boolean = true,
    val mode: AimAssistMode = AimAssistMode.STICKY_FRICTION,
    val fovRadiusDegree: Float = 35f, // 10 to 90 degrees
    val aimSmoothnessPercent: Float = 75f, // 10 to 100%
    val frictionStrength: Float = 60f, // slowdown over target
    val triggerOnAdsOnly: Boolean = true, // only active when ADS (L2) is held
    val triggerOnFire: Boolean = true,
    val dynamicTargetLock: Boolean = true,
    val crosshairStabilizer: Boolean = true
)

enum class MacroStepType {
    TOUCH_DOWN,
    TOUCH_UP,
    TAP_COORDINATE,
    WAIT_DELAY,
    ANALOG_MOVE,
    KEY_PRESS
}

@JsonClass(generateAdapter = true)
data class MacroStep(
    val stepOrder: Int,
    val type: MacroStepType,
    val targetButton: GamepadButton? = null,
    val coordinateX: Float = 0.5f,
    val coordinateY: Float = 0.5f,
    val durationMs: Long = 50L,
    val note: String = ""
)

@JsonClass(generateAdapter = true)
data class MacroSequence(
    val id: String,
    val name: String,
    val triggerButton: GamepadButton,
    val description: String,
    val loopCount: Int = 1, // 0 = infinite while held
    val repeatWhileHeld: Boolean = false,
    val steps: List<MacroStep> = emptyList(),
    val isPreset: Boolean = false
)

@Entity(tableName = "game_profiles")
@TypeConverters(Converters::class)
data class GameProfile(
    @PrimaryKey val id: String,
    val gameName: String,
    val packageName: String,
    val category: GameCategory,
    val isCurrentActive: Boolean = false,
    val lastModifiedTimestamp: Long = System.currentTimeMillis(),
    val cloudSyncId: String? = null,
    val isCloudSynced: Boolean = false,
    val author: String = "You",
    val description: String = "",
    val keyMappings: List<KeyMapping>,
    val antiRecoilConfig: AntiRecoilConfig = AntiRecoilConfig(),
    val autoAimConfig: AutoAimConfig = AutoAimConfig(),
    val macros: List<MacroSequence> = emptyList(),
    val sensitivityOverall: Float = 1.0f
)

class Converters {
    private val moshi: Moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    @TypeConverter
    fun fromKeyMappingList(list: List<KeyMapping>): String {
        val type = Types.newParameterizedType(List::class.java, KeyMapping::class.java)
        return moshi.adapter<List<KeyMapping>>(type).toJson(list)
    }

    @TypeConverter
    fun toKeyMappingList(json: String?): List<KeyMapping> {
        if (json.isNullOrEmpty()) return emptyList()
        val type = Types.newParameterizedType(List::class.java, KeyMapping::class.java)
        return moshi.adapter<List<KeyMapping>>(type).fromJson(json) ?: emptyList()
    }

    @TypeConverter
    fun fromAntiRecoil(config: AntiRecoilConfig): String {
        return moshi.adapter(AntiRecoilConfig::class.java).toJson(config)
    }

    @TypeConverter
    fun toAntiRecoil(json: String?): AntiRecoilConfig {
        if (json.isNullOrEmpty()) return AntiRecoilConfig()
        return moshi.adapter(AntiRecoilConfig::class.java).fromJson(json) ?: AntiRecoilConfig()
    }

    @TypeConverter
    fun fromAutoAim(config: AutoAimConfig): String {
        return moshi.adapter(AutoAimConfig::class.java).toJson(config)
    }

    @TypeConverter
    fun toAutoAim(json: String?): AutoAimConfig {
        if (json.isNullOrEmpty()) return AutoAimConfig()
        return moshi.adapter(AutoAimConfig::class.java).fromJson(json) ?: AutoAimConfig()
    }

    @TypeConverter
    fun fromMacroList(list: List<MacroSequence>): String {
        val type = Types.newParameterizedType(List::class.java, MacroSequence::class.java)
        return moshi.adapter<List<MacroSequence>>(type).toJson(list)
    }

    @TypeConverter
    fun toMacroList(json: String?): List<MacroSequence> {
        if (json.isNullOrEmpty()) return emptyList()
        val type = Types.newParameterizedType(List::class.java, MacroSequence::class.java)
        return moshi.adapter<List<MacroSequence>>(type).fromJson(json) ?: emptyList()
    }
}

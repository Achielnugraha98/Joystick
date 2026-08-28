package com.example.data.repository

import com.example.data.db.ProfileDao
import com.example.data.model.*
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import java.util.UUID

data class CommunityProfile(
    val shareCode: String,
    val title: String,
    val author: String,
    val downloads: Int,
    val rating: Float,
    val category: GameCategory,
    val description: String,
    val profile: GameProfile
)

class ProfileRepository(private val dao: ProfileDao) {
    val allProfiles: Flow<List<GameProfile>> = dao.getAllProfiles()
    val activeProfile: Flow<GameProfile?> = dao.getActiveProfile()

    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    suspend fun checkAndSeedDefaults() {
        if (dao.getProfileCount() == 0) {
            val defaults = createDefaultGameProfiles()
            dao.insertAll(defaults)
        }
    }

    suspend fun saveProfile(profile: GameProfile) {
        dao.insertProfile(profile.copy(lastModifiedTimestamp = System.currentTimeMillis()))
    }

    suspend fun setActiveProfile(profileId: String) {
        dao.clearActiveFlag()
        dao.setActiveProfileById(profileId)
    }

    suspend fun deleteProfile(profileId: String) {
        dao.deleteProfileById(profileId)
    }

    suspend fun duplicateProfile(source: GameProfile, newName: String): GameProfile {
        val newProfile = source.copy(
            id = UUID.randomUUID().toString(),
            gameName = newName,
            isCurrentActive = false,
            lastModifiedTimestamp = System.currentTimeMillis(),
            isCloudSynced = false,
            cloudSyncId = null
        )
        dao.insertProfile(newProfile)
        return newProfile
    }

    suspend fun syncProfileToCloud(profile: GameProfile): GameProfile {
        val cloudId = profile.cloudSyncId ?: "NX-${(1000..9999).random()}"
        val updated = profile.copy(
            cloudSyncId = cloudId,
            isCloudSynced = true,
            lastModifiedTimestamp = System.currentTimeMillis()
        )
        dao.insertProfile(updated)
        return updated
    }

    fun exportProfileToJson(profile: GameProfile): String {
        val adapter = moshi.adapter(GameProfile::class.java).indent("  ")
        return adapter.toJson(profile)
    }

    suspend fun importProfileFromJson(json: String): Result<GameProfile> {
        return try {
            val adapter = moshi.adapter(GameProfile::class.java)
            val parsed = adapter.fromJson(json) ?: throw IllegalArgumentException("JSON tidak valid")
            val newProfile = parsed.copy(
                id = UUID.randomUUID().toString(),
                isCurrentActive = false,
                lastModifiedTimestamp = System.currentTimeMillis()
            )
            dao.insertProfile(newProfile)
            Result.success(newProfile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getCommunityVaultProfiles(): List<CommunityProfile> {
        val pubg = createPubgProfile()
        val ff = createFreeFireProfile()
        val cod = createCodProfile()
        val genshin = createGenshinProfile()

        return listOf(
            CommunityProfile(
                shareCode = "NX-7721",
                title = "Shroud Ultra Anti-Recoil (M416 Zero Drift)",
                author = "FaZe_AimMaster",
                downloads = 14230,
                rating = 4.9f,
                category = GameCategory.BATTLE_ROYALE,
                description = "Konfigurasi anti-recoil presisi tinggi dengan pull-down bertahap untuk senjata assault rifle.",
                profile = pubg.copy(
                    id = UUID.randomUUID().toString(),
                    gameName = "PUBG Mobile (Shroud Zero-Recoil)",
                    antiRecoilConfig = pubg.antiRecoilConfig.copy(
                        verticalIntensity = 15.2f,
                        horizontalCorrection = 0.5f
                    )
                )
            ),
            CommunityProfile(
                shareCode = "NX-8890",
                title = "Ruok Headshot Auto-Lock Friction",
                author = "Ruok999_ID",
                downloads = 28910,
                rating = 5.0f,
                category = GameCategory.BATTLE_ROYALE,
                description = "Preset auto-aim friction zone + quick drag headshot assist dengan makro jump-shot.",
                profile = ff.copy(
                    id = UUID.randomUUID().toString(),
                    gameName = "Free Fire (Ruok Headshot Mod)",
                    autoAimConfig = ff.autoAimConfig.copy(
                        fovRadiusDegree = 42f,
                        frictionStrength = 75f,
                        aimSmoothnessPercent = 85f
                    )
                )
            ),
            CommunityProfile(
                shareCode = "NX-3342",
                title = "COD Mobile Ranked Quickscope + DropShot",
                author = "Optic_Sniper",
                downloads = 9810,
                rating = 4.8f,
                category = GameCategory.FPS,
                description = "Dukungan makro instan Quick-Scope L2+R2 dan Drop-Shot prone otomatis saat menembak.",
                profile = cod.copy(
                    id = UUID.randomUUID().toString(),
                    gameName = "COD Mobile (Ranked Quickscope)"
                )
            ),
            CommunityProfile(
                shareCode = "NX-4419",
                title = "Genshin Abyss Combo Rotator",
                author = "TeyvatGod",
                downloads = 6540,
                rating = 4.7f,
                category = GameCategory.RPG,
                description = "Pemetaan tombol fleksibel untuk rotasi skill elemental cepat & burst animasi cancel.",
                profile = genshin.copy(
                    id = UUID.randomUUID().toString(),
                    gameName = "Genshin Impact (Abyss Speedrun)"
                )
            )
        )
    }

    companion object {
        fun createPubgProfile(): GameProfile {
            val mappings = listOf(
                KeyMapping("k1", GamepadButton.STICK_LEFT, "Movement Joystick", ActionType.ANALOG_JOYSTICK, 0.18f, 0.72f, radiusDp = 58f),
                KeyMapping("k2", GamepadButton.STICK_RIGHT, "Aim / Camera Look", ActionType.SWIPE_CAMERA, 0.78f, 0.45f, radiusDp = 70f),
                KeyMapping("k3", GamepadButton.TRIGGER_R2, "Fire / Shoot", ActionType.SINGLE_TAP, 0.88f, 0.68f),
                KeyMapping("k4", GamepadButton.TRIGGER_L2, "Aim Down Sights (ADS)", ActionType.SINGLE_TAP, 0.88f, 0.38f),
                KeyMapping("k5", GamepadButton.BUTTON_A, "Jump / Vault", ActionType.SINGLE_TAP, 0.92f, 0.84f),
                KeyMapping("k6", GamepadButton.BUTTON_B, "Crouch", ActionType.SINGLE_TAP, 0.80f, 0.84f),
                KeyMapping("k7", GamepadButton.BUTTON_X, "Reload Weapon", ActionType.SINGLE_TAP, 0.72f, 0.70f),
                KeyMapping("k8", GamepadButton.BUTTON_Y, "Prone", ActionType.SINGLE_TAP, 0.84f, 0.94f),
                KeyMapping("k9", GamepadButton.BUMPER_L1, "Lean Left (Peek)", ActionType.SINGLE_TAP, 0.32f, 0.38f),
                KeyMapping("k10", GamepadButton.BUMPER_R1, "Lean Right (Peek)", ActionType.SINGLE_TAP, 0.38f, 0.38f),
                KeyMapping("k11", GamepadButton.DPAD_UP, "Heal / Medkit", ActionType.SINGLE_TAP, 0.28f, 0.88f),
                KeyMapping("k12", GamepadButton.DPAD_RIGHT, "Grenade / Smoke", ActionType.SINGLE_TAP, 0.36f, 0.88f)
            )

            val macros = listOf(
                MacroSequence(
                    id = "m_pubg_drop",
                    name = "Instant Drop Shot",
                    triggerButton = GamepadButton.COMBO_L2_R2,
                    description = "Otomatis menekan Prone (Y) lalu Tembak (R2) secara sinkron dalam 20ms.",
                    repeatWhileHeld = false,
                    isPreset = true,
                    steps = listOf(
                        MacroStep(1, MacroStepType.TAP_COORDINATE, coordinateX = 0.84f, coordinateY = 0.94f, durationMs = 20, note = "Tap Prone"),
                        MacroStep(2, MacroStepType.WAIT_DELAY, durationMs = 35, note = "Wait Prone Animation"),
                        MacroStep(3, MacroStepType.TOUCH_DOWN, coordinateX = 0.88f, coordinateY = 0.68f, durationMs = 400, note = "Fire Hold")
                    )
                ),
                MacroSequence(
                    id = "m_pubg_turbo",
                    name = "Rapid Single-Tap Turbo (M16A4/DMR)",
                    triggerButton = GamepadButton.BUMPER_R1,
                    description = "Menembakkan senjata single-tap / burst menjadi full auto (15 peluru/detik).",
                    repeatWhileHeld = true,
                    isPreset = true,
                    steps = listOf(
                        MacroStep(1, MacroStepType.TOUCH_DOWN, coordinateX = 0.88f, coordinateY = 0.68f, durationMs = 30, note = "Tap"),
                        MacroStep(2, MacroStepType.TOUCH_UP, coordinateX = 0.88f, coordinateY = 0.68f, durationMs = 35, note = "Release")
                    )
                )
            )

            return GameProfile(
                id = "pubg_mobile_default",
                gameName = "PUBG Mobile Tactical",
                packageName = "com.tencent.ig",
                category = GameCategory.BATTLE_ROYALE,
                isCurrentActive = true,
                author = "Nexus System",
                description = "Pengaturan standar turnamen e-sports dengan kalibrasi Anti-Recoil M416 dan Smart Sticky Crosshair.",
                keyMappings = mappings,
                antiRecoilConfig = AntiRecoilConfig(
                    enabled = true,
                    selectedWeapon = "M416 (Balanced)",
                    verticalIntensity = 13.5f,
                    horizontalCorrection = 0.2f,
                    initialBurstCompensation = 18.0f
                ),
                autoAimConfig = AutoAimConfig(
                    enabled = true,
                    mode = AimAssistMode.STICKY_FRICTION,
                    fovRadiusDegree = 32f,
                    frictionStrength = 65f,
                    aimSmoothnessPercent = 75f
                ),
                macros = macros
            )
        }

        fun createFreeFireProfile(): GameProfile {
            val mappings = listOf(
                KeyMapping("ff1", GamepadButton.STICK_LEFT, "Movement Joystick", ActionType.ANALOG_JOYSTICK, 0.16f, 0.74f, radiusDp = 56f),
                KeyMapping("ff2", GamepadButton.STICK_RIGHT, "Aim Look", ActionType.SWIPE_CAMERA, 0.75f, 0.50f, radiusDp = 68f),
                KeyMapping("ff3", GamepadButton.TRIGGER_R2, "Fire Button (Drag Headshot)", ActionType.SINGLE_TAP, 0.86f, 0.70f),
                KeyMapping("ff4", GamepadButton.TRIGGER_L2, "Scope In", ActionType.SINGLE_TAP, 0.88f, 0.42f),
                KeyMapping("ff5", GamepadButton.BUTTON_A, "Jump", ActionType.SINGLE_TAP, 0.92f, 0.82f),
                KeyMapping("ff6", GamepadButton.BUTTON_B, "Crouch", ActionType.SINGLE_TAP, 0.80f, 0.82f),
                KeyMapping("ff7", GamepadButton.BUTTON_X, "Active Skill (Alok/Chronos)", ActionType.SINGLE_TAP, 0.65f, 0.72f),
                KeyMapping("ff8", GamepadButton.BUTTON_Y, "Gloo Wall Instant", ActionType.SINGLE_TAP, 0.32f, 0.75f)
            )

            val macros = listOf(
                MacroSequence(
                    id = "m_ff_drag",
                    name = "Auto Drag Headshot Flick",
                    triggerButton = GamepadButton.TRIGGER_R2,
                    description = "Menekan tembak sambil melakukan swipe ke atas 12% secara otomatis untuk headshot.",
                    repeatWhileHeld = false,
                    isPreset = true,
                    steps = listOf(
                        MacroStep(1, MacroStepType.TOUCH_DOWN, coordinateX = 0.86f, coordinateY = 0.70f, durationMs = 25, note = "Press Shoot"),
                        MacroStep(2, MacroStepType.TAP_COORDINATE, coordinateX = 0.86f, coordinateY = 0.58f, durationMs = 50, note = "Up Flick Drag"),
                        MacroStep(3, MacroStepType.TOUCH_UP, coordinateX = 0.86f, coordinateY = 0.58f, durationMs = 20, note = "Release")
                    )
                ),
                MacroSequence(
                    id = "m_ff_gloo",
                    name = "Instant Sit + Gloo Wall",
                    triggerButton = GamepadButton.BUTTON_Y,
                    description = "Jongkok (Crouch) + pasang Gloo Wall dalam 1 klik kilat.",
                    repeatWhileHeld = false,
                    isPreset = true,
                    steps = listOf(
                        MacroStep(1, MacroStepType.TAP_COORDINATE, coordinateX = 0.80f, coordinateY = 0.82f, durationMs = 20, note = "Crouch"),
                        MacroStep(2, MacroStepType.TAP_COORDINATE, coordinateX = 0.32f, coordinateY = 0.75f, durationMs = 30, note = "Select Gloo"),
                        MacroStep(3, MacroStepType.TAP_COORDINATE, coordinateX = 0.86f, coordinateY = 0.70f, durationMs = 25, note = "Place Wall")
                    )
                )
            )

            return GameProfile(
                id = "free_fire_default",
                gameName = "Free Fire MAX Pro",
                packageName = "com.dts.freefiremax",
                category = GameCategory.BATTLE_ROYALE,
                isCurrentActive = false,
                author = "Nexus System",
                description = "Konfigurasi khusus untuk drag headshot otomatis dan penempatan dinding Gloo instan.",
                keyMappings = mappings,
                antiRecoilConfig = AntiRecoilConfig(
                    enabled = true,
                    verticalIntensity = 10.0f,
                    horizontalCorrection = 0.0f
                ),
                autoAimConfig = AutoAimConfig(
                    enabled = true,
                    mode = AimAssistMode.DYNAMIC_HEAD_TRACKER,
                    fovRadiusDegree = 45f,
                    frictionStrength = 70f,
                    aimSmoothnessPercent = 80f
                ),
                macros = macros
            )
        }

        fun createCodProfile(): GameProfile {
            val mappings = listOf(
                KeyMapping("cod1", GamepadButton.STICK_LEFT, "Movement", ActionType.ANALOG_JOYSTICK, 0.16f, 0.72f),
                KeyMapping("cod2", GamepadButton.STICK_RIGHT, "Aim", ActionType.SWIPE_CAMERA, 0.78f, 0.48f),
                KeyMapping("cod3", GamepadButton.TRIGGER_R2, "Fire", ActionType.SINGLE_TAP, 0.88f, 0.65f),
                KeyMapping("cod4", GamepadButton.TRIGGER_L2, "ADS Scope", ActionType.SINGLE_TAP, 0.88f, 0.35f),
                KeyMapping("cod5", GamepadButton.BUTTON_A, "Jump", ActionType.SINGLE_TAP, 0.90f, 0.82f),
                KeyMapping("cod6", GamepadButton.BUTTON_B, "Slide / Crouch", ActionType.SINGLE_TAP, 0.80f, 0.82f),
                KeyMapping("cod7", GamepadButton.BUTTON_X, "Reload", ActionType.SINGLE_TAP, 0.70f, 0.68f)
            )

            val macros = listOf(
                MacroSequence(
                    id = "m_cod_quickscope",
                    name = "Instant Sniper Quickscope",
                    triggerButton = GamepadButton.TRIGGER_L2,
                    description = "Buka ADS scope lalu tembak tepat saat crosshair fokus maksimal (180ms).",
                    repeatWhileHeld = false,
                    isPreset = true,
                    steps = listOf(
                        MacroStep(1, MacroStepType.TOUCH_DOWN, coordinateX = 0.88f, coordinateY = 0.35f, durationMs = 180, note = "Scope ADS"),
                        MacroStep(2, MacroStepType.TAP_COORDINATE, coordinateX = 0.88f, coordinateY = 0.65f, durationMs = 30, note = "Fire"),
                        MacroStep(3, MacroStepType.TOUCH_UP, coordinateX = 0.88f, coordinateY = 0.35f, durationMs = 20, note = "Un-scope")
                    )
                ),
                MacroSequence(
                    id = "m_cod_slidecancel",
                    name = "Slide Cancel Sprint",
                    triggerButton = GamepadButton.BUTTON_B,
                    description = "Slide lalu langsung cancel dengan jump untuk kecepatan mobilitas maksimal.",
                    repeatWhileHeld = false,
                    isPreset = true,
                    steps = listOf(
                        MacroStep(1, MacroStepType.TAP_COORDINATE, coordinateX = 0.80f, coordinateY = 0.82f, durationMs = 80, note = "Slide"),
                        MacroStep(2, MacroStepType.TAP_COORDINATE, coordinateX = 0.90f, coordinateY = 0.82f, durationMs = 40, note = "Cancel Jump")
                    )
                )
            )

            return GameProfile(
                id = "cod_mobile_default",
                gameName = "Call of Duty Mobile",
                packageName = "com.activision.callofduty.shooter",
                category = GameCategory.FPS,
                isCurrentActive = false,
                author = "Nexus System",
                description = "Konfigurasi Sniper Quick-Scope dan Slide-Cancel untuk mode multiplayer ranked.",
                keyMappings = mappings,
                antiRecoilConfig = AntiRecoilConfig(
                    enabled = true,
                    verticalIntensity = 14.0f,
                    horizontalCorrection = -0.5f
                ),
                autoAimConfig = AutoAimConfig(
                    enabled = true,
                    mode = AimAssistMode.ADS_STABILIZER,
                    fovRadiusDegree = 30f,
                    frictionStrength = 60f
                ),
                macros = macros
            )
        }

        fun createGenshinProfile(): GameProfile {
            val mappings = listOf(
                KeyMapping("g1", GamepadButton.STICK_LEFT, "Walk / Run", ActionType.ANALOG_JOYSTICK, 0.18f, 0.75f),
                KeyMapping("g2", GamepadButton.STICK_RIGHT, "Camera Rotate", ActionType.SWIPE_CAMERA, 0.75f, 0.45f),
                KeyMapping("g3", GamepadButton.BUTTON_B, "Normal Attack", ActionType.SINGLE_TAP, 0.88f, 0.76f),
                KeyMapping("g4", GamepadButton.BUTTON_Y, "Elemental Skill (E)", ActionType.SINGLE_TAP, 0.78f, 0.62f),
                KeyMapping("g5", GamepadButton.BUTTON_X, "Elemental Burst (Q)", ActionType.SINGLE_TAP, 0.88f, 0.52f),
                KeyMapping("g6", GamepadButton.TRIGGER_R2, "Sprint / Dash", ActionType.SINGLE_TAP, 0.94f, 0.86f),
                KeyMapping("g7", GamepadButton.BUTTON_A, "Jump", ActionType.SINGLE_TAP, 0.94f, 0.68f),
                KeyMapping("g8", GamepadButton.DPAD_UP, "Character 1", ActionType.SINGLE_TAP, 0.94f, 0.18f),
                KeyMapping("g9", GamepadButton.DPAD_RIGHT, "Character 2", ActionType.SINGLE_TAP, 0.94f, 0.28f),
                KeyMapping("g10", GamepadButton.DPAD_DOWN, "Character 3", ActionType.SINGLE_TAP, 0.94f, 0.38f),
                KeyMapping("g11", GamepadButton.DPAD_LEFT, "Character 4", ActionType.SINGLE_TAP, 0.94f, 0.48f)
            )

            return GameProfile(
                id = "genshin_impact_default",
                gameName = "Genshin Impact",
                packageName = "com.miHoYo.GenshinImpact",
                category = GameCategory.RPG,
                isCurrentActive = false,
                author = "Nexus System",
                description = "Pemetaan lengkap karakter switch via D-Pad dan cast elemental skill responsif.",
                keyMappings = mappings,
                antiRecoilConfig = AntiRecoilConfig(enabled = false),
                autoAimConfig = AutoAimConfig(enabled = false),
                macros = emptyList()
            )
        }

        fun createDefaultGameProfiles(): List<GameProfile> {
            return listOf(
                createPubgProfile(),
                createFreeFireProfile(),
                createCodProfile(),
                createGenshinProfile()
            )
        }
    }
}

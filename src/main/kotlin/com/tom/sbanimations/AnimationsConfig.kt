package com.tom.sbanimations

import com.google.gson.GsonBuilder
import net.fabricmc.loader.api.FabricLoader
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption

data class AnimationsData(
    var schemaVersion: Int = 1,
    var enabled: Boolean = true,
    var size: Float = 0.5f,
    var x: Float = 0.0f,
    var y: Float = 0.0f,
    var z: Float = -0.15f,
    var yaw: Float = 0.0f,
    var pitch: Float = 0.0f,
    var roll: Float = 0.0f,
    var ignoreHaste: Boolean = true,
    var speed: Int = 6,
    var disableReSwing: Boolean = false,
    var noEquipReset: Boolean = true,
    var noSwing: Boolean = true,
    var updateChannel: String = "stable"
)

object AnimationsConfig {
    private val gson = GsonBuilder().setPrettyPrinting().create()
    private val configPath: Path by lazy { FabricLoader.getInstance().configDir.resolve("sb-animations.json") }

    @Volatile
    var data = AnimationsData()
        private set

    // Accesseurs rapides pour les mixins Java sans allocation
    @JvmStatic val isActive get() = data.enabled
    @JvmStatic val size get() = data.size
    @JvmStatic val x get() = data.x
    @JvmStatic val y get() = data.y
    @JvmStatic val z get() = data.z
    @JvmStatic val yaw get() = data.yaw
    @JvmStatic val pitch get() = data.pitch
    @JvmStatic val roll get() = data.roll
    @JvmStatic val ignoreHaste get() = data.ignoreHaste
    @JvmStatic val speed get() = data.speed
    @JvmStatic val shouldNotSwing get() = data.enabled && data.disableReSwing
    @JvmStatic val shouldNoEquipReset get() = data.enabled && data.noEquipReset
    @JvmStatic val shouldStopSwing get() = data.enabled && data.noSwing

    fun load() {
        data = loadFromPath(configPath)
    }

    internal fun loadFromPath(path: Path): AnimationsData {
        if (!Files.exists(path)) {
            saveToPath(path, AnimationsData())
            return AnimationsData()
        }
        val parsed = runCatching {
            val raw = Files.readString(path, StandardCharsets.UTF_8)
            parse(raw)
        }.getOrNull()
        if (parsed != null) return parsed

        runCatching {
            Files.copy(path, path.resolveSibling("${path.fileName}.corrupt.bak"), StandardCopyOption.REPLACE_EXISTING)
        }
        return AnimationsData()
    }

    internal fun parse(raw: String): AnimationsData? = runCatching {
        val loaded = gson.fromJson(raw, AnimationsData::class.java) ?: return null
        val channel: String? = loaded.updateChannel
        val safeSize = if (loaded.size.isFinite()) loaded.size.coerceIn(0.1f, 3.0f) else 0.5f
        AnimationsData(
            schemaVersion = 1,
            enabled = loaded.enabled,
            size = safeSize,
            x = if (loaded.x.isFinite()) loaded.x.coerceIn(-2.0f, 2.0f) else 0.0f,
            y = if (loaded.y.isFinite()) loaded.y.coerceIn(-2.0f, 2.0f) else 0.0f,
            z = if (loaded.z.isFinite()) loaded.z.coerceIn(-2.0f, 2.0f) else -0.15f,
            yaw = if (loaded.yaw.isFinite()) loaded.yaw else 0.0f,
            pitch = if (loaded.pitch.isFinite()) loaded.pitch else 0.0f,
            roll = if (loaded.roll.isFinite()) loaded.roll else 0.0f,
            ignoreHaste = loaded.ignoreHaste,
            speed = loaded.speed.coerceIn(0, 32),
            disableReSwing = loaded.disableReSwing,
            noEquipReset = loaded.noEquipReset,
            noSwing = loaded.noSwing,
            updateChannel = if (channel.isNullOrBlank()) "stable" else channel
        )
    }.getOrNull()

    fun save() {
        saveToPath(configPath, data)
    }

    internal fun saveToPath(path: Path, cfg: AnimationsData) {
        runCatching {
            Files.createDirectories(path.parent)
            Files.writeString(path, gson.toJson(cfg), StandardCharsets.UTF_8)
        }
    }

    fun isBetaChannel(): Boolean = data.updateChannel.equals("beta", ignoreCase = true)

    fun toggleUpdateChannel(): String {
        data.updateChannel = if (isBetaChannel()) "stable" else "beta"
        save()
        return data.updateChannel
    }

    fun resetToVanilla() {
        data = AnimationsData(
            enabled = true,
            size = 1.0f,
            x = 0.0f,
            y = 0.0f,
            z = 0.0f,
            yaw = 0.0f,
            pitch = 0.0f,
            roll = 0.0f,
            ignoreHaste = false,
            speed = 6,
            disableReSwing = false,
            noEquipReset = false,
            noSwing = false,
            updateChannel = data.updateChannel
        )
        save()
    }
}

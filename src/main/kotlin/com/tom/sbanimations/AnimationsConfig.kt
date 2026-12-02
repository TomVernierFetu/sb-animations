package com.tom.sbanimations

import com.google.gson.GsonBuilder
import net.fabricmc.loader.api.FabricLoader
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path

data class AnimationsData(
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
    private val configPath: Path = FabricLoader.getInstance().configDir.resolve("sb-animations.json")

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
        if (!Files.exists(configPath)) {
            save()
            return
        }
        runCatching {
            val raw = Files.readString(configPath, StandardCharsets.UTF_8)
            gson.fromJson(raw, AnimationsData::class.java)?.let { data = it }
        }
    }

    fun save() {
        runCatching {
            Files.createDirectories(configPath.parent)
            Files.writeString(configPath, gson.toJson(data), StandardCharsets.UTF_8)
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

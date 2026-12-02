package com.tom.sbanimations

import com.tom.sbanimations.ui.ConfigCategory
import com.tom.sbanimations.ui.ConfigNode
import com.tom.sbanimations.ui.ConfigOption
import com.tom.sbanimations.ui.ModConfigScreen
import com.tom.sbanimations.ui.ModMainScreen
import com.tom.sbanimations.ui.ModUiMeta
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.Screen

object AnimationsScreens {
    private val meta = ModUiMeta(
        modId = "sb-animations",
        title = "SB Animations",
        accentColor = 0xFF55FFFF.toInt(),
        repoUrl = "https://github.com/TomVernierFetu/sb-animations",
        configTarget = "sb-animations.json",
        tips = listOf(
            "Type /anim for this menu or /anim config to jump straight to settings.",
            "Right-click any slider to reset it to its default value.",
            "Quick-adjust values with /anim size <val> or /anim speed <val>.",
            "Standalone Fabric 26.2 mod with zero Odin dependency."
        ),
        statusProvider = {
            val d = AnimationsConfig.data
            val state = if (d.enabled) "§aEnabled" else "§cDisabled"
            "§7Status: $state"
        },
        onCheckUpdate = { onResult -> AutoUpdater.checkAsync(onResult) }
    )

    fun createMainScreen(parent: Screen?): Screen =
        ModMainScreen(parent, meta) { main -> createConfigScreen(main) }

    fun createConfigScreen(parent: Screen?): Screen {
        var updateBadge = AutoUpdater.downloadedVersion?.let { "Update $it ready" } ?: currentVersion()

        val categories = listOf(
            ConfigCategory(
                id = "general",
                name = "General",
                nodes = listOf(
                    ConfigNode.Option(
                        ConfigOption.Action(
                            title = "SB Animations Main Menu",
                            description = "Open the main screen with GitHub links, folders and tips.",
                            buttonLabel = { "Open" },
                            onPress = {
                                val mc = Minecraft.getInstance()
                                if (parent is ModMainScreen) {
                                    mc.gui.setScreen(parent)
                                } else {
                                    mc.gui.setScreen(createMainScreen(parent))
                                }
                            }
                        )
                    ),
                    ConfigNode.Option(
                        ConfigOption.Toggle(
                            title = "Enable SB Animations",
                            description = "Enable or disable all custom first-person hand & swing animations.",
                            getter = { AnimationsConfig.data.enabled },
                            setter = { AnimationsConfig.data.enabled = it }
                        )
                    ),
                    ConfigNode.Option(
                        ConfigOption.Action(
                            title = "Reset to Vanilla",
                            description = "Reset all offsets, rotations and swing speeds back to Vanilla.",
                            buttonLabel = { "Reset" },
                            onPress = { AnimationsConfig.resetToVanilla() }
                        )
                    )
                )
            ),
            ConfigCategory(
                id = "viewmodel",
                name = "Viewmodel",
                nodes = listOf(
                    ConfigNode.Group(
                        id = "position",
                        title = "Scale & Position",
                        defaultExpanded = true,
                        children = listOf(
                            ConfigNode.Option(
                                ConfigOption.FloatSlider(
                                    title = "Size",
                                    description = "Held item scale in first person (right-click to reset to 0.50).",
                                    min = 0.1f,
                                    max = 3.0f,
                                    step = 0.05f,
                                    defaultValue = 0.5f,
                                    getter = { AnimationsConfig.data.size },
                                    setter = { AnimationsConfig.data.size = it }
                                )
                            ),
                            ConfigNode.Option(
                                ConfigOption.FloatSlider(
                                    title = "Position X",
                                    description = "Horizontal offset of the held item (left / right).",
                                    min = -2.5f,
                                    max = 1.5f,
                                    step = 0.05f,
                                    defaultValue = 0.0f,
                                    getter = { AnimationsConfig.data.x },
                                    setter = { AnimationsConfig.data.x = it }
                                )
                            ),
                            ConfigNode.Option(
                                ConfigOption.FloatSlider(
                                    title = "Position Y",
                                    description = "Vertical offset of the held item (up / down).",
                                    min = -1.5f,
                                    max = 1.5f,
                                    step = 0.05f,
                                    defaultValue = 0.0f,
                                    getter = { AnimationsConfig.data.y },
                                    setter = { AnimationsConfig.data.y = it }
                                )
                            ),
                            ConfigNode.Option(
                                ConfigOption.FloatSlider(
                                    title = "Position Z",
                                    description = "Depth offset of the held item (closer or farther from camera).",
                                    min = -1.5f,
                                    max = 3.0f,
                                    step = 0.05f,
                                    defaultValue = -0.15f,
                                    getter = { AnimationsConfig.data.z },
                                    setter = { AnimationsConfig.data.z = it }
                                )
                            )
                        )
                    ),
                    ConfigNode.Group(
                        id = "rotation",
                        title = "Rotation",
                        defaultExpanded = true,
                        children = listOf(
                            ConfigNode.Option(
                                ConfigOption.FloatSlider(
                                    title = "Yaw",
                                    description = "Horizontal rotation (left / right) of the held item in degrees.",
                                    min = -180f,
                                    max = 180f,
                                    step = 1f,
                                    defaultValue = 0.0f,
                                    getter = { AnimationsConfig.data.yaw },
                                    setter = { AnimationsConfig.data.yaw = it }
                                )
                            ),
                            ConfigNode.Option(
                                ConfigOption.FloatSlider(
                                    title = "Pitch",
                                    description = "Forward / backward tilt of the held item in degrees.",
                                    min = -180f,
                                    max = 180f,
                                    step = 1f,
                                    defaultValue = 0.0f,
                                    getter = { AnimationsConfig.data.pitch },
                                    setter = { AnimationsConfig.data.pitch = it }
                                )
                            ),
                            ConfigNode.Option(
                                ConfigOption.FloatSlider(
                                    title = "Roll",
                                    description = "Sideways roll of the held item in degrees.",
                                    min = -180f,
                                    max = 180f,
                                    step = 1f,
                                    defaultValue = 0.0f,
                                    getter = { AnimationsConfig.data.roll },
                                    setter = { AnimationsConfig.data.roll = it }
                                )
                            )
                        )
                    )
                )
            ),
            ConfigCategory(
                id = "swing",
                name = "Swing & Effects",
                nodes = listOf(
                    ConfigNode.Group(
                        id = "swing_speed",
                        title = "Speed & Effects",
                        defaultExpanded = true,
                        children = listOf(
                            ConfigNode.Option(
                                ConfigOption.IntSlider(
                                    title = "Swing Speed",
                                    description = "Swing animation duration (lower = faster, 6 = Vanilla).",
                                    min = 0,
                                    max = 32,
                                    defaultValue = 6,
                                    getter = { AnimationsConfig.data.speed },
                                    setter = { AnimationsConfig.data.speed = it }
                                )
                            ),
                            ConfigNode.Option(
                                ConfigOption.Toggle(
                                    title = "Ignore Effects",
                                    description = "Ignore Haste and Mining Fatigue for consistent swing speed.",
                                    getter = { AnimationsConfig.data.ignoreHaste },
                                    setter = { AnimationsConfig.data.ignoreHaste = it }
                                )
                            )
                        )
                    ),
                    ConfigNode.Group(
                        id = "swing_behavior",
                        title = "Arm Behavior",
                        defaultExpanded = true,
                        children = listOf(
                            ConfigNode.Option(
                                ConfigOption.Toggle(
                                    title = "No Swing",
                                    description = "Suppress sideways arm swing animation while clicking.",
                                    getter = { AnimationsConfig.data.noSwing },
                                    setter = { AnimationsConfig.data.noSwing = it }
                                )
                            ),
                            ConfigNode.Option(
                                ConfigOption.Toggle(
                                    title = "Disable Re-Swing",
                                    description = "Prevent restarting a swing animation while one is already playing.",
                                    getter = { AnimationsConfig.data.disableReSwing },
                                    setter = { AnimationsConfig.data.disableReSwing = it }
                                )
                            ),
                            ConfigNode.Option(
                                ConfigOption.Toggle(
                                    title = "No Equip Reset",
                                    description = "Remove dip/re-equip animation when held item or NBT updates.",
                                    getter = { AnimationsConfig.data.noEquipReset },
                                    setter = { AnimationsConfig.data.noEquipReset = it }
                                )
                            )
                        )
                    )
                )
            ),
            ConfigCategory(
                id = "updates",
                name = "Updates",
                nodes = listOf(
                    ConfigNode.Option(
                        ConfigOption.Info(
                            title = "Version Status",
                            description = "Currently installed mod version on Fabric 26.2.",
                            badgeProvider = { updateBadge }
                        )
                    ),
                    ConfigNode.Option(
                        ConfigOption.Cycle(
                            title = "Update Channel",
                            description = "Stable: validated releases only. Beta: also receives test (-beta) builds.",
                            valueLabel = { if (AnimationsConfig.isBetaChannel()) "Beta" else "Stable" },
                            onCycle = { AnimationsConfig.toggleUpdateChannel() }
                        )
                    ),
                    ConfigNode.Option(
                        ConfigOption.Action(
                            title = "Check for Updates",
                            description = "Check GitHub Releases for the selected channel and download if newer.",
                            buttonLabel = { "Check" },
                            onPress = {
                                updateBadge = "Checking..."
                                AutoUpdater.checkAsync { msg ->
                                    Minecraft.getInstance().execute {
                                        updateBadge = AutoUpdater.downloadedVersion?.let { "Update $it ready" }
                                            ?: if (msg.contains("up to date", ignoreCase = true)) "Up to date" else "Error"
                                    }
                                }
                            }
                        )
                    )
                )
            )
        )

        return ModConfigScreen(parent, meta, categories, onSave = { AnimationsConfig.save() })
    }

    private fun currentVersion(): String =
        FabricLoader.getInstance().getModContainer("sb-animations").orElse(null)?.metadata?.version?.friendlyString ?: "dev"
}

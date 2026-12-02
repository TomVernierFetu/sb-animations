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
            "Tape /anim pour ce menu ou /anim config pour ouvrir directement les reglages.",
            "Fais clic droit sur n'importe quel slider pour le remettre a sa valeur par defaut.",
            "Tu peux ajuster rapidement avec /anim size <val> ou /anim speed <val>.",
            "Zero dependance a Odin : marche sur toutes tes instances Fabric 26.2."
        ),
        statusProvider = {
            val d = AnimationsConfig.data
            val state = if (d.enabled) "§aActive" else "§cDesactive"
            "§7Etat : $state"
        },
        onCheckUpdate = { onResult -> AutoUpdater.checkAsync(onResult) }
    )

    fun createMainScreen(parent: Screen?): Screen =
        ModMainScreen(parent, meta) { main -> createConfigScreen(main) }

    fun createConfigScreen(parent: Screen?): Screen {
        var updateBadge = AutoUpdater.downloadedVersion?.let { "MAJ $it prete" } ?: currentVersion()

        val categories = listOf(
            ConfigCategory(
                id = "general",
                name = "General",
                nodes = listOf(
                    ConfigNode.Option(
                        ConfigOption.Action(
                            title = "SB Animations Menu Principal",
                            description = "Ouvre l'ecran d'accueil general avec les liens GitHub, dossiers et astuces.",
                            buttonLabel = { "Ouvrir" },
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
                            title = "Activer SB Animations",
                            description = "Active ou desactive toutes les transformations de main et d'animations.",
                            getter = { AnimationsConfig.data.enabled },
                            setter = { AnimationsConfig.data.enabled = it }
                        )
                    ),
                    ConfigNode.Option(
                        ConfigOption.Action(
                            title = "Reset Vanilla",
                            description = "Remet toutes les positions, rotations et vitesses sur les valeurs Vanilla.",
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
                        title = "Taille & Position",
                        defaultExpanded = true,
                        children = listOf(
                            ConfigNode.Option(
                                ConfigOption.FloatSlider(
                                    title = "Size (Taille)",
                                    description = "Echelle de l'item tenu en premiere personne (clic droit pour remettre a 0.50).",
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
                                    description = "Decalage horizontal de l'item tenu a l'ecran (gauche / droite).",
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
                                    description = "Decalage vertical de l'item tenu a l'ecran (haut / bas).",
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
                                    description = "Profondeur de l'item tenu (plus proche ou plus loin de la camera).",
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
                                    description = "Rotation horizontale (gauche / droite) de l'item tenu en degres.",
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
                                    description = "Inclinaison avant / arriere de l'item tenu en degres.",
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
                                    description = "Roulis (inclinaison laterale) de l'item tenu en degres.",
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
                name = "Swing & Effets",
                nodes = listOf(
                    ConfigNode.Group(
                        id = "swing_speed",
                        title = "Vitesse & Effets",
                        defaultExpanded = true,
                        children = listOf(
                            ConfigNode.Option(
                                ConfigOption.IntSlider(
                                    title = "Swing Speed",
                                    description = "Duree du mouvement de coup (plus petit = plus rapide, 6 = Vanilla).",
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
                                    description = "Ignore Haste et Mining Fatigue pour garder une vitesse de swing constante.",
                                    getter = { AnimationsConfig.data.ignoreHaste },
                                    setter = { AnimationsConfig.data.ignoreHaste = it }
                                )
                            )
                        )
                    ),
                    ConfigNode.Group(
                        id = "swing_behavior",
                        title = "Comportement du Bras",
                        defaultExpanded = true,
                        children = listOf(
                            ConfigNode.Option(
                                ConfigOption.Toggle(
                                    title = "No Swing",
                                    description = "Supprime l'animation de balancement du bras lors d'un clic.",
                                    getter = { AnimationsConfig.data.noSwing },
                                    setter = { AnimationsConfig.data.noSwing = it }
                                )
                            ),
                            ConfigNode.Option(
                                ConfigOption.Toggle(
                                    title = "Disable Re-Swing",
                                    description = "Evite de relancer l'animation de swing quand une animation est deja en cours.",
                                    getter = { AnimationsConfig.data.disableReSwing },
                                    setter = { AnimationsConfig.data.disableReSwing = it }
                                )
                            ),
                            ConfigNode.Option(
                                ConfigOption.Toggle(
                                    title = "No Equip Reset",
                                    description = "Supprime le mouvement de baisse/remontee quand l'item ou ses NBT changent.",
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
                name = "Mises a jour",
                nodes = listOf(
                    ConfigNode.Option(
                        ConfigOption.Info(
                            title = "Statut de version",
                            description = "Version actuelle installee sur cette instance Fabric 26.2.",
                            badgeProvider = { updateBadge }
                        )
                    ),
                    ConfigNode.Option(
                        ConfigOption.Cycle(
                            title = "Canal de mise a jour",
                            description = "Stable : uniquement les versions validees. Beta : recoit aussi les builds de test (-beta) des qu'ils sortent.",
                            valueLabel = { if (AnimationsConfig.isBetaChannel()) "Beta" else "Stable" },
                            onCycle = { AnimationsConfig.toggleUpdateChannel() }
                        )
                    ),
                    ConfigNode.Option(
                        ConfigOption.Action(
                            title = "Verifier les mises a jour",
                            description = "Interroge GitHub Releases selon le canal choisi et telecharge la derniere version disponible.",
                            buttonLabel = { "Verifier" },
                            onPress = {
                                updateBadge = "Verification..."
                                AutoUpdater.checkAsync { msg ->
                                    Minecraft.getInstance().execute {
                                        updateBadge = AutoUpdater.downloadedVersion?.let { "MAJ $it prete" }
                                            ?: if (msg.contains("a jour", ignoreCase = true)) "A jour" else "Erreur"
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

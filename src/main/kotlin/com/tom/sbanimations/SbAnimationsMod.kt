package com.tom.sbanimations

import com.mojang.brigadier.arguments.FloatArgumentType
import com.mojang.brigadier.arguments.IntegerArgumentType
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback
import net.fabricmc.fabric.api.client.command.v2.ClientCommands
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents
import net.minecraft.network.chat.Component

object SbAnimationsMod : ClientModInitializer {
    private enum class PendingScreen { NONE, MAIN, CONFIG }

    private var pendingScreen = PendingScreen.NONE

    override fun onInitializeClient() {
        runCatching { AnimationsConfig.load() }
        ClientLifecycleEvents.CLIENT_STARTED.register {
            AutoUpdater.checkAsync()
        }

        // Ouvre le menu au tick suivant pour eviter que le chat se referme par-dessus
        ClientTickEvents.END_CLIENT_TICK.register { mc ->
            when (pendingScreen) {
                PendingScreen.MAIN -> {
                    pendingScreen = PendingScreen.NONE
                    mc.gui.setScreen(AnimationsScreens.createMainScreen(null))
                }
                PendingScreen.CONFIG -> {
                    pendingScreen = PendingScreen.NONE
                    mc.gui.setScreen(AnimationsScreens.createConfigScreen(null))
                }
                PendingScreen.NONE -> Unit
            }
        }

        ClientPlayConnectionEvents.JOIN.register { _, _, mc ->
            AutoUpdater.consumePendingNotification()?.let { ver ->
                mc.gui.hud.chat.addClientSystemMessage(
                    Component.literal("§a[SB Animations]§f Mise a jour $ver telechargee ! Active au prochain lancement.")
                )
            }
        }

        ClientCommandRegistrationCallback.EVENT.register { dispatcher, _ ->
            dispatcher.register(
                ClientCommands.literal("anim")
                    .executes {
                        pendingScreen = PendingScreen.MAIN
                        1
                    }
                    .then(ClientCommands.literal("config").executes {
                        pendingScreen = PendingScreen.CONFIG
                        1
                    })
                    .then(ClientCommands.literal("toggle").executes { ctx ->
                        AnimationsConfig.data.enabled = !AnimationsConfig.data.enabled
                        AnimationsConfig.save()
                        ctx.source.sendFeedback(Component.literal("§a[SB Animations]§f ${if (AnimationsConfig.data.enabled) "Active" else "Desactive"}"))
                        1
                    })
                    .then(ClientCommands.literal("size").then(
                        ClientCommands.argument("value", FloatArgumentType.floatArg(0.1f, 3.0f)).executes { ctx ->
                            val v = FloatArgumentType.getFloat(ctx, "value")
                            AnimationsConfig.data.size = v
                            AnimationsConfig.save()
                            ctx.source.sendFeedback(Component.literal("§a[SB Animations]§f Size = $v"))
                            1
                        }
                    ))
                    .then(ClientCommands.literal("speed").then(
                        ClientCommands.argument("value", IntegerArgumentType.integer(0, 32)).executes { ctx ->
                            val v = IntegerArgumentType.getInteger(ctx, "value")
                            AnimationsConfig.data.speed = v
                            AnimationsConfig.save()
                            ctx.source.sendFeedback(Component.literal("§a[SB Animations]§f Speed = $v"))
                            1
                        }
                    ))
                    .then(ClientCommands.literal("reset").executes { ctx ->
                        AnimationsConfig.resetToVanilla()
                        ctx.source.sendFeedback(Component.literal("§a[SB Animations]§f Reglages remis a zero (Vanilla)."))
                        1
                    })
                    .then(ClientCommands.literal("update").executes { ctx ->
                        val mc = ctx.source.client
                        ctx.source.sendFeedback(Component.literal("§a[SB Animations]§f Verification des mises a jour..."))
                        AutoUpdater.checkAsync { msg ->
                            mc.execute {
                                mc.gui.hud.chat.addClientSystemMessage(Component.literal("§a[SB Animations]§f $msg"))
                            }
                        }
                        1
                    })
            )
        }
    }
}

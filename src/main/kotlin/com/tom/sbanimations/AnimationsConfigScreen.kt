package com.tom.sbanimations

import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.AbstractSliderButton
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.CycleButton
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import kotlin.math.roundToInt

class AnimationsConfigScreen(private val parent: Screen?) : Screen(Component.literal("SB Animations")) {

    override fun init() {
        val cfg = AnimationsConfig.data
        val colWidth = 150
        val rowHeight = 20
        val gapX = 10
        val gapY = 24
        val leftX = width / 2 - colWidth - gapX / 2
        val rightX = width / 2 + gapX / 2
        var row = 0

        fun addToggle(col: Int, yRow: Int, label: String, current: Boolean, onChange: (Boolean) -> Unit) {
            val x = if (col == 0) leftX else rightX
            val y = 34 + yRow * gapY
            addRenderableWidget(
                CycleButton.onOffBuilder(current).create(x, y, colWidth, rowHeight, Component.literal(label)) { _, v ->
                    onChange(v)
                    AnimationsConfig.save()
                }
            )
        }

        fun addFloatSlider(
            col: Int,
            yRow: Int,
            label: String,
            min: Float,
            max: Float,
            step: Float,
            getVal: () -> Float,
            setVal: (Float) -> Unit
        ) {
            val x = if (col == 0) leftX else rightX
            val y = 34 + yRow * gapY
            addRenderableWidget(
                FloatSlider(x, y, colWidth, rowHeight, label, min, max, step, getVal, setVal)
            )
        }

        // Ligne 0 : Activation + No Equip Reset
        addToggle(0, row, "Enabled", cfg.enabled) { cfg.enabled = it }
        addToggle(1, row, "No Equip Reset", cfg.noEquipReset) { cfg.noEquipReset = it }
        row++

        // Ligne 1 : No Swing + Disable Re-Swing
        addToggle(0, row, "No Swing", cfg.noSwing) { cfg.noSwing = it }
        addToggle(1, row, "Disable Re-Swing", cfg.disableReSwing) { cfg.disableReSwing = it }
        row++

        // Ligne 2 : Ignore Haste + Swing Speed
        addToggle(0, row, "Ignore Effects", cfg.ignoreHaste) { cfg.ignoreHaste = it }
        addFloatSlider(1, row, "Speed", 0f, 32f, 1f, { cfg.speed.toFloat() }) { cfg.speed = it.roundToInt() }
        row++

        // Ligne 3 : Size + X
        addFloatSlider(0, row, "Size", 0.1f, 3.0f, 0.05f, { cfg.size }) { cfg.size = it }
        addFloatSlider(1, row, "X", -2.5f, 1.5f, 0.05f, { cfg.x }) { cfg.x = it }
        row++

        // Ligne 4 : Y + Z
        addFloatSlider(0, row, "Y", -1.5f, 1.5f, 0.05f, { cfg.y }) { cfg.y = it }
        addFloatSlider(1, row, "Z", -1.5f, 3.0f, 0.05f, { cfg.z }) { cfg.z = it }
        row++

        // Ligne 5 : Yaw + Pitch
        addFloatSlider(0, row, "Yaw", -180f, 180f, 1f, { cfg.yaw }) { cfg.yaw = it }
        addFloatSlider(1, row, "Pitch", -180f, 180f, 1f, { cfg.pitch }) { cfg.pitch = it }
        row++

        // Ligne 6 : Roll + Bouton Reset Vanilla
        addFloatSlider(0, row, "Roll", -180f, 180f, 1f, { cfg.roll }) { cfg.roll = it }
        addRenderableWidget(
            Button.builder(Component.literal("Reset Vanilla")) {
                AnimationsConfig.resetToVanilla()
                minecraft.gui.setScreen(AnimationsConfigScreen(parent))
            }.bounds(rightX, 34 + row * gapY, colWidth, rowHeight).build()
        )

        // Bouton Fermer en bas
        addRenderableWidget(
            Button.builder(Component.literal("Done")) { onClose() }
                .bounds(width / 2 - 75, height - 28, 150, 20)
                .build()
        )
    }

    override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick)
        graphics.centeredText(font, title, width / 2, 12, -1)
    }

    override fun onClose() {
        AnimationsConfig.save()
        minecraft.gui.setScreen(parent)
    }

    private class FloatSlider(
        x: Int,
        y: Int,
        w: Int,
        h: Int,
        private val label: String,
        private val min: Float,
        private val max: Float,
        private val step: Float,
        private val getter: () -> Float,
        private val setter: (Float) -> Unit
    ) : AbstractSliderButton(x, y, w, h, Component.empty(), ((getter() - min) / (max - min)).toDouble().coerceIn(0.0, 1.0)) {

        init {
            updateMessage()
        }

        private fun snappedValue(): Float {
            val raw = min + value.toFloat() * (max - min)
            return ((raw / step).roundToInt() * step).coerceIn(min, max)
        }

        override fun updateMessage() {
            val v = snappedValue()
            val formatted = if (step >= 1f) v.roundToInt().toString() else String.format(java.util.Locale.US, "%.2f", v)
            message = Component.literal("$label: $formatted")
        }

        override fun applyValue() {
            setter(snappedValue())
            AnimationsConfig.save()
        }
    }
}

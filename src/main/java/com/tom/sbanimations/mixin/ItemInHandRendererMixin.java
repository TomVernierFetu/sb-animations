package com.tom.sbanimations.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.tom.sbanimations.AnimationsConfig;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {

    @Shadow
    private float mainHandHeight;

    @Shadow
    private float offHandHeight;

    @Shadow
    private float oMainHandHeight;

    @Shadow
    private float oOffHandHeight;

    @Shadow
    protected abstract void applyItemArmAttackTransform(PoseStack poseStack, HumanoidArm arm, float swingProgress);

    @Unique
    private static boolean shouldTransform(ItemStack itemStack) {
        return AnimationsConfig.isActive() && !itemStack.isEmpty() && !itemStack.has(DataComponents.MAP_ID);
    }

    @WrapOperation(
            method = "submitArmWithItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V",
                    ordinal = 0
            )
    )
    private void applyCustomHandAnimation(
            PoseStack instance,
            Operation<Void> original,
            @Local(argsOnly = true) InteractionHand hand,
            @Local(argsOnly = true) ItemStack itemStack
    ) {
        original.call(instance);
        if (!shouldTransform(itemStack)) return;

        float xOffset = AnimationsConfig.getX();
        instance.translate(hand == InteractionHand.MAIN_HAND ? xOffset : -xOffset, AnimationsConfig.getY(), AnimationsConfig.getZ());

        instance.mulPose(Axis.XP.rotationDegrees(AnimationsConfig.getPitch()));
        instance.mulPose(Axis.YP.rotationDegrees(AnimationsConfig.getYaw()));
        instance.mulPose(Axis.ZP.rotationDegrees(AnimationsConfig.getRoll()));
    }

    @Inject(method = "swingArm", at = @At("HEAD"), cancellable = true)
    private void handleCustomSwingAnimation(float swingProgress, PoseStack poseStack, int invert, HumanoidArm arm, CallbackInfo ci) {
        if (!AnimationsConfig.getShouldStopSwing()) return;
        ci.cancel();
        this.applyItemArmAttackTransform(poseStack, arm, swingProgress);
    }

    @Inject(
            method = "submitArmWithItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V"
            )
    )
    private void applySizeTransform(
            CallbackInfo ci,
            @Local(argsOnly = true) ItemStack itemStack,
            @Local(argsOnly = true) PoseStack poseStack
    ) {
        if (!shouldTransform(itemStack)) return;

        float size = AnimationsConfig.getSize();
        poseStack.scale(size, size, size);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void maintainCustomEquipHeights(CallbackInfo ci) {
        if (AnimationsConfig.getShouldNoEquipReset()) {
            this.oMainHandHeight = 1.0f;
            this.mainHandHeight = 1.0f;
            this.oOffHandHeight = 1.0f;
            this.offHandHeight = 1.0f;
        }
    }

    @ModifyExpressionValue(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/player/LocalPlayer;getItemSwapScale(F)F"
            )
    )
    private float overrideAttackStrengthScale(float originalValue) {
        if (AnimationsConfig.getShouldNoEquipReset() || AnimationsConfig.getShouldStopSwing()) return 1f;
        return originalValue;
    }

    @Inject(method = "shouldInstantlyReplaceVisibleItem", at = @At("HEAD"), cancellable = true)
    private void forceInstantItemSwap(ItemStack oldItem, ItemStack newItem, CallbackInfoReturnable<Boolean> cir) {
        if (AnimationsConfig.getShouldNoEquipReset()) cir.setReturnValue(true);
    }
}

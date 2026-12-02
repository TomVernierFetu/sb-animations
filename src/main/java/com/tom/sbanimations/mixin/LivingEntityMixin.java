package com.tom.sbanimations.mixin;

import com.tom.sbanimations.AnimationsConfig;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Shadow
    public boolean swinging;

    @Inject(method = "getCurrentSwingDuration", at = @At("HEAD"), cancellable = true)
    private void modifySwingDuration(CallbackInfoReturnable<Integer> cir) {
        if (AnimationsConfig.isActive() && AnimationsConfig.getIgnoreHaste() && ((LivingEntity) (Object) this).level().isClientSide()) {
            cir.setReturnValue(AnimationsConfig.getSpeed());
        }
    }

    @Inject(method = "swing(Lnet/minecraft/world/InteractionHand;)V", at = @At("HEAD"), cancellable = true)
    private void preventReSwing(InteractionHand hand, CallbackInfo ci) {
        if (AnimationsConfig.getShouldNotSwing() && this.swinging && ((LivingEntity) (Object) this).level().isClientSide()) {
            ci.cancel();
        }
    }
}

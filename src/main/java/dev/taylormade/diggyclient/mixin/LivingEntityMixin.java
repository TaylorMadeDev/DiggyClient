package dev.taylormade.diggyclient.mixin;

import dev.taylormade.diggyclient.client.feature.FeatureManager;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Inject(method = "causeFallDamage", at = @At("HEAD"), cancellable = true)
    private void diggyclient$cancelLocalPlayerFallDamage(double distance, float damageMultiplier, net.minecraft.world.damagesource.DamageSource damageSource, CallbackInfoReturnable<Boolean> cir) {
        Minecraft minecraft = Minecraft.getInstance();
        if (FeatureManager.NO_FALL.isEnabled() && minecraft.player == (Object) this && minecraft.hasSingleplayerServer()) {
            cir.setReturnValue(false);
        }
    }
}

package io.github.exco9.questlogenvelope.mixin;

import io.github.exco9.questlogenvelope.mail.GroupedMailDelivery;
import io.github.mortuusars.envelope.world.entity.Pigeon;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Pigeon.class, remap = false)
public abstract class PigeonMixin {
    @Inject(method = "dropAllDeathLoot", at = @At("HEAD"), remap = true)
    private void questlogEnvelope$retryCargo(ServerLevel level, DamageSource source, CallbackInfo ci) {
        Pigeon pigeon = (Pigeon) (Object) this;
        pigeon.getCurrentDelivery().ifPresent(delivery -> GroupedMailDelivery.courierDied(level, delivery));
    }
}

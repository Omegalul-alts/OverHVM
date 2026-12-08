package com.Overhvm.mod.mixin;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(EnderDragon.class)
public abstract class EnderDragonMixin {

    @Unique private boolean overhvm$phaseTwoActivated = false;
    @Unique private int overhvm$shieldTicks = 0;

    @Inject(method = "aiStep", at = @At("HEAD"))
    private void onAiStep(CallbackInfo ci) {
        EnderDragon dragon = (EnderDragon) (Object) this;
        if (!(dragon.level() instanceof ServerLevel serverLevel)) return;

        if (!overhvm$phaseTwoActivated && Float.compare(dragon.getHealth(), dragon.getMaxHealth() * 0.5f) <= 0) {
            overhvm$phaseTwoActivated = true;
            overhvm$shieldTicks = 2400; // 2 минуты
            for (var player : serverLevel.players()) {
                player.sendOverlayMessage(Component.literal("§4§lДРАКОН КРАЯ: ФАЗА II — ЩИТ НА 2 МИНУТЫ!"));
            }
        }

        if (overhvm$phaseTwoActivated) {
            if (overhvm$shieldTicks > 0) {
                overhvm$shieldTicks--;
                if (overhvm$shieldTicks == 0) {
                    for (var player : serverLevel.players()) {
                        player.sendOverlayMessage(Component.literal("§c§lЩИТ ДРАКОНА СПАЛ!"));
                    }
                }
            }
            Vec3 delta = dragon.getDeltaMovement();
            dragon.setDeltaMovement(delta.x * 1.03, delta.y, delta.z * 1.03);
        }
    }

    @Inject(method = "hurt(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/boss/EnderDragonPart;Lnet/minecraft/world/damagesource/DamageSource;F)Z", at = @At("HEAD"), cancellable = true)
    private void onHurt(CallbackInfoReturnable<Boolean> cir) {
        if (overhvm$shieldTicks > 0) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "knockBack", at = @At("HEAD"), cancellable = true)
    private void onKnockBack(List<Entity> entities, CallbackInfo ci) {
        if (overhvm$phaseTwoActivated) {
            EnderDragon dragon = (EnderDragon) (Object) this;
            for (Entity entity : entities) {
                if (entity instanceof Player player) {
                    Vec3 push = player.position().subtract(dragon.position()).normalize().scale(3.8);
                    player.push(push.x, 1.4, push.z);
                }
            }
            ci.cancel();
        }
    }
}

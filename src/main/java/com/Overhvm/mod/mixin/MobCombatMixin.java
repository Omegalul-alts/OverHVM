package com.Overhvm.mod.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.RangedBowAttackGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public class MobCombatMixin {

    // Крипер: радиус взрыва увеличен в 1.5 раза
    @Mixin(Creeper.class)
    public static class CreeperMixin {
        @Shadow private int explosionRadius;

        @Inject(method = "explodeCreeper", at = @At("HEAD"))
        private void scaleExplosionRadius(CallbackInfo ci) {
            this.explosionRadius = (int) Math.ceil(this.explosionRadius * 1.5);
        }
    }

    // Пиглины: игнорируют золотую броню + запрет бартера
    @Mixin(PiglinAi.class)
    public static class PiglinAiMixin {
        @Inject(method = "isWearingGold", at = @At("HEAD"), cancellable = true)
        private static void ignoreGoldArmor(LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
            cir.setReturnValue(false);
        }

        @Inject(method = "wantsToPickup", at = @At("HEAD"), cancellable = true)
        private static void disableBarterPickup(CallbackInfoReturnable<Boolean> cir) {
            cir.setReturnValue(false);
        }
    }

    // Скелеты: стреляют в 2 раза чаще
    @Mixin(RangedBowAttackGoal.class)
    public static class SkeletonBowSpeedMixin {
        @Shadow private int attackIntervalMin;

        @Inject(method = "setMinAttackInterval", at = @At("TAIL"))
        private void doubleFireRate(int interval, CallbackInfo ci) {
            this.attackIntervalMin = Math.max(1, interval / 2);
        }
    }

    // Ведьмы: атакуют зельями в 2.5 раза быстрее
    @Mixin(Witch.class)
    public static class WitchSpeedMixin {
        @ModifyArg(
            method = "registerGoals",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/goal/RangedAttackGoal;<init>(Lnet/minecraft/world/entity/monster/RangedAttackMob;DIIF)V"),
            index = 3
        )
        private int fasterWitchThrow(int maxInterval) {
            return Math.max(1, (int) (maxInterval / 2.5));
        }
    }

    // Гасты: стреляют в 1.5 раза быстрее
    @Mixin(targets = "net.minecraft.world.entity.monster.Ghast$GhastShootFireballGoal")
    public static class GhastFireRateMixin {
        @Shadow public int chargeTime;

        @Inject(method = "tick", at = @At("HEAD"))
        private void fasterGhastCharge(CallbackInfo ci) {
            if (this.chargeTime == 1) {
                this.chargeTime = 7; // Ускоряет цикл зарядки с 20 тиков до ~13 (в 1.5 раза быстрее)
            }
        }
    }
}

package com.Overhvm.mod.Events;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.dolphin.Dolphin;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.equine.Llama;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.entity.monster.illager.Evoker;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.util.ArrayList;
import java.util.List;

public class MobHardcoreEvents {

    private static Holder<Enchantment> getEnch(Level level, ResourceKey<Enchantment> key) {
        return level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key);
    }

    private static void equipNoDrop(Mob mob, EquipmentSlot slot, ItemStack stack) {
        mob.setItemSlot(slot, stack);
        mob.setDropChance(slot, 0.0f);
    }

    private static void applyOverhvmGear(Mob mob, Level level) {
        if (mob instanceof Zombie zombie && !(mob instanceof ZombifiedPiglin)) {
            if (!zombie.isBaby() && 0.25f > level.getRandom().nextFloat()) {
                zombie.setBaby(true);
            }
            equipNoDrop(zombie, EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET));
            equipNoDrop(zombie, EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE));
            equipNoDrop(zombie, EquipmentSlot.LEGS, new ItemStack(Items.DIAMOND_LEGGINGS));
            equipNoDrop(zombie, EquipmentSlot.FEET, new ItemStack(Items.DIAMOND_BOOTS));

            ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
            sword.enchant(getEnch(level, Enchantments.SHARPNESS), 5);
            equipNoDrop(zombie, EquipmentSlot.MAINHAND, sword);
        }

        // Все скелеты (обычные, зимогоры из снега, болотные): железная броня Защита III + лук Сила V
        if (mob instanceof AbstractSkeleton skeleton && !(mob instanceof WitherSkeleton)) {
            ItemStack[] armor = {
                new ItemStack(Items.IRON_HELMET),
                new ItemStack(Items.IRON_CHESTPLATE),
                new ItemStack(Items.IRON_LEGGINGS),
                new ItemStack(Items.IRON_BOOTS)
            };
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            for (int i = 0; i (mob, Player.class, true));
            } else if (mob instanceof Piglin) {
                mob.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(mob, Player.class, true));
            }
        }
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;

        for (var player : level.players()) {
            for (var witch : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Witch.class, player.getBoundingBox().inflate(32.0))) {
                if (witch.getTarget() != null) {
                    witch.tick();
                }
            }

            // Летучие мыши тоже атакуют игрока при сближении (наносят 1.0 урон = 0.5 сердца)
            if (!player.isCreative() && !player.isSpectator() && level.getGameTime() % 20 == 0) {
                for (var bat : level.getEntitiesOfClass(net.minecraft.world.entity.ambient.Bat.class, player.getBoundingBox().inflate(2.5))) {
                    player.hurt(bat.damageSources().mobAttack(bat), 1.0f);
                }
            }
        }

               for (var dragon : level.getEntities(net.minecraft.world.entity.EntityTypes.ENDER_DRAGON, d -> true)) {
            var data = dragon.getPersistentData();
            if (!data.getBooleanOr("OverhvmPhase2", false) && Float.compare(dragon.getHealth(), dragon.getMaxHealth() * 0.5f) <= 0) {
                data.putBoolean("OverhvmPhase2", true);
                data.putInt("OverhvmShield", 2400); // 120 секунд = 2400 тиков
                for (var p : level.players()) {
                    p.sendOverlayMessage(net.minecraft.network.chat.Component.literal("§4§lДРАКОН КРАЯ: ФАЗА II — ЩИТ АКТИВИРОВАН (02:00)!"));
                }
            }
            if (data.getBooleanOr("OverhvmPhase2", false)) {
                int shield = data.getIntOr("OverhvmShield", 0);
                if (shield > 0) {
                    shield--;
                    data.putInt("OverhvmShield", shield);

                    // 1. Включаем светящуюся обводку (контур) вокруг всего Дракона
                    dragon.setGlowingTag(true);

                    // 2. Рисуем вокруг Дракона энергетический барьер из частиц каждые 4 тика
                    if (shield % 4 == 0) {
                        for (int i = 0; i < 24; i++) {
                            double angle = (Math.PI * 2 * i) / 24.0;
                            double rx = Math.cos(angle) * 5.5;
                            double rz = Math.sin(angle) * 5.5;
                            level.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD,
                                dragon.getX() + rx, dragon.getY() + 2.0, dragon.getZ() + rz,
                                1, 0.0, 0.3, 0.0, 0.02);
                            level.sendParticles(net.minecraft.core.particles.ParticleTypes.WITCH,
                                dragon.getX() + rx * 0.8, dragon.getY() + 3.5, dragon.getZ() + rz * 0.8,
                                1, 0.0, 0.2, 0.0, 0.01);
                        }
                    }

                    // 3. Обновляем живой таймер обратного отсчёта раз в секунду
                    if (shield % 20 == 0 && shield > 0) {
                        int totalSec = shield / 20;
                        int mins = totalSec / 60;
                        int secs = totalSec % 60;
                        String timeStr = String.format("%02d:%02d", mins, secs);
                        for (var p : level.players()) {
                            p.sendOverlayMessage(net.minecraft.network.chat.Component.literal("§4§l[ЩИТ ДРАКОНА АКТИВЕН: §e" + timeStr + "§4§l]"));
                        }
                    }

                    if (shield == 0) {
                        dragon.setGlowingTag(false);
                        for (var p : level.players()) {
                            p.sendOverlayMessage(net.minecraft.network.chat.Component.literal("§a§lЩИТ ДРАКОНА СПАЛ — АТАКУЙТЕ!"));
                        }
                    }
                } else {
                    dragon.setGlowingTag(false);
                }

                // Ограниченное ускорение Дракона во 2-й фазе
                var delta = dragon.getDeltaMovement();
                double speed = delta.horizontalDistance();
                if (speed > 0.05 && speed < 1.35) {
                    dragon.setDeltaMovement(delta.x * 1.015, delta.y, delta.z * 1.015);
                }
                if (dragon.position().horizontalDistance() > 110.0) {
                    var toCenter = new net.minecraft.world.phys.Vec3(-dragon.getX(), 0, -dragon.getZ()).normalize().scale(0.8);
                    dragon.setDeltaMovement(toCenter.x, delta.y, toCenter.z);
                }

                // Откидывание игрока на 20+ блоков при касании
                for (var p : level.players()) {
                    if (!p.isCreative() && !p.isSpectator() && p.distanceToSqr(dragon) < 36.0) {
                        var push = p.position().subtract(dragon.position()).normalize().scale(3.8);
                        p.push(push.x, 1.4, push.z);
                    }
                }
            }
        }
        
}
}
if (data.getBooleanOr("OverhvmPhase2", false)) {
int shield = data.getIntOr("OverhvmShield", 0);
if (shield > 0) {
data.putInt("OverhvmShield", shield - 1);
if (shield - 1 == 0) {
for (var p : level.players()) {
p.sendOverlayMessage(net.minecraft.network.chat.Component.literal("§c§lЩИТ ДРАКОНА СПАЛ!"));
}
}
}
var delta = dragon.getDeltaMovement();
double speed = delta.horizontalDistance();
if (speed > 0.05 && speed < 1.35) {
dragon.setDeltaMovement(delta.x * 1.015, delta.y, delta.z * 1.015);
}
if (dragon.position().horizontalDistance() > 110.0) {
var toCenter = new net.minecraft.world.phys.Vec3(-dragon.getX(), 0, -dragon.getZ()).normalize().scale(0.8);
dragon.setDeltaMovement(toCenter.x, delta.y, toCenter.z);
}
for (var p : level.players()) {
if (!p.isCreative() && !p.isSpectator() && p.distanceToSqr(dragon) < 36.0) {
var push = p.position().subtract(dragon.position()).normalize().scale(3.8);
p.push(push.x, 1.4, push.z);
}
}
}
}
if (level.isDarkOutside() && level.getGameTime() % 200 == 0) {
for (var player : level.players()) {
player.getStats().setValue(player, Stats.CUSTOM.get(Stats.TIME_SINCE_REST), 80000);
}
}
if (level.getGameTime() % 20 == 0) {
for (var player : level.players()) {
if (player.isCreative() || player.isSpectator()) continue;
var endermen = level.getEntitiesOfClass(Enderman.class, player.getBoundingBox().inflate(25.0));
for (Enderman enderman : endermen) {
if (enderman.getTarget() == null) {
int timer = enderman.getPersistentData().getIntOr("NearPlayerSec", 0) + 1;
if (timer >= 12) {
enderman.setTarget(player);
} else {
enderman.getPersistentData().putInt("NearPlayerSec", timer);
}
}
}
}
}
}
@SubscribeEvent
public static void onIncomingDamage(LivingIncomingDamageEvent event) {
Entity attacker = event.getSource().getEntity();
LivingEntity target = event.getEntity();
if (target instanceof net.minecraft.world.entity.boss.enderdragon.EnderDragon dragon) {
if (dragon.getPersistentData().getIntOr("OverhvmShield", 0) > 0) {
event.setCanceled(true);
return;
}
}
if (attacker instanceof AbstractFish) {
event.setAmount(1.0f);
}
if (attacker instanceof Creeper) {
event.setAmount(event.getAmount() * 1.3f);
}
if (target instanceof Villager && attacker instanceof Player player) {
if (0.10f > target.level().getRandom().nextFloat()) {
player.hurt(target.damageSources().mobAttack(target), 19.0f);
}
}
}
@SubscribeEvent
public static void onLivingDrops(LivingDropsEvent event) {
LivingEntity entity = event.getEntity();
if (entity instanceof Zombie && !(entity instanceof ZombifiedPiglin)) {
event.getDrops().clear();
return;
}
if (entity instanceof AbstractSkeleton && !(entity instanceof WitherSkeleton)) {
event.getDrops().removeIf(item -> !item.getItem().is(Items.BONE));
return;
}
if (entity instanceof Evoker) {
event.getDrops().removeIf(item -> item.getItem().has(net.minecraft.core.component.DataComponents.DEATH_PROTECTION));
return;
}
if (entity instanceof Enderman) {
event.getDrops().clear();
if (0.25f > entity.level().getRandom().nextFloat()) {
event.getDrops().add(new ItemEntity(entity.level(), entity.getX(), entity.getY(), entity.getZ(), new ItemStack(Items.ENDER_PEARL, 1)));
}
return;
}
if (entity instanceof Blaze) {
event.getDrops().clear();
if (0.25f > entity.level().getRandom().nextFloat()) {
event.getDrops().add(new ItemEntity(entity.level(), entity.getX(), entity.getY(), entity.getZ(), new ItemStack(Items.BLAZE_ROD, 1)));
}
return;
}
if (entity instanceof Animal) {
var newDrops = new ArrayList();
for (ItemEntity drop : event.getDrops()) {
ItemStack stack = drop.getItem();
if (stack.is(Items.COOKED_BEEF)) stack = new ItemStack(Items.BEEF, 1);
else if (stack.is(Items.COOKED_PORKCHOP)) stack = new ItemStack(Items.PORKCHOP, 1);
else if (stack.is(Items.COOKED_MUTTON)) stack = new ItemStack(Items.MUTTON, 1);
else if (stack.is(Items.COOKED_CHICKEN)) stack = new ItemStack(Items.CHICKEN, 1);
else if (stack.is(Items.COOKED_RABBIT)) stack = new ItemStack(Items.RABBIT, 1);
else stack.setCount(1);
drop.setItem(stack);
newDrops.add(drop);
}
event.getDrops().clear();
event.getDrops().addAll(newDrops);
}
}
@SuppressWarnings({"unchecked", "rawtypes"})
private static void scaleAttribute(LivingEntity entity, Holder attr, double mult) {
AttributeInstance inst = entity.getAttribute(attr);
if (inst != null) inst.setBaseValue(inst.getBaseValue() * mult);
}
@SuppressWarnings({"unchecked", "rawtypes"})
private static void addAttribute(LivingEntity entity, Holder attr, double add) {
AttributeInstance inst = entity.getAttribute(attr);
if (inst != null) inst.setBaseValue(inst.getBaseValue() + add);
}
}

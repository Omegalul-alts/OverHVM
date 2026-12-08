package com.Overhvm.mod.Events;

import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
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
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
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
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.util.ArrayList;

public class MobHardcoreEvents {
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
            for (int i = 0; 4 > i; i++) {
                armor[i].enchant(getEnch(level, Enchantments.PROTECTION), 3);
                equipNoDrop(skeleton, slots[i], armor[i]);
            }
            ItemStack bow = new ItemStack(Items.BOW);
            bow.enchant(getEnch(level, Enchantments.POWER), 5);
            equipNoDrop(skeleton, EquipmentSlot.MAINHAND, bow);
            skeleton.reassessWeaponGoal();
        }

        // Скелет-иссушитель: алмазная броня Защита II (не падает)
        if (mob instanceof WitherSkeleton witherSkel) {
            ItemStack[] armor = {
                new ItemStack(Items.DIAMOND_HELMET),
                new ItemStack(Items.DIAMOND_CHESTPLATE),
                new ItemStack(Items.DIAMOND_LEGGINGS),
                new ItemStack(Items.DIAMOND_BOOTS)
            };
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            for (int i = 0; 4 > i; i++) {
                armor[i].enchant(getEnch(level, Enchantments.PROTECTION), 2);
                equipNoDrop(witherSkel, slots[i], armor[i]);
            }
        }

        // Эндермены: незеритовый шлем Защита IV (не падает)
        if (mob instanceof Enderman enderman) {
            ItemStack helm = new ItemStack(Items.NETHERITE_HELMET);
            helm.enchant(getEnch(level, Enchantments.PROTECTION), 4);
            equipNoDrop(enderman, EquipmentSlot.HEAD, helm);
        }
    }

    @SubscribeEvent
    public static void onFinalizeSpawn(FinalizeSpawnEvent event) {
        Mob mob = event.getEntity();
        Level level = mob.level();
        if (level.isClientSide()) return;

        applyOverhvmGear(mob, level);

        if (mob instanceof Spider spider) {
            scaleAttribute(spider, Attributes.SCALE, 1.2);
            scaleAttribute(spider, Attributes.MOVEMENT_SPEED, 1.3);
            scaleAttribute(spider, Attributes.ATTACK_DAMAGE, 1.5);
        }

        if (mob instanceof Enderman enderman) {
            addAttribute(enderman, Attributes.ATTACK_DAMAGE, 2.0);
        }

        if (mob instanceof Piglin piglin) {
            addAttribute(piglin, Attributes.ATTACK_DAMAGE, 2.0);
        }

        if (mob instanceof Zoglin zoglin) {
            scaleAttribute(zoglin, Attributes.MOVEMENT_SPEED, 1.2);
            addAttribute(zoglin, Attributes.ATTACK_DAMAGE, 3.0);
        }

        if (mob instanceof Phantom phantom) {
            scaleAttribute(phantom, Attributes.MOVEMENT_SPEED, 1.3);
            addAttribute(phantom, Attributes.ATTACK_DAMAGE, 3.0);
        }

        if (mob instanceof Ghast ghast) {
            AttributeInstance hp = ghast.getAttribute(Attributes.MAX_HEALTH);
            if (hp != null) {
                hp.setBaseValue(25.0);
                ghast.setHealth(25.0f);
            }
            scaleAttribute(ghast, Attributes.FLYING_SPEED, 2.0);
            scaleAttribute(ghast, Attributes.MOVEMENT_SPEED, 2.0);
        }

        if (mob instanceof WitherSkeleton witherSkel) {
            addAttribute(witherSkel, Attributes.ATTACK_DAMAGE, 3.0);
        }

        if (mob instanceof Blaze blaze) {
            scaleAttribute(blaze, Attributes.ATTACK_DAMAGE, 2.0);
        }
    }

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) return;

        if (event.getEntity() instanceof Mob mob) {
            if (!mob.getPersistentData().getBooleanOr("OverhvmEquipped", false)) {
                mob.getPersistentData().putBoolean("OverhvmEquipped", true);
                applyOverhvmGear(mob, event.getLevel());
            }
        }

        if (event.getEntity() instanceof PathfinderMob mob) {
            // Исключаем: жителей, прирученных питомцев, лошадей/ослов/мулов и дельфинов
            if (mob instanceof Villager) return;
            if (mob instanceof AbstractHorse) return;
            if (mob instanceof Dolphin) return;
            if (mob instanceof TamableAnimal tamable && tamable.isTame()) return;

            // Вся остальная фауна (кролики, лягушки, лисы, козы, ламы, панды, белые медведи, спруты, попугаи, страйдеры, рыбы, скот, големы, пчёлы, волки) атакует игрока
            if (!(mob instanceof Enemy)) {
                if (mob.getAttribute(Attributes.ATTACK_DAMAGE) != null) {
                    mob.goalSelector.addGoal(1, new MeleeAttackGoal(mob, 1.3D, false));
                }
                mob.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(mob, Player.class, true));
            } else if (mob instanceof Piglin) {
                mob.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(mob, Player.class, true));
            }
        }
    }
    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;

        for (var player : level.players()) {
            for (var witch : level.getEntitiesOfClass(Witch.class, player.getBoundingBox().inflate(32.0))) {
                if (witch.getTarget() != null) {
                    witch.tick();
                }
            }

            if (!player.isCreative() && !player.isSpectator() && level.getGameTime() % 20 == 0) {
                for (var bat : level.getEntitiesOfClass(net.minecraft.world.entity.ambient.Bat.class, player.getBoundingBox().inflate(2.5))) {
                    player.hurt(bat.damageSources().mobAttack(bat), 1.0f);
                }
            }
        }

        for (var dragon : level.getEntities(EntityTypes.ENDER_DRAGON, d -> true)) {
            var data = dragon.getPersistentData();
            if (!data.getBooleanOr("OverhvmPhase2", false) && 0 >= Float.compare(dragon.getHealth(), dragon.getMaxHealth() * 0.5f)) {
                data.putBoolean("OverhvmPhase2", true);
                data.putInt("OverhvmShield", 2400);
                for (var p : level.players()) {
                    p.sendOverlayMessage(Component.literal("§4§lДРАКОН КРАЯ: ФАЗА II — ЩИТ АКТИВИРОВАН (02:00)!"));
                }
            }
            if (data.getBooleanOr("OverhvmPhase2", false)) {
                int shield = data.getIntOr("OverhvmShield", 0);
                if (shield > 0) {
                    shield--;
                    data.putInt("OverhvmShield", shield);
                    dragon.setGlowingTag(true);

                    if (shield % 4 == 0) {
                        for (int i = 0; 24 > i; i++) {
                            double angle = (Math.PI * 2 * i) / 24.0;
                            double rx = Math.cos(angle) * 5.5;
                            double rz = Math.sin(angle) * 5.5;
                            level.sendParticles(ParticleTypes.END_ROD, dragon.getX() + rx, dragon.getY() + 2.0, dragon.getZ() + rz, 1, 0.0, 0.3, 0.0, 0.02);
                            level.sendParticles(ParticleTypes.WITCH, dragon.getX() + rx * 0.8, dragon.getY() + 3.5, dragon.getZ() + rz * 0.8, 1, 0.0, 0.2, 0.0, 0.01);
                        }
                    }

                    if (shield % 20 == 0 && shield > 0) {
                        int totalSec = shield / 20;
                        String timeStr = String.format("%02d:%02d", totalSec / 60, totalSec % 60);
                        for (var p : level.players()) {
                            p.sendOverlayMessage(Component.literal("§4§l[ЩИТ ДРАКОНА АКТИВЕН: §e" + timeStr + "§4§l]"));
                        }
                    }

                    if (shield == 0) {
                        dragon.setGlowingTag(false);
                        for (var p : level.players()) {
                            p.sendOverlayMessage(Component.literal("§a§lЩИТ ДРАКОНА СПАЛ — АТАКУЙТЕ!"));
                        }
                    }
                } else {
                    dragon.setGlowingTag(false);
                }

                var delta = dragon.getDeltaMovement();
                double speed = delta.horizontalDistance();
                if (speed > 0.05 && 1.35 > speed) {
                    dragon.setDeltaMovement(delta.x * 1.015, delta.y, delta.z * 1.015);
                }
                if (dragon.position().horizontalDistance() > 110.0) {
                    var toCenter = new Vec3(-dragon.getX(), 0, -dragon.getZ()).normalize().scale(0.8);
                    dragon.setDeltaMovement(toCenter.x, delta.y, toCenter.z);
                }
                for (var p : level.players()) {
                    if (!p.isCreative() && !p.isSpectator() && 36.0 > p.distanceToSqr(dragon)) {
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

        if (target instanceof EnderDragon dragon) {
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
            var newDrops = new ArrayList<ItemEntity>();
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
    @SubscribeEvent
    public static void onDragonDeath(net.neoforged.neoforge.event.entity.living.LivingDeathEvent event) {
        if (!event.getEntity().level().isClientSide() && event.getEntity() instanceof EnderDragon dragon) {
            dragon.level().playSound(
                null,
                dragon.getX(),
                dragon.getY(),
                dragon.getZ(),
                com.Overhvm.mod.OverHVM.DRAGON_VICTORY.get(),
                net.minecraft.sounds.SoundSource.HOSTILE,
                10.0f, // Высокая громкость (10.0f = слышно на 160 блоков по всему острову Энда)
                1.0f
            );
        }
    }
} 

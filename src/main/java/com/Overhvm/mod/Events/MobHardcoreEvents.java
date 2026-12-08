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
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.entity.monster.illager.Evoker;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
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

    @SubscribeEvent
    public static void onFinalizeSpawn(FinalizeSpawnEvent event) {
        Mob mob = event.getEntity();
        Level level = mob.level();
        if (level.isClientSide()) return;

        // Зомби: фулл алмазка + алм. меч Острота V (не падает). Маленькие зомби в 5 раз чаще
        if (mob instanceof Zombie zombie && !(mob instanceof ZombifiedPiglin)) {
            if (!zombie.isBaby() && level.getRandom().nextFloat() < 0.25f) {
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

        // Скелеты: железная броня Защита II + лук Сила III
        if (mob instanceof Skeleton skeleton) {
            ItemStack[] armor = {
                new ItemStack(Items.IRON_HELMET),
                new ItemStack(Items.IRON_CHESTPLATE),
                new ItemStack(Items.IRON_LEGGINGS),
                new ItemStack(Items.IRON_BOOTS)
            };
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            for (int i = 0; i < 4; i++) {
                armor[i].enchant(getEnch(level, Enchantments.PROTECTION), 2);
                equipNoDrop(skeleton, slots[i], armor[i]);
            }
            ItemStack bow = new ItemStack(Items.BOW);
            bow.enchant(getEnch(level, Enchantments.POWER), 3);
            equipNoDrop(skeleton, EquipmentSlot.MAINHAND, bow);
        }

        // Пауки: размер 1.2x, скорость 1.3x, урон 1.5x
        if (mob instanceof Spider spider) {
            scaleAttribute(spider, Attributes.SCALE, 1.2);
            scaleAttribute(spider, Attributes.MOVEMENT_SPEED, 1.3);
            scaleAttribute(spider, Attributes.ATTACK_DAMAGE, 1.5);
        }

        // Эндермены: незеритовый шлем Защита IV (не падает), урон +2 (1 сердце)
        if (mob instanceof Enderman enderman) {
            ItemStack helm = new ItemStack(Items.NETHERITE_HELMET);
            helm.enchant(getEnch(level, Enchantments.PROTECTION), 4);
            equipNoDrop(enderman, EquipmentSlot.HEAD, helm);
            addAttribute(enderman, Attributes.ATTACK_DAMAGE, 2.0);
        }

        // Пиглины: урон +2 (1 сердце)
        if (mob instanceof Piglin piglin) {
            addAttribute(piglin, Attributes.ATTACK_DAMAGE, 2.0);
        }

        // Зоглины: скорость 1.2x, урон +3 (1.5 сердца)
        if (mob instanceof Zoglin zoglin) {
            scaleAttribute(zoglin, Attributes.MOVEMENT_SPEED, 1.2);
            addAttribute(zoglin, Attributes.ATTACK_DAMAGE, 3.0);
        }

        // Фантомы: скорость 1.3x, урон +3 (1.5 сердца)
        if (mob instanceof Phantom phantom) {
            scaleAttribute(phantom, Attributes.MOVEMENT_SPEED, 1.3);
            addAttribute(phantom, Attributes.ATTACK_DAMAGE, 3.0);
        }

        // Гасты: 25 HP, скорость в 2 раза выше
        if (mob instanceof Ghast ghast) {
            AttributeInstance hp = ghast.getAttribute(Attributes.MAX_HEALTH);
            if (hp != null) {
                hp.setBaseValue(25.0);
                ghast.setHealth(25.0f);
            }
            scaleAttribute(ghast, Attributes.FLYING_SPEED, 2.0);
            scaleAttribute(ghast, Attributes.MOVEMENT_SPEED, 2.0);
        }

        // Скелет-иссушитель: алмазная броня Защита II (не падает), урон +3 (1.5 сердца)
        if (mob instanceof WitherSkeleton witherSkel) {
            ItemStack[] armor = {
                new ItemStack(Items.DIAMOND_HELMET),
                new ItemStack(Items.DIAMOND_CHESTPLATE),
                new ItemStack(Items.DIAMOND_LEGGINGS),
                new ItemStack(Items.DIAMOND_BOOTS)
            };
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            for (int i = 0; i < 4; i++) {
                armor[i].enchant(getEnch(level, Enchantments.PROTECTION), 2);
                equipNoDrop(witherSkel, slots[i], armor[i]);
            }
            addAttribute(witherSkel, Attributes.ATTACK_DAMAGE, 3.0);
        }

        // Ифриты: урон 2x
        if (mob instanceof Blaze blaze) {
            scaleAttribute(blaze, Attributes.ATTACK_DAMAGE, 2.0);
        }
    }

    // Агрессивный AI для скота, рыб, големов, пчел, волков и пиглинов
    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) return;

        if (event.getEntity() instanceof PathfinderMob mob) {
            if (mob instanceof Cow || mob instanceof Pig || mob instanceof Sheep || mob instanceof Chicken) {
                mob.goalSelector.addGoal(1, new MeleeAttackGoal(mob, 1.25D, false));
                mob.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(mob, Player.class, true));
            }
            if (mob instanceof AbstractFish) {
                mob.goalSelector.addGoal(1, new MeleeAttackGoal(mob, 1.35D, false));
                mob.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(mob, Player.class, true));
            }
            if (mob instanceof IronGolem || mob instanceof Bee || (mob instanceof Wolf wolf && !wolf.isTame()) || mob instanceof Piglin) {
                mob.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(mob, Player.class, true));
            }
        }
    }

    // Тики мира: 2-я фаза Дракона, агрессия эндерменов в радиусе 25 блоков за 12 секунд + спавн фантомов каждую ночь
    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
                for (var player : level.players()) {
            for (var witch : level.getEntitiesOfClass(net.minecraft.world.entity.monster.Witch.class, player.getBoundingBox().inflate(32.0))) {
                if (witch.getTarget() != null) {
                    witch.tick();
                }
            }
        }

        for (var dragon : level.getEntities(net.minecraft.world.entity.EntityTypes.ENDER_DRAGON, d -> true)) {
            var data = dragon.getPersistentData();
            if (!data.getBooleanOr("OverhvmPhase2", false) && Float.compare(dragon.getHealth(), dragon.getMaxHealth() * 0.5f) <= 0) {
                data.putBoolean("OverhvmPhase2", true);
                data.putInt("OverhvmShield", 2400);
                for (var p : level.players()) {
                    p.sendOverlayMessage(net.minecraft.network.chat.Component.literal("§4§lДРАКОН КРАЯ: ФАЗА II — ЩИТ НА 2 МИНУТЫ!"));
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
                dragon.setDeltaMovement(delta.x * 1.03, delta.y, delta.z * 1.03);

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
                List<Enderman> endermen = level.getEntitiesOfClass(Enderman.class, player.getBoundingBox().inflate(25.0));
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

    // Модификация входящего урона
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

    // Дроп с мобов
    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        LivingEntity entity = event.getEntity();

        if (entity instanceof Zombie && !(entity instanceof ZombifiedPiglin)) {
            event.getDrops().clear();
            return;
        }

        if (entity instanceof Skeleton) {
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

        if (entity instanceof Cow || entity instanceof Pig || entity instanceof Sheep || entity instanceof Chicken) {
            var newDrops = new ArrayList<ItemEntity>();
            for (ItemEntity drop : event.getDrops()) {
                ItemStack stack = drop.getItem();
                if (stack.is(Items.COOKED_BEEF)) stack = new ItemStack(Items.BEEF, 1);
                else if (stack.is(Items.COOKED_PORKCHOP)) stack = new ItemStack(Items.PORKCHOP, 1);
                else if (stack.is(Items.COOKED_MUTTON)) stack = new ItemStack(Items.MUTTON, 1);
                else if (stack.is(Items.COOKED_CHICKEN)) stack = new ItemStack(Items.CHICKEN, 1);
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

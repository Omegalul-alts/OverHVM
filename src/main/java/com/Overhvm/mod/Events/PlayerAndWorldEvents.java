package com.Overhvm.mod.Events;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.event.level.block.CropGrowEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public class PlayerAndWorldEvents {

    @SubscribeEvent
    public static void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        ItemStack crafted = event.getCrafting();
        Player player = event.getEntity();

        if (!player.level().isClientSide() && crafted.is(ItemTags.ARMOR_ENCHANTABLE)) {
            if (player.level().getRandom().nextFloat() > 0.30f) {
                crafted.setCount(0);
                player.level().playSound(null, player.blockPosition(), SoundEvents.ITEM_BREAK.value(), SoundSource.PLAYERS, 1.0f, 0.8f);
                player.sendOverlayMessage(Component.literal("§cКрафт брони провалился! Ресурсы потеряны."));
            }
        }
    }

    @SubscribeEvent
    public static void onItemAttributes(ItemAttributeModifierEvent event) {
        if (event.getItemStack().is(ItemTags.AXES)) {
            event.replaceModifier(
                Attributes.ATTACK_DAMAGE,
                new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, -4.0, AttributeModifier.Operation.ADD_VALUE),
                EquipmentSlotGroup.MAINHAND
            );
            event.replaceModifier(
                Attributes.ATTACK_SPEED,
                new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, -3.44, AttributeModifier.Operation.ADD_VALUE),
                EquipmentSlotGroup.MAINHAND
            );
        }
    }

    @SubscribeEvent
    public static void onShieldBlock(LivingShieldBlockEvent event) {
        if (event.getEntity() instanceof Player player) {
            ItemStack shield = player.getUseItem();
            if (shield.is(Items.SHIELD)) {
                int maxDurability = shield.getMaxDamage();
                int damagePerHit = (int) Math.ceil(maxDurability / 5.0);
                shield.hurtAndBreak(damagePerHit, player, player.getUsedItemHand() == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (!player.level().isClientSide() && player.isUnderWater() && !player.isCreative()) {
            if (player.level().getGameTime() % 2 == 0 && player.getAirSupply() > 0) {
                player.setAirSupply(player.getAirSupply() - 1);
            }
        }
    }

    @SubscribeEvent
    public static void onLavaDamage(LivingIncomingDamageEvent event) {
        if (event.getSource().is(DamageTypes.LAVA)) {
            event.setAmount(event.getAmount() * 2.0f);
        }
    }

        @SubscribeEvent
    public static void onBlockBreak(net.neoforged.neoforge.event.level.block.BreakBlockEvent event) {
        Player player = event.getPlayer();
        if (player == null || player.isCreative()) return;

        ItemStack tool = player.getMainHandItem();
        BlockState state = event.getState();

        if (tool.is(ItemTags.PICKAXES)) {
            float breakChance = 0.0f;

            if (state.is(Blocks.DIAMOND_ORE) || state.is(Blocks.DEEPSLATE_DIAMOND_ORE)) {
                breakChance = 0.03f;
            } else if (state.is(Blocks.IRON_ORE) || state.is(Blocks.DEEPSLATE_IRON_ORE) ||
                       state.is(Blocks.GOLD_ORE) || state.is(Blocks.DEEPSLATE_GOLD_ORE) || state.is(Blocks.NETHER_GOLD_ORE) ||
                       state.is(Blocks.EMERALD_ORE) || state.is(Blocks.DEEPSLATE_EMERALD_ORE) ||
                       state.is(Blocks.REDSTONE_ORE) || state.is(Blocks.DEEPSLATE_REDSTONE_ORE) ||
                       state.is(Blocks.LAPIS_ORE) || state.is(Blocks.DEEPSLATE_LAPIS_ORE) ||
                       state.is(Blocks.ANCIENT_DEBRIS)) {
                breakChance = 0.05f;
            }

            if (breakChance > 0 && breakChance > player.level().getRandom().nextFloat()) {
                tool.hurtAndBreak(tool.getMaxDamage() + 10, player, EquipmentSlot.MAINHAND);
                player.sendOverlayMessage(Component.literal("§4Ваша кирка раскололась о породу!"));
            }
        }
    }

    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        if (event.getState().is(Blocks.OBSIDIAN) || event.getState().is(Blocks.CRYING_OBSIDIAN)) {
            if (event.getOriginalSpeed() > 1.0f) {
                event.setNewSpeed(5.2f);
            }
        }
    }

    @SubscribeEvent
    public static void onCropGrow(CropGrowEvent.Pre event) {
        Block block = event.getState().getBlock();
        if (!(block instanceof SaplingBlock)) {
            if (event.getLevel().getRandom().nextFloat() < 0.67f) {
                event.setResult(CropGrowEvent.Pre.Result.DO_NOT_GROW);
            }
        }
    }
}

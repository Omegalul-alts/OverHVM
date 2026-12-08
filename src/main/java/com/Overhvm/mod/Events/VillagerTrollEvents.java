package com.Overhvm.mod.Events;

import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;

public class VillagerTrollEvents {

    @SubscribeEvent
    public static void onVillagerTrades(VillagerTradesEvent event) {
        if (event.getType() == VillagerProfession.ARMORER) {
            event.getTrades().clear();
            for (int level = 1; level <= 5; level++) {
                final int price = level * 2;
                event.getTrades().get(level).add((trader, rand) -> new MerchantOffer(
                    new ItemCost(Items.EMERALD, price),
                    new ItemStack(Items.DIRT, 1),
                    16, 2, 0.05f
                ));
            }
        }

        if (event.getType() == VillagerProfession.FARMER) {
            event.getTrades().clear();

            event.getTrades().get(1).add((trader, rand) -> new MerchantOffer(
                new ItemCost(Items.WHEAT_SEEDS, 24),
                new ItemStack(Items.EMERALD, 1),
                16, 2, 0.05f
            ));
            event.getTrades().get(1).add((trader, rand) -> new MerchantOffer(
                new ItemCost(Items.BEETROOT_SEEDS, 20),
                new ItemStack(Items.EMERALD, 1),
                16, 2, 0.05f
            ));

            for (int level = 2; level <= 5; level++) {
                event.getTrades().get(level).add((trader, rand) -> new MerchantOffer(
                    new ItemCost(Items.EMERALD, 2),
                    new ItemStack(Items.PUMPKIN_SEEDS, 4),
                    12, 5, 0.05f
                ));
                event.getTrades().get(level).add((trader, rand) -> new MerchantOffer(
                    new ItemCost(Items.EMERALD, 2),
                    new ItemStack(Items.MELON_SEEDS, 4),
                    12, 5, 0.05f
                ));
            }
        }
    }
}

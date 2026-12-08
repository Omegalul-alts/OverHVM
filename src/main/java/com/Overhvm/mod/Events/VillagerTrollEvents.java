package com.Overhvm.mod.Events;

import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public class VillagerTrollEvents {

    @SubscribeEvent
    public static void onVillagerInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getLevel().isClientSide()) return;
        if (!(event.getTarget() instanceof Villager villager)) return;

        var profession = villager.getVillagerData().profession();

        // БРОННИК: заменяем все торги на обычную землю
        if (profession.is(VillagerProfession.ARMORER)) {
            MerchantOffers offers = villager.getOffers();
            offers.clear();
            int level = Math.max(1, villager.getVillagerData().level());
            offers.add(new MerchantOffer(
                new ItemCost(Items.EMERALD, level * 2),
                new ItemStack(Items.DIRT, 1),
                16, 2, 0.05f
            ));
        }

        // ФЕРМЕР: убираем еду, оставляем только покупку и продажу семян
        if (profession.is(VillagerProfession.FARMER)) {
            MerchantOffers offers = villager.getOffers();
            offers.clear();
            offers.add(new MerchantOffer(
                new ItemCost(Items.WHEAT_SEEDS, 24),
                new ItemStack(Items.EMERALD, 1),
                16, 2, 0.05f
            ));
            offers.add(new MerchantOffer(
                new ItemCost(Items.BEETROOT_SEEDS, 20),
                new ItemStack(Items.EMERALD, 1),
                16, 2, 0.05f
            ));
            offers.add(new MerchantOffer(
                new ItemCost(Items.EMERALD, 2),
                new ItemStack(Items.PUMPKIN_SEEDS, 4),
                12, 5, 0.05f
            ));
            offers.add(new MerchantOffer(
                new ItemCost(Items.EMERALD, 2),
                new ItemStack(Items.MELON_SEEDS, 4),
                12, 5, 0.05f
            ));
        }
    }
}

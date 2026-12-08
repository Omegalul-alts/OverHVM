package com.Overhvm.mod;

import com.Overhvm.mod.Events.MobHardcoreEvents;
import com.Overhvm.mod.Events.PlayerAndWorldEvents;
import com.Overhvm.mod.Events.VillagerTrollEvents;
import com.Overhvm.mod.loot.ModLootModifier;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;

@Mod(OverHVM.MOD_ID)
public class OverHVM {
    public static final String MOD_ID = "overhvm";

    public OverHVM(IEventBus modEventBus) {
        ModLootModifier.register(modEventBus);
        modEventBus.addListener(this::onAttributeModification);

        NeoForge.EVENT_BUS.register(MobHardcoreEvents.class);
        NeoForge.EVENT_BUS.register(PlayerAndWorldEvents.class);
        NeoForge.EVENT_BUS.register(VillagerTrollEvents.class);
    }

    private void onAttributeModification(EntityAttributeModificationEvent event) {
        var aggressiveAnimals = new net.minecraft.world.entity.EntityType<?>[]{
            EntityTypes.COW, EntityTypes.MOOSHROOM, EntityTypes.PIG, EntityTypes.SHEEP, EntityTypes.CHICKEN,
            EntityTypes.RABBIT, EntityTypes.FROG, EntityTypes.TADPOLE, EntityTypes.FOX, EntityTypes.GOAT,
            EntityTypes.HORSE, EntityTypes.DONKEY, EntityTypes.MULE, EntityTypes.SKELETON_HORSE, EntityTypes.ZOMBIE_HORSE,
            EntityTypes.LLAMA, EntityTypes.TRADER_LLAMA, EntityTypes.CAMEL, EntityTypes.TURTLE,
            EntityTypes.AXOLOTL, EntityTypes.ARMADILLO, EntityTypes.SNIFFER, EntityTypes.PANDA,
            EntityTypes.OCELOT, EntityTypes.CAT, EntityTypes.PARROT, EntityTypes.STRIDER,
            EntityTypes.SQUID, EntityTypes.GLOW_SQUID, EntityTypes.DOLPHIN,
            EntityTypes.COD, EntityTypes.SALMON, EntityTypes.TROPICAL_FISH, EntityTypes.PUFFERFISH
        };

        for (var type : aggressiveAnimals) {
            @SuppressWarnings("unchecked")
            var livingType = (net.minecraft.world.entity.EntityType) type;
            if (!event.has(livingType, Attributes.ATTACK_DAMAGE)) {
                event.add(livingType, Attributes.ATTACK_DAMAGE, 2.0);
            }
        }
    }
}

package com.Overhvm.mod;

import com.Overhvm.mod.Events.MobHardcoreEvents;
import com.Overhvm.mod.Events.PlayerAndWorldEvents;
import com.Overhvm.mod.Events.VillagerTrollEvents;
import com.Overhvm.mod.loot.ModLootModifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(OverHVM.MOD_ID)
public class OverHVM {
    public static final String MOD_ID = "overhvm";

    public static final DeferredRegister<SoundEvent> SOUNDS =
        DeferredRegister.create(Registries.SOUND_EVENT, MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> DRAGON_VICTORY =
        SOUNDS.register("dragon_victory", () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(MOD_ID, "dragon_victory")));

    public OverHVM(IEventBus modEventBus) {
        SOUNDS.register(modEventBus);
        ModLootModifier.register(modEventBus);
        modEventBus.addListener(this::onAttributeModification);

        NeoForge.EVENT_BUS.register(MobHardcoreEvents.class);
        NeoForge.EVENT_BUS.register(PlayerAndWorldEvents.class);
        NeoForge.EVENT_BUS.register(VillagerTrollEvents.class);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void onAttributeModification(EntityAttributeModificationEvent event) {
        net.minecraft.world.entity.EntityType[] aggressiveAnimals = {
            EntityTypes.COW, EntityTypes.MOOSHROOM, EntityTypes.PIG, EntityTypes.SHEEP, EntityTypes.CHICKEN,
            EntityTypes.RABBIT, EntityTypes.FROG, EntityTypes.TADPOLE, EntityTypes.FOX, EntityTypes.GOAT,
            EntityTypes.LLAMA, EntityTypes.TRADER_LLAMA, EntityTypes.CAMEL, EntityTypes.TURTLE,
            EntityTypes.AXOLOTL, EntityTypes.ARMADILLO, EntityTypes.SNIFFER, EntityTypes.PANDA,
            EntityTypes.OCELOT, EntityTypes.CAT, EntityTypes.PARROT, EntityTypes.STRIDER,
            EntityTypes.SQUID, EntityTypes.GLOW_SQUID,
            EntityTypes.COD, EntityTypes.SALMON, EntityTypes.TROPICAL_FISH, EntityTypes.PUFFERFISH
        };

        for (var type : aggressiveAnimals) {
            if (!event.has(type, Attributes.ATTACK_DAMAGE)) {
                event.add(type, Attributes.ATTACK_DAMAGE, 2.0);
            }
        }
    }
}

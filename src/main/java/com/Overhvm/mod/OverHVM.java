package com.Overhvm.mod;

import com.Overhvm.mod.Events.MobHardcoreEvents;
import com.Overhvm.mod.Events.PlayerAndWorldEvents;
import com.Overhvm.mod.Events.VillagerTrollEvents;
import com.Overhvm.mod.loot.ModLootModifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

@Mod(OverHVM.MOD_ID)
public class OverHVM {
    public static final String MOD_ID = "overhvm";

    public OverHVM(IEventBus modEventBus) {
        ModLootModifier.register(modEventBus);

        NeoForge.EVENT_BUS.register(MobHardcoreEvents.class);
        NeoForge.EVENT_BUS.register(PlayerAndWorldEvents.class);
        NeoForge.EVENT_BUS.register(VillagerTrollEvents.class);
    }
}

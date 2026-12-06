package net.redtoast.neet.neoforge;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.redtoast.neet.NEETCore;
import net.redtoast.neet.registry.ItemRegistry;

@Mod("neet")
public final class NEETNeoForge {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("neet");
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks("neet");

    public NEETNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        NeoForge.EVENT_BUS.addListener(this::onServerStarting);

        //register items
        ITEMS.register("microchip", () -> ItemRegistry.MicroChip);

        ITEMS.register(modEventBus);

        //run common

        NEETCore.init();
    }

    //@SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        NEETCore.serverStarting(event.getServer());
        NEETCore.resourcesLoaded(event.getServer().getResourceManager());
    }
}

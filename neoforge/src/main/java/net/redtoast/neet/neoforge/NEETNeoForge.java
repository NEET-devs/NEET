package net.redtoast.neet.neoforge;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.redtoast.neet.NEETCore;
import net.redtoast.neet.registry.BlockEntityRegistry;
import net.redtoast.neet.registry.BlockRegistry;
import net.redtoast.neet.registry.ItemRegistry;

@Mod("neet")
public final class NEETNeoForge {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("neet");
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks("neet");
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "neet"); //https://docs.neoforged.net/docs/1.21.1/blockentities/

    public NEETNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        NeoForge.EVENT_BUS.addListener(this::onServerStarting);

        //register items
        ITEMS.register("microchip", () -> ItemRegistry.MicroChip);
        ITEMS.register(modEventBus);

        //register blocks
        BLOCKS.register("computer", () -> BlockRegistry.ComputerBlock);
        BLOCKS.register(modEventBus);

        //register block entities
        BLOCK_ENTITY_TYPES.register("computer", () -> BlockEntityRegistry.ComputerBlockEntityType);
        BLOCK_ENTITY_TYPES.register(modEventBus);

        //run common
        NEETCore.init();
    }

    //@SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        NEETCore.serverStarting(event.getServer());
        NEETCore.resourcesLoaded(event.getServer().getResourceManager());
    }
}

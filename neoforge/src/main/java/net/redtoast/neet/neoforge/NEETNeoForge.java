package net.redtoast.neet.neoforge;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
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

import java.util.ArrayList;
import java.util.List;

@Mod("neet")
public final class NEETNeoForge {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("neet");
    public static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, "neet");
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks("neet");
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "neet"); //https://docs.neoforged.net/docs/1.21.1/blockentities/
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "neet");

    public NEETNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        NeoForge.EVENT_BUS.addListener(this::onServerStarting);

        //register data components
        COMPONENTS.register("disklanguagecomponent", () -> ItemRegistry.DiskLanguageComponent);
        COMPONENTS.register("diskbootpath", () -> ItemRegistry.DiskBootPath);
        COMPONENTS.register("diskuuid", () -> ItemRegistry.DiskUUID);
        COMPONENTS.register("disktarpath", () -> ItemRegistry.DiskTarPath);
        COMPONENTS.register(modEventBus);

        //register items
        Holder<Item> MicroChip = ITEMS.register("microchip", () -> ItemRegistry.MicroChip);
        Holder<Item> Disk = ITEMS.register("disk", () -> ItemRegistry.Disk);

        //register blocks
        BLOCKS.register("computer", () -> BlockRegistry.ComputerBlock);
        BLOCKS.register(modEventBus);

        //register block items
        Holder<Item> ComputerBlockItem = ITEMS.register("computer", () -> BlockRegistry.ComputerBlockItem);
        ITEMS.register(modEventBus);

        //register block entities
        BLOCK_ENTITY_TYPES.register("computer", () -> BlockEntityRegistry.ComputerBlockEntityType);
        BLOCK_ENTITY_TYPES.register(modEventBus);

        List<Holder<Item>> creativeTabItems = new ArrayList<>();
        creativeTabItems.add(ComputerBlockItem);
        creativeTabItems.add(Disk);
        creativeTabItems.add(MicroChip);

        CREATIVE_MODE_TABS.register("neet_tab", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.neet.item_group"))
                .icon(() -> new ItemStack(BlockRegistry.ComputerBlockItem))
                .displayItems(creativeTabItems)
                .build()
        );
        CREATIVE_MODE_TABS.register(modEventBus);

        //run common
        NEETCore.init();
    }

    //@SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        NEETCore.serverStarting(event.getServer());
        NEETCore.resourcesLoaded(event.getServer().getResourceManager());
    }
}

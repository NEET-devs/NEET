package net.redtoast.neet.neoforge;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.DirectionalPayloadHandler;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.IPayloadHandler;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.redtoast.neet.NeetCore;
import net.redtoast.neet.game.screens.ComputerScreen;
import net.redtoast.neet.networking.NeetPacket;
import net.redtoast.neet.networking.NetworkHandler;
import net.redtoast.neet.networking.OutgoingNetworkHandler;
import net.redtoast.neet.registry.BlockEntityRegistry;
import net.redtoast.neet.registry.BlockRegistry;
import net.redtoast.neet.registry.ItemRegistry;
import net.redtoast.neet.registry.MenuRegistry;

import java.util.ArrayList;
import java.util.List;

@Mod("neet")
public final class NEETNeoForge {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("neet");
    public static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, "neet");
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks("neet");
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "neet"); //https://docs.neoforged.net/docs/1.21.1/blockentities/
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "neet");
    public static final DeferredRegister<MenuType<?>> MENU_TYPES = DeferredRegister.create(Registries.MENU, "neet");

    public NEETNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        NeoForge.EVENT_BUS.addListener(this::onServerStarting);

        modEventBus.addListener(NEETNeoForge::registerScreens);
        modEventBus.addListener(NEETNeoForge::registerPacket);

        //setup network manager and sending code
        NeetCore.networkHandler = new NetworkHandler(new OutgoingNetworkHandler() {
            @Override
            public void sendClient(int hash, ByteBuf buffer, ServerPlayer toPlayer) {
                PacketDistributor.sendToPlayer(toPlayer, new NeetPacket(hash, buffer));
            }

            @Override
            public void sendServer(int hash, ByteBuf buffer) {
                PacketDistributor.sendToServer(new NeetPacket(hash, buffer));
            }
        });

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

        //register menu types
        MENU_TYPES.register("computer", () -> MenuRegistry.COMPUTER_MENU_TYPE);
        MENU_TYPES.register(modEventBus);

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

        //client side only registration
        if (FMLEnvironment.dist == Dist.CLIENT) {

        }
        //run common
        NeetCore.init();
        //run client
        if (FMLEnvironment.dist == Dist.CLIENT) {
            NeetCore.clientInit();
        }
    }

    public void onServerStarting(ServerStartingEvent event) {
        NeetCore.serverStarting(event.getServer());
        NeetCore.resourcesLoaded(event.getServer().getResourceManager());
    }

    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(MenuRegistry.COMPUTER_MENU_TYPE, ComputerScreen::new);
    }

    public static void registerPacket(RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("1");
        //set up receiver for neet networking handler
        registrar.playBidirectional(NeetPacket.ID, NeetPacket.NEOFORGECODEC, new DirectionalPayloadHandler<>(
                (packet, context) -> NeetCore.networkHandler.onReceiveClient(packet.hash(), Minecraft.getInstance(), packet.buffer()),
                (packet, context) -> NeetCore.networkHandler.onReceiveServer(packet.hash(), context.player().getServer(), (ServerPlayer) context.player(), packet.buffer())
        ));
    }
}

package net.redtoast.neet.fabric;

import io.netty.buffer.ByteBuf;
import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.redtoast.neet.NeetCore;
import net.redtoast.neet.networking.OutgoingNetworkHandler;
import net.redtoast.neet.networking.NeetPacket;
import net.redtoast.neet.networking.NetworkHandler;
import net.redtoast.neet.registry.BlockEntityRegistry;
import net.redtoast.neet.registry.BlockRegistry;
import net.redtoast.neet.registry.ItemRegistry;
import net.redtoast.neet.registry.MenuRegistry;

import java.util.ArrayList;
import java.util.List;

import static net.redtoast.neet.NeetCore.neetNamespace;

public final class NEETServerFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        //listen to events
        ServerLifecycleEvents.SERVER_STARTING.register(NeetCore::serverStarting);
        ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
            @Override
            public ResourceLocation getFabricId() {
                return ResourceLocation.fromNamespaceAndPath("neet", "");
            }

            @Override
            public void onResourceManagerReload(ResourceManager resourceManager) {
                NeetCore.resourcesLoaded(resourceManager);
            }
        });

        //setup networking serverside
        PayloadTypeRegistry.playC2S().register(NeetPacket.ID, NeetPacket.FABRICCODEC);
        NeetCore.networkHandler = new NetworkHandler(new OutgoingNetworkHandler() {
            @Override
            public void sendClient(int hash, ByteBuf buffer, ServerPlayer toPlayer) {
                ServerPlayNetworking.send(toPlayer, new NeetPacket(hash, buffer));
            }

            @Override
            public void sendServer(int hash, ByteBuf buffer) {
                ClientPlayNetworking.send(new NeetPacket(hash, buffer));
            }
        });
        ServerPlayNetworking.registerGlobalReceiver(NeetPacket.ID, (packet, context) -> {
            NeetCore.networkHandler.onReceiveServer(packet.hash(), context.server(), context.player(), packet.buffer());
        });

        //register components
        Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, neetNamespace("disklanguagecomponent"), ItemRegistry.DiskLanguageComponent);
        Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, neetNamespace("diskbootpath"), ItemRegistry.DiskBootPath);
        Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, neetNamespace("diskuuid"), ItemRegistry.DiskUUID);
        Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, neetNamespace("disktarpath"), ItemRegistry.DiskTarPath);

        //register items
        ItemRegistry.MicroChip = Registry.register(BuiltInRegistries.ITEM,neetNamespace("microchip"), ItemRegistry.MicroChip);
        ItemRegistry.Disk = Registry.register(BuiltInRegistries.ITEM,neetNamespace("disk"), ItemRegistry.Disk);

        // register blocks
        BlockRegistry.ComputerBlock = Registry.register(BuiltInRegistries.BLOCK,neetNamespace("computer"),BlockRegistry.ComputerBlock);

        //register block items
        BlockRegistry.ComputerBlockItem = Registry.register(BuiltInRegistries.ITEM,neetNamespace("computer"), BlockRegistry.ComputerBlockItem);

        //register menu types
        MenuRegistry.COMPUTER_MENU_TYPE = Registry.register(BuiltInRegistries.MENU, neetNamespace("computer"), MenuRegistry.COMPUTER_MENU_TYPE);

        // register block entities
        BlockEntityRegistry.ComputerBlockEntityType = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,neetNamespace("computer"),BlockEntityRegistry.ComputerBlockEntityType);

        //create creative mode item tab
        List<Item> creativeTabItems = new ArrayList<>();
        creativeTabItems.add(BlockRegistry.ComputerBlockItem);
        creativeTabItems.add(ItemRegistry.Disk);
        creativeTabItems.add(ItemRegistry.MicroChip);

        //register the creative tab
        CreativeModeTab group = FabricItemGroup.builder()
                .title(Component.translatable("itemGroup.neet.item_group"))
                .icon(() -> new ItemStack(BlockRegistry.ComputerBlockItem))
                .displayItems((enabledFeatures, entries) -> creativeTabItems.forEach(entries::accept))
                .build();

        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, neetNamespace("neet_tab"), group);

        //run common
        NeetCore.init();
    }
}

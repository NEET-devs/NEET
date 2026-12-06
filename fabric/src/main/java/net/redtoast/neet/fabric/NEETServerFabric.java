package net.redtoast.neet.fabric;

import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.Item;
import net.redtoast.neet.NEETCore;
import net.redtoast.neet.registry.BlockEntityRegistry;
import net.redtoast.neet.registry.BlockRegistry;
import net.redtoast.neet.registry.ItemRegistry;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.channels.FileChannel;

import static net.redtoast.neet.NEETCore.neetNamespace;

public final class NEETServerFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        //listen to events
        ServerLifecycleEvents.SERVER_STARTING.register(NEETCore::serverStarting);
        ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
            @Override
            public ResourceLocation getFabricId() {
                return ResourceLocation.fromNamespaceAndPath("neet", "");
            }

            @Override
            public void onResourceManagerReload(ResourceManager resourceManager) {
                NEETCore.resourcesLoaded(resourceManager);
            }
        });

        //register items
        ItemRegistry.MicroChip = Registry.register(BuiltInRegistries.ITEM,neetNamespace("microchip"), ItemRegistry.MicroChip);

        // register blocks
        BlockRegistry.ComputerBlock = Registry.register(BuiltInRegistries.BLOCK,neetNamespace("computer"),BlockRegistry.ComputerBlock);

        // register block entities
        BlockEntityRegistry.ComputerBlockEntityType = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,neetNamespace("computer"),BlockEntityRegistry.ComputerBlockEntityType);

        //run common
        NEETCore.init();
    }
}

package net.redtoast.neet.fabric;

import net.fabricmc.api.ModInitializer;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.redtoast.neet.NEETCore;
import net.redtoast.neet.registry.ItemRegistry;

public final class NEETServerFabric implements ModInitializer {
    @Override
    public void onInitialize() {

        //register items

        ItemRegistry.MicroChip = Registry.register(BuiltInRegistries.ITEM, ResourceLocation.fromNamespaceAndPath("neet", "microchip"), (ItemRegistry.MicroChipGenerator.get()));

        //run common

        NEETCore.init();
    }
}

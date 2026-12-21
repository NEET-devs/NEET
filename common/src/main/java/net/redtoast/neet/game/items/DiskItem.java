package net.redtoast.neet.game.items;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.redtoast.neet.registry.ItemRegistry;
import net.redtoast.neet.simulation.files.ComputerFileData;

import java.util.Optional;
import java.util.UUID;

public class DiskItem extends Item {
    public DiskItem(Properties properties) {
        super(properties);
    }

    public ComputerFileData getComputerFileData(ItemStack stack) {
        return new ComputerFileData(
                stack.get(ItemRegistry.DiskLanguageComponent),
                stack.get(ItemRegistry.DiskBootPath),
                stack.get(ItemRegistry.DiskUUID) instanceof String uuid ? UUID.fromString(uuid) : UUID.randomUUID(),
                stack.get(ItemRegistry.DiskTarPath) instanceof String path ? Optional.of(path) : Optional.empty()
        );
    }

    public boolean hasComputerData(ItemStack stack) {
        return stack.get(ItemRegistry.DiskLanguageComponent) != null && stack.get(ItemRegistry.DiskBootPath) != null;
    }
}

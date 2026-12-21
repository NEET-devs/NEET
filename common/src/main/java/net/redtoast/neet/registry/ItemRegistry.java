package net.redtoast.neet.registry;

import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.Item;
import net.redtoast.neet.game.items.DiskItem;

public class ItemRegistry {
    public static Item MicroChip = new Item(new Item.Properties());

    public static DataComponentType<String> DiskLanguageComponent = DataComponentType.<String>builder().persistent(Codec.string(0,36)).build();
    public static DataComponentType<String> DiskBootPath = DataComponentType.<String>builder().persistent(Codec.string(0,36)).build();
    public static DataComponentType<String> DiskUUID = DataComponentType.<String>builder().persistent(Codec.string(0,36)).build();
    public static DataComponentType<String> DiskTarPath = DataComponentType.<String>builder().persistent(Codec.string(0,36)).build();

    public static DiskItem Disk = new DiskItem(new Item.Properties().stacksTo(1).component(DiskLanguageComponent, "luaj").component(DiskBootPath, "startup.lua").component(DiskTarPath, "programs/test.tar"));
}

package net.redtoast.neet.registry;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.redtoast.neet.game.blocks.computers.computer.ComputerBlock;

public class BlockRegistry {
    public static Block ComputerBlock = new ComputerBlock();
    public static BlockItem ComputerBlockItem = new BlockItem(BlockRegistry.ComputerBlock, new Item.Properties());
}

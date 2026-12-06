package net.redtoast.neet.registry;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.redtoast.neet.game.blocks.computers.computer.ComputerBlockEntity;

public class BlockEntityRegistry {
    public static BlockEntityType<ComputerBlockEntity> ComputerBlockEntityType = BlockEntityType.Builder.of(ComputerBlockEntity::new,BlockRegistry.ComputerBlock).build(null);
}

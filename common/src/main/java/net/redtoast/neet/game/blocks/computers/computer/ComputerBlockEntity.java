package net.redtoast.neet.game.blocks.computers.computer;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.redtoast.neet.game.blocks.computers.GenericComputerBlockEntity;
import net.redtoast.neet.registry.BlockEntityRegistry;

public class ComputerBlockEntity extends GenericComputerBlockEntity {
    public ComputerBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(BlockEntityRegistry.ComputerBlockEntityType, blockPos, blockState, Component.literal("Computer"));
    }
}

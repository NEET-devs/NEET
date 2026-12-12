package net.redtoast.neet.game.blocks.computers.computer;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.redtoast.neet.game.blocks.computers.GenericComputerBlock;
import net.redtoast.neet.simulation.computer.ComputerState;

public class ComputerBlock extends GenericComputerBlock {
    public ComputerBlock() {
        super(BlockBehaviour.Properties.of());
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new ComputerBlockEntity(blockPos,blockState);
    }
}

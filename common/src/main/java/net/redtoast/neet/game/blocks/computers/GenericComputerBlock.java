package net.redtoast.neet.game.blocks.computers;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

public abstract class GenericComputerBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final BooleanProperty ON = BooleanProperty.create("on");
    public static final BooleanProperty CRASHED = BooleanProperty.create("crashed");
    public static final IntegerProperty ACTIVATED = IntegerProperty.create("state",0,3);

    public GenericComputerBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(ON,false).setValue(CRASHED,false).setValue(ACTIVATED,0).setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ON);
        builder.add(CRASHED);
        builder.add(ACTIVATED);
        builder.add(HorizontalDirectionalBlock.FACING);
    }

    @Override
    public MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return null;
    }

    @Override
    public abstract BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState);
}

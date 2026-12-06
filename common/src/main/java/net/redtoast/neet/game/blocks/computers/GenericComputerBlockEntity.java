package net.redtoast.neet.game.blocks.computers;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class GenericComputerBlockEntity extends BlockEntity implements MenuProvider {
    private final Component blockName;
    public GenericComputerBlockEntity(BlockEntityType<?> blockEntityType, BlockPos blockPos, BlockState blockState, Component name) {
        super(blockEntityType, blockPos, blockState);
        blockName = name;
    }

    @Override
    @NotNull
    public Component getDisplayName() {
        return blockName;
    }

    @Override
    @Nullable
    public AbstractContainerMenu createMenu(int i, Inventory inventory, Player player) {
        return null;
    }
}

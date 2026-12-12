package net.redtoast.neet.game.blocks.computers;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.redtoast.neet.simulation.computer.Computer;
import net.redtoast.neet.simulation.computer.DefaultComputerConfig;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class GenericComputerBlockEntity extends BlockEntity implements MenuProvider {
    private final Component blockName;
    private final Computer computer;
    public GenericComputerBlockEntity(BlockEntityType<?> blockEntityType, BlockPos blockPos, BlockState blockState, Component name) {
        super(blockEntityType, blockPos, blockState);
        GenericComputerBlockEntity block = this;
        blockName = name;
        computer = new Computer(new DefaultComputerConfig(name.getString())) {
            @Override
            public void queSave() {
                setChanged();
            }
        };
    }

    public void onUse(ServerPlayer player) {
        if (player.isShiftKeyDown()) {
            if (computer.isOff()){
                //TODO eject disk
            }else
                computer.stop();
        }else{
            switch (computer.getState()) {
                case OFF -> computer.start();
                case ON -> {
                    //TODO open screen
                }
                case CRASHED -> player.sendSystemMessage(Component.literal(computer.getStateManager().getCrashMessage()));
            }
        }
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

    public void tick(Level level) {
        computer.tick();
        level.setBlock(getBlockPos(), level.getBlockState(getBlockPos()).setValue(GenericComputerBlock.STATE, computer.getState().ordinal()), Block.UPDATE_ALL);
    }
}

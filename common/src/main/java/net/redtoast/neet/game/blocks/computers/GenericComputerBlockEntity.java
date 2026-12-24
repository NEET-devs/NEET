package net.redtoast.neet.game.blocks.computers;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.redtoast.neet.game.items.DiskItem;
import net.redtoast.neet.game.screens.ComputerMenu;
import net.redtoast.neet.registry.ItemRegistry;
import net.redtoast.neet.simulation.computer.Computer;
import net.redtoast.neet.simulation.computer.ComputerData;
import net.redtoast.neet.simulation.computer.ComputerState;
import net.redtoast.neet.simulation.computer.DefaultComputerConfig;
import net.redtoast.neet.simulation.files.ComputerFileData;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.UUID;

public abstract class GenericComputerBlockEntity extends BlockEntity implements MenuProvider {
    private final Component blockName;
    private final Computer computer;
    public GenericComputerBlockEntity(BlockEntityType<?> blockEntityType, BlockPos blockPos, BlockState blockState, Component name) {
        super(blockEntityType, blockPos, blockState);
        GenericComputerBlockEntity block = this;
        blockName = name;
        computer = new Computer(new DefaultComputerConfig(name.getString())) {
            @Override
            public void queueSave() {
                setChanged();
            }

            @Override
            public Object getParent() {
                return block;
            }
        };
    }

    @Override
    public void saveAdditional(CompoundTag compoundTag, HolderLookup.Provider provider) {
        super.saveAdditional(compoundTag, provider);
        if (!computer.getStateManager().isLoaded()) computer.loadNew();
        ComputerData data = computer.getData();
        compoundTag.putUUID("uuid", data.uuid());
        compoundTag.putInt("state", data.state().ordinal());
        if (data.state()== ComputerState.CRASHED) compoundTag.putString("crashMessage", data.crashMessage());
        if (data.fileData().isPresent()) {
            ComputerFileData fileData = data.fileData().get();
            CompoundTag subTag = new CompoundTag();
            subTag.putString("language", fileData.language());
            subTag.putString("bootpath", fileData.bootPath());
            subTag.putUUID("uuid", fileData.uuid());
            if (fileData.tarPath().isPresent()) subTag.putString("source", fileData.tarPath().get());
            compoundTag.put("filesystem", subTag);
        }
    }

    @Override
    public void loadAdditional(CompoundTag compoundTag, HolderLookup.Provider provider) {
        super.loadAdditional(compoundTag, provider);
        if (compoundTag.contains("uuid")) {
            computer.loadFrom(new ComputerData(
                    compoundTag.getUUID("uuid"),
                    compoundTag.contains("state") ? ComputerState.values()[compoundTag.getInt("state")] : ComputerState.OFF,
                    compoundTag.contains("crashMessage") ? compoundTag.getString("crashMessage") : "",
                    compoundTag.contains("filesystem") ? Optional.of(readFileSystem(compoundTag.getCompound("filesystem"))) : Optional.empty()
            ));
        }else{
            computer.loadNew();
        }
    }

    private ComputerFileData readFileSystem(CompoundTag compoundTag) {
        return new ComputerFileData(
                compoundTag.contains("language") ? compoundTag.getString("language") : "luaj",
                compoundTag.contains("bootpath") ? compoundTag.getString("bootpath") : "startup.lua",
                compoundTag.contains("uuid") ? compoundTag.getUUID("uuid") : UUID.randomUUID(),
                compoundTag.contains("source") ? Optional.of(compoundTag.getString("source")) : Optional.empty()
        );
    }

    public void onUse(ServerPlayer player) {
        if (player.isShiftKeyDown()) {
            if (computer.isOff()){
                if (computer.getFileManager().isLoaded()) {
                    ComputerFileData fileData = computer.getFileManager().getData().get();
                    computer.getFileManager().unload();
                    computer.queueSave();
                    ItemStack stack = new ItemStack(ItemRegistry.Disk);
                    stack.set(DataComponents.ITEM_NAME, Component.literal("From: " + computer.getUuid()));
                    stack.set(ItemRegistry.DiskLanguageComponent, fileData.language());
                    stack.set(ItemRegistry.DiskBootPath, fileData.bootPath());
                    stack.set(ItemRegistry.DiskUUID, fileData.uuid().toString());
                    if (fileData.tarPath().isPresent()) stack.set(ItemRegistry.DiskTarPath, fileData.tarPath().get());
                    player.addItem(stack);
                    player.sendSystemMessage(Component.translatable("menu.neet.diskejected"));
                }
            }else
                computer.stop();
        }else{
            switch (computer.getState()) {
                case OFF -> {
                    if (computer.getFileManager().isLoaded()) {
                        computer.start();
                    }else{
                        ItemStack stack = player.getMainHandItem();
                        if (!stack.isEmpty() && stack.getItem() instanceof DiskItem item) {
                            if (item.hasComputerData(stack)) {
                                ComputerFileData fileData = item.getComputerFileData(stack);
                                computer.getFileManager().load(fileData);
                                computer.queueSave();
                                player.sendSystemMessage(Component.translatable("menu.neet.diskinserted"));
                                if (stack.get(ItemRegistry.DiskUUID) != null) player.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
                            }else{
                                player.sendSystemMessage(Component.translatable("menu.neet.notbootabledisk"));
                            }
                        }else{
                            player.sendSystemMessage(Component.translatable("menu.neet.nodisk"));
                        }
                    }
                }
                case ON -> {
                    player.openMenu(this);
                    computer.getScreenManager().updatePlayersScreen(player);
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
        return new ComputerMenu(i,computer);
    }

    public void tick(Level level) {
        computer.tick();
        int state = computer.getState().ordinal();
        if (state==0 && !computer.getFileManager().isLoaded()) state = 3;
        level.setBlock(getBlockPos(), level.getBlockState(getBlockPos()).setValue(GenericComputerBlock.STATE, state), Block.UPDATE_ALL);
    }
}

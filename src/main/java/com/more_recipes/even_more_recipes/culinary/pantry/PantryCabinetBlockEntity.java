package com.more_recipes.even_more_recipes.culinary.pantry;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

/** The Pantry Cabinet's 36 slots (food only). Pipes, hoppers and chutes reach it from every side. */
public class PantryCabinetBlockEntity extends BlockEntity implements MenuProvider {

    public static final int SLOTS = 36;

    private final Pantry.FoodHandler inv;

    public PantryCabinetBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        this(type, pos, state, SLOTS);
    }

    /** A cabinet of another size (the Culinary II Refrigerator has 27 slots). */
    protected PantryCabinetBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int slots) {
        super(type, pos, state);
        inv = new Pantry.FoodHandler(slots, 64, () -> {
            setChanged();
            if (level != null)
                level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }, this::acceptsInput);
    }

    /** False while nothing may be put in (a subclass condition; taking out always works). */
    protected boolean acceptsInput() {
        return true;
    }

    public IItemHandler handler() {
        return inv;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable(getBlockState().getBlock().getDescriptionId());
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory playerInventory, Player player) {
        return new PantryCabinetMenu(id, playerInventory, inv, this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Items", inv.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        inv.deserializeNBT(registries, tag.getCompound("Items"));
    }
}

package com.more_recipes.even_more_recipes.logext.vault;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Vault Void: destroys the chosen item (a ghost filter slot; an empty one destroys nothing) when it arrives and the vault has no
 * room left for it. It only ever destroys what a hopper, chute or Packager is trying to put in: nothing inside the vault is touched, and
 * an item a Vault Filter turns away is never destroyed. Destroys items, never makes any. Runs after a Vault Overflow, so the
 * overflow gets first pick of what does not fit.
 */
public class VaultVoidBlockEntity extends VaultFilteredExtBlockEntity {

    private long destroyed;
    private boolean dirty;
    private int syncIn;

    public VaultVoidBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public long destroyed() {
        return destroyed;
    }

    @Override
    public int overflowOrder() {
        return 2;
    }

    @Override
    public ItemStack overflow(ItemStack rest, boolean simulate) {
        if (!chosenMatches(rest))
            return rest;
        if (!simulate) {
            destroyed += rest.getCount();
            dirty = true;
        }
        return ItemStack.EMPTY;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || !dirty || --syncIn > 0)
            return;
        syncIn = 20;
        dirty = false;
        notifyUpdate();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putLong("Destroyed", destroyed);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        destroyed = tag.getLong("Destroyed");
    }

    private Component chosenLine() {
        ItemStack choice = chosen();
        return choice.isEmpty() ? Component.translatable(KEY + "void.none")
            : Component.translatable(KEY + "void.item", choice.getHoverName());
    }

    @Override
    public List<MutableComponent> readout() {
        return List.of(Component.translatable(KEY + "void.destroyed", destroyed));
    }

    @Override
    protected void addDetails(List<Component> tooltip) {
        tooltip.add(line(chosenLine().copy(), hasChoice() ? ChatFormatting.RED : ChatFormatting.DARK_GRAY));
        tooltip.add(line(Component.translatable(KEY + "void.destroyed", destroyed), ChatFormatting.GRAY));
    }
}

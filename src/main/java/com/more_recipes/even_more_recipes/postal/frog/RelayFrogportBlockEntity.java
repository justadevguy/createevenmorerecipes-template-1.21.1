package com.more_recipes.even_more_recipes.postal.frog;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.logistics.box.PackageItem;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * Relay Frogport: paired (Frogport Whistle, sneak-click both) with a second Relay Frogport up to {@link #PAIR_RANGE} blocks away.
 * It catches packages for its own address from its chain like any frogport; every lazy tick (server, not mid-throw) it hands one of
 * them to its partner, which catches it (Create's catch animation) and, as the package is not for its own address, throws it onto
 * its own chain. A package that matches both relays' addresses stays in the first one (no ping-pong). The pair must point at each
 * other; a partner that is gone, unloaded, mid-throw, full or without a chain target just waits. Nothing scans.
 */
public class RelayFrogportBlockEntity extends PostalFrogportBlockEntity {

    /** Placement reach of the Relay Frogport (as the Compressed Frogport). */
    public static final int REACH = 16;
    /** How far apart two paired Relay Frogports may be. */
    public static final int PAIR_RANGE = 64;

    @Nullable
    private BlockPos partner;

    public RelayFrogportBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Nullable
    public BlockPos partner() {
        return partner;
    }

    public void setPartner(@Nullable BlockPos partner) {
        this.partner = partner;
        notifyUpdate();
    }

    @Override
    public void lazyTick() {
        if (level != null && !level.isClientSide() && !isAnimationInProgress())
            relay();
        super.lazyTick();
    }

    private void relay() {
        String filter = getFilterString();
        if (partner == null || filter == null || filter.isBlank() || !level.isLoaded(partner)
            || !(level.getBlockEntity(partner) instanceof RelayFrogportBlockEntity other)
            || !worldPosition.equals(other.partner) || other.target == null || other.isAnimationInProgress())
            return;
        String otherFilter = other.getFilterString();
        for (int i = 0; i < inventory.getSlots(); i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (!PackageItem.isPackage(stack) || !PackageItem.matchAddress(stack, filter)
                || otherFilter != null && !otherFilter.isBlank() && PackageItem.matchAddress(stack, otherFilter))
                continue;
            if (!ItemHandlerHelper.insertItem(other.inventory, stack.copy(), true).isEmpty())
                return;
            ItemStack box = inventory.extractItem(i, 1, false);
            other.startAnimation(box, false);
            level.playSound(null, worldPosition, SoundEvents.FROG_LONG_JUMP, SoundSource.BLOCKS, 0.6F, 1.2F);
            if (level instanceof ServerLevel server)
                server.sendParticles(ParticleTypes.POOF, worldPosition.getX() + 0.5, worldPosition.getY() + 1, worldPosition.getZ() + 0.5,
                    4, 0.2, 0.2, 0.2, 0.01);
            setChanged();
            return;
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.literal("    ").append(partner == null
            ? Component.translatable("createevenmorerecipes.postal.relay.unpaired")
            : Component.translatable("createevenmorerecipes.postal.relay.paired", partner.getX(), partner.getY(), partner.getZ()))
            .withStyle(partner == null ? ChatFormatting.GOLD : ChatFormatting.AQUA));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (partner != null)
            tag.putLong("RelayPartner", partner.asLong());
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        partner = tag.contains("RelayPartner") ? BlockPos.of(tag.getLong("RelayPartner")) : null;
    }
}

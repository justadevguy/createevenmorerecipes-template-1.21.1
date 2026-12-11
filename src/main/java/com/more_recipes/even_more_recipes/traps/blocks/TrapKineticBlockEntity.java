package com.more_recipes.even_more_recipes.traps.blocks;

import java.util.UUID;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.traps.TrapOwnership;
import com.more_recipes.even_more_recipes.traps.TrapOwnership.TrapFilterMode;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Shared KineticBlockEntity for SU-powered traps (Catapult Pad, Spinning Grinder) with ownership & filter support.
 */
public class TrapKineticBlockEntity extends KineticBlockEntity {

    @Nullable
    private UUID owner;
    private TrapFilterMode filterMode = TrapFilterMode.HOSTILES_ONLY;
    private boolean executioner;

    public TrapKineticBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TrapKineticBlockEntity(BlockPos pos, BlockState state) {
        this(com.more_recipes.even_more_recipes.traps.Traps.TRAP_KINETIC_BE.get(), pos, state);
    }

    public void setOwner(@Nullable UUID owner) {
        this.owner = owner;
        setChanged();
    }

    public TrapFilterMode getFilterMode() {
        return filterMode;
    }

    public void cycleFilterMode() {
        this.filterMode = this.filterMode.next();
        notifyUpdate();
    }

    public boolean isExecutioner() {
        return executioner;
    }

    public boolean installExecutioner() {
        if (this.executioner) {
            return false;
        }
        this.executioner = true;
        notifyUpdate();
        return true;
    }

    public boolean shouldTrigger(Entity entity) {
        return level != null && TrapOwnership.shouldTarget(level, filterMode, owner, entity);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (owner != null) {
            tag.putUUID("Owner", owner);
        }
        tag.putString("FilterMode", filterMode.id);
        if (executioner) {
            tag.putBoolean("Executioner", true);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
        filterMode = tag.contains("FilterMode") ? TrapFilterMode.byName(tag.getString("FilterMode")) : TrapFilterMode.HOSTILES_ONLY;
        executioner = tag.getBoolean("Executioner");
    }
}

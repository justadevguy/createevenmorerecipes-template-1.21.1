package com.more_recipes.even_more_recipes.traps;

import java.util.UUID;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.traps.TrapOwnership.TrapFilterMode;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Lightweight BlockEntity storing trap owner UUID, friendly-fire filter mode, and Executioner upgrade state.
 */
public class TrapOwnerBlockEntity extends BlockEntity {

    @Nullable
    private UUID owner;
    private TrapFilterMode filterMode = TrapFilterMode.HOSTILES_ONLY;
    private boolean executioner;

    public TrapOwnerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TrapOwnerBlockEntity(BlockPos pos, BlockState state) {
        this(Traps.TRAP_OWNER_BE.get(), pos, state);
    }

    @Nullable
    public UUID getOwner() {
        return owner;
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
        sync();
    }

    public boolean isExecutioner() {
        return executioner;
    }

    public boolean installExecutioner() {
        if (this.executioner) {
            return false;
        }
        this.executioner = true;
        sync();
        return true;
    }

    protected void sync() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (owner != null) {
            tag.putUUID("Owner", owner);
        }
        tag.putString("FilterMode", filterMode.id);
        if (executioner) {
            tag.putBoolean("Executioner", true);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
        filterMode = tag.contains("FilterMode") ? TrapFilterMode.byName(tag.getString("FilterMode")) : TrapFilterMode.HOSTILES_ONLY;
        executioner = tag.getBoolean("Executioner");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag, registries);
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}

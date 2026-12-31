package com.more_recipes.even_more_recipes.logext;

import java.util.Locale;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import com.simibubi.create.content.logistics.packagerLink.PackagerLinkBlock;
import com.simibubi.create.content.logistics.packagerLink.PackagerLinkBlockEntity;
import com.simibubi.create.content.logistics.vault.ItemVaultBlock;
import com.simibubi.create.content.logistics.vault.ItemVaultBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.Capabilities;

/**
 * What a Logistics Extension bolts onto (guide: {@code guide/systems/logistics-extensions.md}). Chat 1 builds the vault
 * extensions; the link and gauge kinds already have their host tests so the framework is the same for all three.
 * Hosts include this mod's own blocks: every tier vault extends Create's vault, the Priority and Reserve Links extend the
 * Stock Link and the Advanced and Parallel gauges are Factory Gauge block entities.
 */
public enum LogExtKind {
    /** Any Item Vault (Create's or a metal tier vault), on any block of the multiblock. */
    VAULT,
    /** A Stock Link (and the Priority / Reserve Links). */
    LINK,
    /** A Factory Gauge (and the Advanced / Parallel gauges). */
    GAUGE,
    /** Any of the three (the Extension Readout Gauge). */
    ANY,
    /** Hosts of the plates of {@code attachkit}: anything that holds items, fluid, or any Workshop machine. */
    INVENTORY,
    TANK,
    MACHINE;

    /** Lang segment: {@code vault}, {@code link}, {@code gauge}. */
    public String key() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** Block-state only test (placement and shape updates need no block entity). */
    public boolean isHostBlock(BlockState state) {
        return switch (this) {
            case VAULT -> state.getBlock() instanceof ItemVaultBlock;
            case LINK -> state.getBlock() instanceof PackagerLinkBlock;
            case GAUGE -> state.getBlock() instanceof FactoryPanelBlock;
            case ANY -> VAULT.isHostBlock(state) || LINK.isHostBlock(state) || GAUGE.isHostBlock(state);
            case INVENTORY, TANK, MACHINE -> state.hasBlockEntity();
        };
    }

    public boolean isHost(@Nullable BlockEntity be) {
        return switch (this) {
            case VAULT -> be instanceof ItemVaultBlockEntity;
            case LINK -> be instanceof PackagerLinkBlockEntity;
            case GAUGE -> be instanceof FactoryPanelBlockEntity;
            case ANY -> VAULT.isHost(be) || LINK.isHost(be) || GAUGE.isHost(be);
            case INVENTORY -> holds(be, Capabilities.ItemHandler.BLOCK);
            case TANK -> holds(be, Capabilities.FluidHandler.BLOCK);
            case MACHINE -> be instanceof WorkshopMachineBlockEntity<?>;
        };
    }

    /** Whether an extension may touch the {@code face} of the host (the host's side that faces the extension). */
    public boolean acceptsFace(LevelReader level, BlockPos hostPos, BlockState hostState, Direction face) {
        return true;
    }

    /**
     * The host block entity an extension at {@code extensionPos} whose back faces {@code towards} is attached to, or
     * null: the block entity must be a host of this kind, the face must be accepted and the chunk must be loaded.
     */
    public @Nullable BlockEntity hostAt(LevelReader level, BlockPos extensionPos, Direction towards) {
        BlockPos hostPos = extensionPos.relative(towards);
        if (!level.hasChunkAt(hostPos))
            return null;
        BlockEntity be = level.getBlockEntity(hostPos);
        if (!isHost(be) || !acceptsFace(level, hostPos, level.getBlockState(hostPos), towards.getOpposite()))
            return null;
        return be;
    }

    /** Placement helper: is there a host on the {@code towards} side of {@code pos}? */
    public boolean hasHost(LevelReader level, BlockPos pos, Direction towards) {
        BlockPos hostPos = pos.relative(towards);
        if (this == INVENTORY || this == TANK || this == MACHINE)
            return hostAt(level, pos, towards) != null;
        return level.hasChunkAt(hostPos) && isHostBlock(level.getBlockState(hostPos))
            && acceptsFace(level, hostPos, level.getBlockState(hostPos), towards.getOpposite());
    }

    private static boolean holds(@Nullable BlockEntity be, BlockCapability<?, Direction> capability) {
        return be != null && be.getLevel() != null && !(be instanceof LogExtBlockEntity)
            && be.getLevel().getCapability(capability, be.getBlockPos(), null) != null;
    }
}

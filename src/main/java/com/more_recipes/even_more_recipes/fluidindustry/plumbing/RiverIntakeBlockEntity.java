package com.more_recipes.even_more_recipes.fluidindustry.plumbing;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * In a river or swamp biome, with water below or beside it, adds {@value #AMOUNT} mB ({@value #COMPRESSED_AMOUNT} for the
 * Compressed one) of Silt Water to its tank every {@value #INTERVAL} ticks. No power; drained by pipes.
 */
public class RiverIntakeBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int INTERVAL = 20;
    public static final int AMOUNT = 100;
    public static final int COMPRESSED_AMOUNT = 400;
    public static final int CAPACITY = 4000;
    public static final int COMPRESSED_CAPACITY = 32000;

    private final boolean compressed;
    private final int offset;
    public final FluidTank tank;
    private boolean dirty;

    public RiverIntakeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state);
        this.compressed = compressed;
        offset = Math.floorMod(pos.hashCode(), INTERVAL);
        tank = new FluidTank(compressed ? COMPRESSED_CAPACITY : CAPACITY) {
            @Override
            protected void onContentsChanged() {
                dirty = true;
                setChanged();
            }
        };
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    /** Water below or on a side, in a river or swamp biome. */
    public boolean inRiver() {
        var biome = level.getBiome(worldPosition);
        if (!biome.is(BiomeTags.IS_RIVER) && !biome.is(Tags.Biomes.IS_SWAMP))
            return false;
        for (Direction direction : Direction.values())
            if (direction != Direction.UP && level.getFluidState(worldPosition.relative(direction)).is(FluidTags.WATER))
                return true;
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || level.getGameTime() % INTERVAL != offset)
            return;
        if (tank.getSpace() > 0 && inRiver())
            tank.fill(new FluidStack(BronzePlumbing.SILT_WATER.source().get(), compressed ? COMPRESSED_AMOUNT : AMOUNT),
                IFluidHandler.FluidAction.EXECUTE);
        if (dirty) {
            dirty = false;
            sendData();
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        tank.readFromNBT(registries, tag.getCompound("Tank"));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        PlumbingText.line(tooltip, getBlockState().getBlock().getName(), ChatFormatting.WHITE);
        if (!inRiver())
            PlumbingText.line(tooltip, Component.translatable(PlumbingText.KEY + "intake.dry"), ChatFormatting.GOLD);
        PlumbingText.tank(tooltip, tank);
        return true;
    }
}

package com.more_recipes.even_more_recipes.water;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.util.device.SmartDevice;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * While powered from any side but the top, pushes the block above it up by one on a ram, for High-Pressure Water; without power it lets
 * the block down again. Block entities, unbreakable blocks and anything a piston would not push stay where they are.
 */
public class HydraulicJackBlockEntity extends SmartDevice {
    public static final int STROKE = 250;

    private final FluidTank pressure = parts.input("pressurised", 2000,
        stack -> BuiltInRegistries.FLUID.getKey(stack.getFluid()).equals(WaterPressure5.PRESSURE_WATER));
    private boolean raised;

    public HydraulicJackBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || level.getGameTime() % 5 != 0)
            return;
        BlockPos ram = worldPosition.above();
        if (raised && !level.getBlockState(ram).is(WaterPressure5.JACK_RAM.get())) {
            raised = false;
            setChanged();
        }
        boolean powered = powered();
        if (powered && !raised)
            raise(ram, ram.above());
        else if (!powered && raised)
            lower(ram, ram.above());
    }

    private boolean powered() {
        for (Direction side : Direction.values())
            if (side != Direction.UP && level.hasSignal(worldPosition.relative(side), side))
                return true;
        return false;
    }

    private void raise(BlockPos from, BlockPos to) {
        BlockState load = level.getBlockState(from);
        if (pressure.getFluidAmount() < STROKE || level.isOutsideBuildHeight(to) || !movable(load, from)
            || !level.getBlockState(to).canBeReplaced() || !level.getFluidState(to).isEmpty())
            return;
        pressure.drain(STROKE, IFluidHandler.FluidAction.EXECUTE);
        liftRiders(to);
        level.setBlock(to, load, Block.UPDATE_ALL);
        level.setBlock(from, WaterPressure5.JACK_RAM.get().defaultBlockState(), Block.UPDATE_ALL);
        raised = true;
        level.playSound(null, worldPosition, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 0.6f, 0.8f);
        parts.changed();
    }

    private void lower(BlockPos ram, BlockPos from) {
        BlockState load = level.getBlockState(from);
        if (movable(load, from)) {
            level.setBlock(ram, load, Block.UPDATE_ALL);
            level.setBlock(from, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        } else {
            level.setBlock(ram, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        }
        raised = false;
        level.playSound(null, worldPosition, SoundEvents.PISTON_CONTRACT, SoundSource.BLOCKS, 0.6f, 0.8f);
        setChanged();
    }

    private boolean movable(BlockState state, BlockPos at) {
        return !state.isAir() && !state.hasBlockEntity() && state.getFluidState().isEmpty() && state.getDestroySpeed(level, at) >= 0
            && state.getPistonPushReaction() == PushReaction.NORMAL && !state.is(WaterPressure5.JACK_RAM.get());
    }

    /** Whoever stands on the block goes up with it. */
    private void liftRiders(BlockPos to) {
        Vec3 centre = SableCompat.toGlobal(level, worldPosition, Vec3.atCenterOf(to));
        for (Entity rider : level.getEntities((Entity) null, AABB.ofSize(centre, 1, 1, 1), e -> e.getY() >= centre.y - 0.6))
            rider.teleportTo(rider.getX(), rider.getY() + 1, rider.getZ());
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putBoolean("Raised", raised);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        raised = tag.getBoolean("Raised");
    }
}

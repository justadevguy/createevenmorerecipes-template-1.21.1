package com.more_recipes.even_more_recipes.infrastructure.utility;

import java.util.List;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * The Steam Vent's logic. It is active (blockstate {@code active}, decided on the server) when it holds at least
 * {@value #WATER_PER_TICK} mB of water, the block below is Heated or Superheated and it is not powered. While active it
 * uses {@value #WATER_PER_TICK} mB per tick and lifts the entities in the 1-wide column above it, {@value #HEIGHT_HEATED}
 * blocks high over Heated, {@value #HEIGHT_SUPERHEATED} over Superheated. Both logical sides apply the lift, each from
 * the blockstate, so players are carried smoothly (the client moves them, the server resets their fall distance).
 * Sneaking entities and flying players are left alone.
 */
public class SteamVentBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int CAPACITY = 1000;
    public static final int WATER_PER_TICK = 2;
    public static final int HEIGHT_HEATED = 6;
    public static final int HEIGHT_SUPERHEATED = 12;
    /** The heat below and the redstone signal are looked at this often (ticks). */
    private static final int CHECK_INTERVAL = 5;
    private static final int SYNC_INTERVAL = 20;

    private final FluidTank tank = new FluidTank(CAPACITY, stack -> stack.is(Fluids.WATER)) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };
    private final IFluidHandler fluidHandler = new FillOnly();

    private int checkCooldown;
    private int syncCooldown;
    private int height;
    private boolean powered;
    private int lastSyncedWater = -1;

    public SteamVentBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public IFluidHandler fluidHandler() {
        return fluidHandler;
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    /** The column height for the heat of the block below, 0 if it is not Heated. */
    private static int heightFor(HeatLevel heat) {
        return heat == HeatLevel.SEETHING ? HEIGHT_SUPERHEATED : heat == HeatLevel.KINDLED ? HEIGHT_HEATED : 0;
    }

    private void refresh() {
        height = heightFor(Utilities.heatOf(level.getBlockState(worldPosition.below())));
        powered = !level.isClientSide && level.hasNeighborSignal(worldPosition);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        if (checkCooldown-- <= 0) {
            checkCooldown = CHECK_INTERVAL - 1;
            refresh();
        }

        boolean active = getBlockState().getValue(SteamVentBlock.ACTIVE);
        if (!level.isClientSide) {
            boolean should = height > 0 && !powered && tank.getFluidAmount() >= WATER_PER_TICK;
            if (should != active) {
                level.setBlock(worldPosition, getBlockState().setValue(SteamVentBlock.ACTIVE, should), 3);
                active = should;
            }
            if (active)
                tank.drain(WATER_PER_TICK, IFluidHandler.FluidAction.EXECUTE);
            if (syncCooldown-- <= 0) {
                syncCooldown = SYNC_INTERVAL - 1;
                if (lastSyncedWater != tank.getFluidAmount()) {
                    lastSyncedWater = tank.getFluidAmount();
                    sendData();
                }
            }
        }
        if (!active || height <= 0)
            return;

        lift();
        if (level.isClientSide && level.random.nextInt(2) == 0)
            level.addParticle(ParticleTypes.CLOUD, worldPosition.getX() + 0.2 + level.random.nextDouble() * 0.6,
                worldPosition.getY() + 1.05, worldPosition.getZ() + 0.2 + level.random.nextDouble() * 0.6,
                0, 0.1 + level.random.nextDouble() * 0.05, 0);
    }

    /** Pushes every liftable entity of the column upwards, fast at the bottom and gently towards the top. */
    private void lift() {
        Vec3 up = UtilityColumn.up(level, worldPosition);
        double bottom = worldPosition.getY() + 1;
        for (Entity entity : UtilityColumn.entitiesIn(level, worldPosition, height)) {
            double h = SableCompat.toFrameOf(level, worldPosition, entity.position()).y - bottom;
            double fraction = Math.max(0, Math.min(1, h / height));
            double target = 0.06 + 0.4 * (1 - fraction);
            Vec3 motion = entity.getDeltaMovement();
            double current = motion.dot(up);
            if (current < target)
                entity.setDeltaMovement(motion.add(up.scale(Math.min(target - current, 0.2))));
            entity.resetFallDistance();
            if (height >= HEIGHT_SUPERHEATED && fraction >= 0.9 && entity instanceof net.minecraft.server.level.ServerPlayer serverPlayer)
                com.more_recipes.even_more_recipes.infrastructure.InfrastructureAdvancements.LIFT_OFF.get().trigger(serverPlayer);
            if (!level.isClientSide && !(entity instanceof net.minecraft.world.entity.player.Player))
                entity.hurtMarked = true;
        }
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        tank.readFromNBT(registries, compound.getCompound("Tank"));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.steam_vent")));
        CreateLang.builder()
            .add(Component.translatable("createevenmorerecipes.steam_vent.water").withStyle(ChatFormatting.GRAY))
            .space()
            .add(Component.translatable("createevenmorerecipes.steam_vent.mb", tank.getFluidAmount(), CAPACITY)
                .withStyle(ChatFormatting.AQUA))
            .forGoggles(tooltip, 1);
        boolean active = getBlockState().getValue(SteamVentBlock.ACTIVE);
        String state = active ? "active" : tank.getFluidAmount() < WATER_PER_TICK ? "no_water" : "idle";
        tooltip.add(Component.literal("     ").append(Component.translatable("createevenmorerecipes.steam_vent.state." + state)
            .withStyle(active ? ChatFormatting.GREEN : ChatFormatting.YELLOW)));
        return true;
    }

    /** Water in from any side but the top; nothing can be taken out. */
    private class FillOnly implements IFluidHandler {
        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int index) {
            return tank.getFluid();
        }

        @Override
        public int getTankCapacity(int index) {
            return CAPACITY;
        }

        @Override
        public boolean isFluidValid(int index, FluidStack stack) {
            return stack.is(Fluids.WATER);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return tank.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return FluidStack.EMPTY;
        }
    }
}

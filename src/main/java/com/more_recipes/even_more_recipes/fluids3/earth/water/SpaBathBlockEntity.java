package com.more_recipes.even_more_recipes.fluids3.earth.water;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.more_recipes.even_more_recipes.fluids3.Fluids3;
import com.more_recipes.even_more_recipes.util.OneTankFluidHandler;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * The Spa Bath: one {@value #CAPACITY} mB tank that takes only Hot Spring Water, Warm Water or Thermal Mud (buckets and pipes
 * fill it, nothing drains it). An empty-handed click soaks: {@value #SOAK_COST} mB, {@value #COOLDOWN} ticks apart per
 * player. Water: Regeneration II for 10 s and Poison removed. Mud: Resistance I for 60 s, Regeneration I for 10 s and Slowness removed.
 */
public class SpaBathBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final String KEY = "createevenmorerecipes.fluids3.water.";
    public static final int CAPACITY = 1000;
    public static final int SOAK_COST = 100;
    public static final int COOLDOWN = 200;

    private final FluidTank tank = new FluidTank(CAPACITY, SpaBathBlockEntity::accepts) {
        @Override
        protected void onContentsChanged() {
            setChanged();
            updateFill();
            tankDirty = true;
        }
    };
    private final IFluidHandler handler = OneTankFluidHandler.fillOnly(tank, CAPACITY, stack -> accepts(stack));
    private final Map<UUID, Long> lastSoak = new HashMap<>();
    private boolean tankDirty;

    public SpaBathBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    private static boolean accepts(FluidStack stack) {
        Fluid fluid = stack.getFluid();
        return fluid == Fluids3.HOT_SPRING_WATER.source().get() || fluid == Fluids3.WARM_WATER.source().get() || isMud(fluid);
    }

    private static boolean isMud(Fluid fluid) {
        return fluid == Fluids3.THERMAL_MUD.source().get();
    }

    public FluidTank tank() {
        return tank;
    }

    public IFluidHandler fluidHandler() {
        return handler;
    }

    private void updateFill() {
        if (level == null || level.isClientSide)
            return;
        int fill = tank.isEmpty() ? 0 : isMud(tank.getFluid().getFluid()) ? 2 : 1;
        BlockState state = getBlockState();
        if (state.hasProperty(SpaBathBlock.FILL) && state.getValue(SpaBathBlock.FILL) != fill)
            level.setBlock(worldPosition, state.setValue(SpaBathBlock.FILL, fill), 3);
    }

    @Override
    public void tick() {
        super.tick();
        if (tankDirty && level != null && !level.isClientSide && level.getGameTime() % 5 == 0) {
            tankDirty = false;
            sendData();
        }
    }

    /** Server side: one soak by a player (messages on the action bar). */
    public void soak(Player player) {
        if (level == null || level.isClientSide)
            return;
        long now = level.getGameTime();
        Long last = lastSoak.get(player.getUUID());
        if (last != null && now >= last && now - last < COOLDOWN) {
            player.displayClientMessage(Component.translatable(KEY + "soak.cooldown", (COOLDOWN - (now - last) + 19) / 20), true);
            return;
        }
        if (tank.getFluidAmount() < SOAK_COST) {
            player.displayClientMessage(Component.translatable(KEY + "soak.empty", SOAK_COST), true);
            return;
        }
        boolean mud = isMud(tank.getFluid().getFluid());
        tank.drain(SOAK_COST, IFluidHandler.FluidAction.EXECUTE);
        if (mud) {
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 1200, 0));
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 0));
            player.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
        } else {
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1));
            player.removeEffect(MobEffects.POISON);
        }
        lastSoak.values().removeIf(time -> now < time || now - time >= COOLDOWN);
        lastSoak.put(player.getUUID(), now);
        level.playSound(null, worldPosition, SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, SoundSource.BLOCKS, 1f, 1f);
        player.displayClientMessage(Component.translatable(KEY + (mud ? "soak.mud" : "soak.water")), true);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        containedFluidTooltip(tooltip, isPlayerSneaking, tank);
        return true;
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
}

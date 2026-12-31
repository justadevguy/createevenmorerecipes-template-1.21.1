package com.more_recipes.even_more_recipes.booster;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.lubrication.Lubrications;
import com.more_recipes.even_more_recipes.maintenance.BuffChannel;
import com.more_recipes.even_more_recipes.maintenance.BuffGrade;
import com.more_recipes.even_more_recipes.maintenance.BuffGrades;
import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;
import com.more_recipes.even_more_recipes.util.OneTankFluidHandler;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * The Afterburner (Booster Fluids chat 3): fluid Overdrive. A 2,000 mB tank that takes Rocket Kerosene (x2.5) or
 * Hypergolic Fuel (x3). On a rising redstone edge every machine on its six faces that can take a burst gets one: 20 s of
 * the grade's speed (under the speed cap), then the same Overdrive cooldown as a charge (2 min, halved by Cooling). A
 * machine in cooldown is skipped and costs nothing. A burst costs 100 mB of Kerosene or 200 mB of Hypergolic Fuel
 * ({@link BuffGrades#burstCost}); Compressed machines pay their {@link Lubrications#costMultiplier}.
 */
public class AfterburnerBlockEntity extends BlockEntity implements IHaveGoggleInformation {

    public static final int CAPACITY = 2000;
    private static final int SEND_INTERVAL = 10;
    private static final String KEY = "createevenmorerecipes.maintenance.attachment.";

    private final FluidTank tank = new FluidTank(CAPACITY, stack -> BuffGrades.isBurst(BuffGrades.forFluid(stack.getFluid()))) {
        @Override
        protected void onContentsChanged() {
            dirty = true;
            setChanged();
            if (level != null && !level.isClientSide) {
                int signal = comparatorSignal();
                if (signal != lastSignal) {
                    lastSignal = signal;
                    level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
                }
            }
        }
    };
    private final IFluidHandler handler = OneTankFluidHandler.fillOnly(tank);
    private boolean dirty;
    private long lastSent;
    private int lastSignal;

    public AfterburnerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public FluidTank tank() {
        return tank;
    }

    public IFluidHandler fluidHandler() {
        return handler;
    }

    public int comparatorSignal() {
        int amount = tank.getFluidAmount();
        return amount <= 0 ? 0 : Math.min(15, 1 + amount * 14 / tank.getCapacity());
    }

    /** The grade of the held fluid, or null when empty. */
    public @Nullable BuffGrade grade() {
        return tank.isEmpty() ? null : BuffGrades.forFluid(tank.getFluid().getFluid());
    }

    /** The machines on the six faces that take an Overdrive burst, without duplicates. */
    public List<BlockEntity> targets() {
        List<BlockEntity> targets = new ArrayList<>(6);
        if (level == null)
            return targets;
        for (Direction direction : Direction.values()) {
            BlockEntity machine = MachineBuffs.targetAt(level, worldPosition.relative(direction), BuffChannel.OVERDRIVE);
            if (machine != null && !targets.contains(machine))
                targets.add(machine);
        }
        return targets;
    }

    /** The redstone pulse: bursts every neighbour that can take one and is paid for. Returns how many were fired. */
    public int fire() {
        if (level == null || level.isClientSide)
            return 0;
        BuffGrade grade = grade();
        if (grade == null)
            return 0;
        int fired = 0;
        for (BlockEntity machine : targets()) {
            int cost = BuffGrades.burstCost(grade) * Lubrications.costMultiplier(machine);
            if (tank.getFluidAmount() < cost || !MachineBuffs.canApply(machine, grade))
                continue;
            if (!MachineBuffs.apply(machine, grade, grade.ticks()))
                continue;
            tank.drain(cost, IFluidHandler.FluidAction.EXECUTE);
            fired++;
            if (level instanceof ServerLevel server) {
                BlockPos at = machine.getBlockPos();
                server.sendParticles(ParticleTypes.FLAME, at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5,
                    14, 0.4, 0.4, 0.4, 0.04);
                server.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5,
                    8, 0.4, 0.4, 0.4, 0.05);
            }
        }
        if (fired > 0) {
            level.playSound(null, worldPosition, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.9f, 0.7f);
            if (level.getNearestPlayer(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5,
                12, false) instanceof ServerPlayer player)
                BoosterAdvancements.AFTERBURNER.get().trigger(player);
        }
        return fired;
    }

    public void serverTick() {
        if (dirty && level.getGameTime() - lastSent >= SEND_INTERVAL) {
            dirty = false;
            lastSent = level.getGameTime();
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    // ---- Saving and syncing -------------------------------------------------------------------------------------

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Fluid", tank.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        tank.readFromNBT(registries, tag.getCompound("Fluid"));
        lastSignal = comparatorSignal();
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    // ---- Goggles ------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        FluidStack fluid = tank.getFluid();
        tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "fluid", tank.getFluidAmount(),
            tank.getCapacity(), fluid.isEmpty() ? Component.translatable(KEY + "empty") : fluid.getHoverName()))
            .withStyle(BuffChannel.OVERDRIVE.color()));
        BuffGrade grade = grade();
        if (grade != null)
            tooltip.add(Component.literal("    ").append(Component.translatable(
                "createevenmorerecipes.booster.afterburner.bursts", tank.getFluidAmount() / Math.max(1, BuffGrades.burstCost(grade)),
                BuffGrades.burstCost(grade), MachineBuffs.time(grade.ticks()))).withStyle(ChatFormatting.GRAY));
        List<BlockEntity> targets = targets();
        if (targets.isEmpty())
            tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "no_machine"))
                .withStyle(ChatFormatting.DARK_GRAY));
        for (BlockEntity target : targets) {
            BuffGrade active = MachineBuffs.active(target, BuffChannel.OVERDRIVE);
            BuffGrade cooldown = MachineBuffs.active(target, BuffChannel.COOLDOWN);
            Component name = target.getBlockState().getBlock().getName();
            Component line;
            if (active != null)
                line = Component.translatable(KEY + "target_on", name, MachineBuffs.effect(target, active))
                    .withStyle(BuffChannel.OVERDRIVE.color());
            else if (cooldown != null)
                line = Component.translatable("createevenmorerecipes.booster.afterburner.cooldown", name,
                    MachineBuffs.time(MachineBuffs.remainingTicks(target, BuffChannel.COOLDOWN))).withStyle(ChatFormatting.RED);
            else
                line = Component.translatable("createevenmorerecipes.booster.afterburner.ready", name)
                    .withStyle(ChatFormatting.GREEN);
            tooltip.add(Component.literal("    ").append(line));
        }
        return true;
    }

    // ---- Capability ---------------------------------------------------------------------------------------------
}

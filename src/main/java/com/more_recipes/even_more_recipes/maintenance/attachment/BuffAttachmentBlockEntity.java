package com.more_recipes.even_more_recipes.maintenance.attachment;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.booster.BoosterAdvancements;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.lubrication.Lubrications;
import com.more_recipes.even_more_recipes.maintenance.BuffChannel;
import com.more_recipes.even_more_recipes.maintenance.BuffGrade;
import com.more_recipes.even_more_recipes.maintenance.BuffGrades;
import com.more_recipes.even_more_recipes.maintenance.BuffReturns;
import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * The tanks and brain of a Maintenance attachment: the Coolant Jacket (Cooling), the Cutting Fluid Nozzle (Cutting
 * Fluid) and the Oxygen Lance (Fuel Economy, on heaters; B12), and their Compressed versions (all six neighbours,
 * {@link #COMPRESSED_FACTOR}x tanks). Every {@link Lubrications#CHECK_INTERVAL} ticks (staggered) each target that needs
 * it gets {@link MachineBuffs#GRANT_TICKS} more for {@link MachineBuffs#topUpCost} mB, as Drip Oilers do. What the
 * grade gives back ({@link BuffReturns}: Spent Oil, Spent Coolant, Brine, Nitrogen) goes to the return tank (Jacket and
 * Nozzle only); a return tank that can't take it stops that grade. Water and oxygen give nothing back. The Supercompressed
 * versions have 4x the Compressed tanks and check every {@value #SUPER_CHECK_INTERVAL} ticks (1.5x as often).
 */
public class BuffAttachmentBlockEntity extends BlockEntity implements IHaveGoggleInformation {

    public static final int FLUID_CAPACITY = 1000;
    /** Booster Injector tank (Booster Fluids): 2,000 mB, 16,000 mB Compressed. */
    public static final int BOOSTER_CAPACITY = 2000;
    public static final int SPENT_CAPACITY = 2000;
    public static final int COMPRESSED_FACTOR = 8;
    /** Ticks between checks of a Supercompressed attachment ({@link Lubrications#CHECK_INTERVAL} / 1.5, rounded). */
    public static final int SUPER_CHECK_INTERVAL = 13;
    private static final int SEND_INTERVAL = 10;
    private static final String KEY = "createevenmorerecipes.maintenance.attachment.";

    /** Null for a Booster Injector: it takes any booster fluid and feeds the channel of whatever it holds. */
    private final @Nullable BuffChannel channel;
    private final boolean compressed;
    private final CompressionTier tier;
    private final FluidTank tank;
    private final @Nullable FluidTank spentTank;
    private final IFluidHandler handler = new Handler();
    private float spentRemainder;
    private boolean dirty;
    private long lastSent;
    private int lastSignal;

    public BuffAttachmentBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state,
                                     @Nullable BuffChannel channel, boolean compressed) {
        super(type, pos, state);
        this.channel = channel;
        this.compressed = compressed;
        this.tier = WorkshopMachines.tierOf(compressed, state);
        int factor = compressed ? tier.tanks(COMPRESSED_FACTOR) : 1;
        tank = new FluidTank((channel == null ? BOOSTER_CAPACITY : FLUID_CAPACITY) * factor, this::accepts) {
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
        // Return tank (B12: Cooling too): whatever the paid grade gives back, one fluid at a time (BuffReturns).
        spentTank = channel == null || channel == BuffChannel.CUTTING || channel == BuffChannel.COOLING ? new FluidTank(SPENT_CAPACITY * factor,
            stack -> BuffReturns.isReturnFluid(stack.getFluid())) {
            @Override
            protected void onContentsChanged() {
                dirty = true;
                setChanged();
            }
        } : null;
    }

    private boolean accepts(FluidStack stack) {
        BuffGrade grade = BuffGrades.forFluid(stack.getFluid());
        if (channel == null)
            return BuffGrades.isBooster(grade);
        return grade != null && grade.channel() == channel;
    }

    /** The channel this attachment feeds now: its own, or for a Booster Injector the one of the fluid it holds (Cooling when empty). */
    public BuffChannel channel() {
        if (channel != null)
            return channel;
        BuffGrade grade = tank.isEmpty() ? null : BuffGrades.forFluid(tank.getFluid().getFluid());
        return grade == null ? BuffChannel.COOLING : grade.channel();
    }

    public boolean isBooster() {
        return channel == null;
    }

    public boolean isCompressed() {
        return compressed;
    }

    public CompressionTier tier() {
        return tier;
    }

    public FluidTank tank() {
        return tank;
    }

    public @Nullable FluidTank spentTank() {
        return spentTank;
    }

    /** The fluid capability for {@code side}: null for the machine side of a single attachment. */
    public @Nullable IFluidHandler fluidHandler(@Nullable Direction side) {
        if (!compressed && side != null && getBlockState().hasProperty(BuffAttachmentBlock.FACING)
            && side == getBlockState().getValue(BuffAttachmentBlock.FACING).getOpposite())
            return null;
        return handler;
    }

    public int comparatorSignal() {
        int amount = tank.getFluidAmount();
        return amount <= 0 ? 0 : Math.min(15, 1 + amount * 14 / tank.getCapacity());
    }

    /** The machines this attachment feeds, without duplicates. */
    public List<BlockEntity> targets() {
        List<BlockEntity> targets = new ArrayList<>(compressed ? 6 : 1);
        if (level == null)
            return targets;
        if (compressed) {
            for (Direction direction : Direction.values())
                addTarget(targets, worldPosition.relative(direction));
        } else if (getBlockState().hasProperty(BuffAttachmentBlock.FACING)) {
            addTarget(targets, worldPosition.relative(getBlockState().getValue(BuffAttachmentBlock.FACING).getOpposite()));
        }
        return targets;
    }

    private void addTarget(List<BlockEntity> targets, BlockPos pos) {
        BlockEntity machine = MachineBuffs.targetAt(level, pos, channel());
        if (machine != null && !targets.contains(machine))
            targets.add(machine);
    }

    // ---- Ticking ------------------------------------------------------------------------------------------------

    public void serverTick() {
        long now = level.getGameTime();
        if (Math.floorMod(now + worldPosition.hashCode(),
            tier == CompressionTier.SUPER ? SUPER_CHECK_INTERVAL : Lubrications.CHECK_INTERVAL) == 0)
            grant();
        if (dirty && now - lastSent >= SEND_INTERVAL) {
            dirty = false;
            lastSent = now;
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    private void grant() {
        if (tank.isEmpty())
            return;
        BuffGrade grade = BuffGrades.forFluid(tank.getFluid().getFluid());
        if (grade == null)
            return;
        for (BlockEntity target : targets()) {
            int cost = MachineBuffs.topUpCost(target, grade);
            if (cost <= 0 || tank.getFluidAmount() < cost)
                continue;
            if (!BuffReturns.room(spentTank, spentRemainder, grade, cost))
                continue;
            if (!MachineBuffs.apply(target, grade, MachineBuffs.GRANT_TICKS))
                continue;
            if ((channel == null || grade == BuffGrades.OZONE) && level.getNearestPlayer(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                worldPosition.getZ() + 0.5, 12, false) instanceof ServerPlayer player)
                BoosterAdvancements.granted(player, grade);
            tank.drain(cost, IFluidHandler.FluidAction.EXECUTE);
            spentRemainder = BuffReturns.give(spentTank, spentRemainder, grade, cost);
            setChanged();
        }
    }

    // ---- Saving and syncing ---------------------------------------------------------------------------------------

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Fluid", tank.writeToNBT(registries, new CompoundTag()));
        if (spentTank != null)
            tag.put("Spent", spentTank.writeToNBT(registries, new CompoundTag()));
        tag.putFloat("SpentRemainder", spentRemainder);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        tank.readFromNBT(registries, tag.getCompound("Fluid"));
        if (spentTank != null)
            spentTank.readFromNBT(registries, tag.getCompound("Spent"));
        spentRemainder = tag.getFloat("SpentRemainder");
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
        tier.addGoggleLine(tooltip);
        FluidStack fluid = tank.getFluid();
        tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "fluid", tank.getFluidAmount(),
            tank.getCapacity(), fluid.isEmpty() ? Component.translatable(KEY + "empty") : fluid.getHoverName()))
            .withStyle(channel().color()));
        if (spentTank != null)
            tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "spent", spentTank.getFluidAmount(),
                spentTank.getCapacity(), spentTank.isEmpty() ? Component.translatable(KEY + "empty")
                    : spentTank.getFluid().getHoverName())).withStyle(spentTank.getSpace() == 0 ? ChatFormatting.RED : ChatFormatting.GRAY));
        List<BlockEntity> targets = targets();
        if (targets.isEmpty())
            tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "no_machine"))
                .withStyle(ChatFormatting.DARK_GRAY));
        for (BlockEntity target : targets) {
            BuffGrade active = MachineBuffs.active(target, channel());
            Component name = target.getBlockState().getBlock().getName();
            tooltip.add(Component.literal("    ").append(active == null
                ? Component.translatable(KEY + "target_off", name).withStyle(ChatFormatting.DARK_GRAY)
                : Component.translatable(KEY + "target_on", name, MachineBuffs.effect(target, active))
                    .withStyle(channel().color())));
        }
        return true;
    }

    // ---- Capability ---------------------------------------------------------------------------------------------

    /** Tank 0 takes the channel's fluids and gives none; tank 1 (Cooling, Cutting) gives the return fluid and takes none. */
    private class Handler implements IFluidHandler {
        @Override
        public int getTanks() {
            return spentTank == null ? 1 : 2;
        }

        @Override
        public FluidStack getFluidInTank(int t) {
            return t == 0 ? tank.getFluid() : spentTank.getFluid();
        }

        @Override
        public int getTankCapacity(int t) {
            return t == 0 ? tank.getCapacity() : spentTank.getCapacity();
        }

        @Override
        public boolean isFluidValid(int t, FluidStack stack) {
            return t == 0 && tank.isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return tank.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return spentTank == null ? FluidStack.EMPTY : spentTank.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return spentTank == null ? FluidStack.EMPTY
                : spentTank.drain(Mth.clamp(maxDrain, 0, spentTank.getCapacity()), action);
        }
    }
}

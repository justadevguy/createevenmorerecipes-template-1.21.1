package com.more_recipes.even_more_recipes.maintenance.attachment;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.lubrication.LubricationFluids;
import com.more_recipes.even_more_recipes.lubrication.Lubrications;
import com.more_recipes.even_more_recipes.maintenance.BuffChannel;
import com.more_recipes.even_more_recipes.maintenance.BuffGrade;
import com.more_recipes.even_more_recipes.maintenance.BuffGrades;
import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;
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
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * The tanks and brain of a Maintenance attachment: the Coolant Jacket (Cooling) and the Cutting Fluid Nozzle (Cutting
 * Fluid), and their Compressed versions (all six neighbours, {@link #COMPRESSED_FACTOR}x tanks). Every
 * {@link Lubrications#CHECK_INTERVAL} ticks (staggered) each target that needs it gets {@link MachineBuffs#GRANT_TICKS}
 * more for {@link MachineBuffs#topUpCost} mB, as Drip Oilers do. Cutting fluids give back half as Spent Oil (a full
 * Spent Oil tank stops the nozzle); cooling gives nothing back.
 */
public class BuffAttachmentBlockEntity extends BlockEntity implements IHaveGoggleInformation {

    public static final int FLUID_CAPACITY = 1000;
    public static final int SPENT_CAPACITY = 2000;
    public static final int COMPRESSED_FACTOR = 8;
    public static final float SPENT_FRACTION = Lubrications.SPENT_OIL_FRACTION;
    private static final int SEND_INTERVAL = 10;
    private static final String KEY = "createevenmorerecipes.maintenance.attachment.";

    private final BuffChannel channel;
    private final boolean compressed;
    private final FluidTank tank;
    private final @Nullable FluidTank spentTank;
    private final IFluidHandler handler = new Handler();
    private float spentRemainder;
    private boolean dirty;
    private long lastSent;
    private int lastSignal;

    public BuffAttachmentBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, BuffChannel channel,
                                     boolean compressed) {
        super(type, pos, state);
        this.channel = channel;
        this.compressed = compressed;
        int factor = compressed ? COMPRESSED_FACTOR : 1;
        tank = new FluidTank(FLUID_CAPACITY * factor, this::accepts) {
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
        spentTank = channel == BuffChannel.CUTTING ? new FluidTank(SPENT_CAPACITY * factor,
            stack -> stack.getFluid() == spentFluid()) {
            @Override
            protected void onContentsChanged() {
                dirty = true;
                setChanged();
            }
        } : null;
    }

    private boolean accepts(FluidStack stack) {
        BuffGrade grade = BuffGrades.forFluid(stack.getFluid());
        return grade != null && grade.channel() == channel;
    }

    private static Fluid spentFluid() {
        return LubricationFluids.SPENT_OIL.source().get();
    }

    public BuffChannel channel() {
        return channel;
    }

    public boolean isCompressed() {
        return compressed;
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
        BlockEntity machine = MachineBuffs.targetAt(level, pos, channel);
        if (machine != null && !targets.contains(machine))
            targets.add(machine);
    }

    // ---- Ticking ------------------------------------------------------------------------------------------------

    public void serverTick() {
        long now = level.getGameTime();
        if (Math.floorMod(now + worldPosition.hashCode(), Lubrications.CHECK_INTERVAL) == 0)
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
            float produced = spentRemainder + (spentTank == null ? 0 : cost * SPENT_FRACTION);
            int whole = (int) produced;
            if (spentTank != null && whole > spentTank.getSpace())
                continue;
            if (!MachineBuffs.apply(target, grade, MachineBuffs.GRANT_TICKS))
                continue;
            tank.drain(cost, IFluidHandler.FluidAction.EXECUTE);
            if (spentTank != null && whole > 0)
                spentTank.fill(new FluidStack(spentFluid(), whole), IFluidHandler.FluidAction.EXECUTE);
            spentRemainder = produced - whole;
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
        FluidStack fluid = tank.getFluid();
        tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "fluid", tank.getFluidAmount(),
            tank.getCapacity(), fluid.isEmpty() ? Component.translatable(KEY + "empty") : fluid.getHoverName()))
            .withStyle(channel.color()));
        if (spentTank != null)
            tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "spent", spentTank.getFluidAmount(),
                spentTank.getCapacity())).withStyle(spentTank.getSpace() == 0 ? ChatFormatting.RED : ChatFormatting.GRAY));
        List<BlockEntity> targets = targets();
        if (targets.isEmpty())
            tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "no_machine"))
                .withStyle(ChatFormatting.DARK_GRAY));
        for (BlockEntity target : targets) {
            BuffGrade active = MachineBuffs.active(target, channel);
            Component name = target.getBlockState().getBlock().getName();
            tooltip.add(Component.literal("    ").append(active == null
                ? Component.translatable(KEY + "target_off", name).withStyle(ChatFormatting.DARK_GRAY)
                : Component.translatable(KEY + "target_on", name, MachineBuffs.effect(target, active))
                    .withStyle(channel.color())));
        }
        return true;
    }

    // ---- Capability ---------------------------------------------------------------------------------------------

    /** Tank 0 takes the channel's fluids and gives none; tank 1 (cutting only) gives Spent Oil and takes none. */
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

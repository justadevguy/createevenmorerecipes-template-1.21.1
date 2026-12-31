package com.more_recipes.even_more_recipes.lubrication.oiler;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.lubrication.Lubricant;
import com.more_recipes.even_more_recipes.lubrication.LubricationFluids;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.lubrication.Lubrications;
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
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * The tanks and brain of the Drip Oiler (one target: the machine it is stuck on) and the Compressed Drip Oiler (all six
 * neighbours). Every {@link Lubrications#CHECK_INTERVAL} ticks (staggered by position) each target that needs oil gets
 * {@link Lubrications#GRANT_TICKS} more, costing {@link Lubrications#topUpCost} mB, and the oiler adds
 * {@link Lubrications#SPENT_OIL_FRACTION} of that as Spent Oil. A full Spent Oil tank stops it. The Supercompressed one has
 * 4x the Compressed tanks and checks every {@value #SUPER_CHECK_INTERVAL} ticks (1.5x as often).
 */
public class DripOilerBlockEntity extends BlockEntity implements IHaveGoggleInformation {

    public static final int OIL_CAPACITY = 1000;
    public static final int SPENT_CAPACITY = 2000;
    public static final int COMPRESSED_FACTOR = 8;
    /** Ticks between checks of a Supercompressed oiler ({@link Lubrications#CHECK_INTERVAL} / 1.5, rounded). */
    public static final int SUPER_CHECK_INTERVAL = 13;
    /** Fewest ticks between two client updates. */
    private static final int SEND_INTERVAL = 10;

    private static final String KEY = "createevenmorerecipes.drip_oiler.goggles.";

    private final boolean compressed;
    private final CompressionTier tier;
    private final FluidTank lubricantTank;
    private final FluidTank spentTank;
    private final IFluidHandler handler = new Handler();
    private float spentRemainder;
    private boolean dirty;
    private long lastSent;
    private int lastSignal;

    public DripOilerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state);
        this.compressed = compressed;
        this.tier = WorkshopMachines.tierOf(compressed, state);
        int factor = compressed ? tier.tanks(COMPRESSED_FACTOR) : 1;
        lubricantTank = new FluidTank(OIL_CAPACITY * factor, Lubricant::isLubricant) {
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
        spentTank = new FluidTank(SPENT_CAPACITY * factor, stack -> stack.getFluid() == spentFluid()) {
            @Override
            protected void onContentsChanged() {
                dirty = true;
                setChanged();
            }
        };
    }

    private static net.minecraft.world.level.material.Fluid spentFluid() {
        return LubricationFluids.SPENT_OIL.source().get();
    }

    public boolean isCompressed() {
        return compressed;
    }

    public CompressionTier tier() {
        return tier;
    }

    public FluidTank lubricantTank() {
        return lubricantTank;
    }

    public FluidTank spentTank() {
        return spentTank;
    }

    /** The fluid capability for {@code side}: null for the machine side of a Drip Oiler. */
    public @Nullable IFluidHandler fluidHandler(@Nullable Direction side) {
        if (!compressed && side != null && getBlockState().hasProperty(DripOilerBlock.FACING)
            && side == getBlockState().getValue(DripOilerBlock.FACING).getOpposite())
            return null;
        return handler;
    }

    /** 0 when empty, else 1 to 15 with the oil level. */
    public int comparatorSignal() {
        int amount = lubricantTank.getFluidAmount();
        return amount <= 0 ? 0 : Math.min(15, 1 + amount * 14 / lubricantTank.getCapacity());
    }

    /** The machines this oiler feeds, without duplicates (a multi-block machine touching two faces counts once). */
    public List<BlockEntity> targets() {
        List<BlockEntity> targets = new ArrayList<>(compressed ? 6 : 1);
        if (level == null)
            return targets;
        if (compressed) {
            for (Direction direction : Direction.values())
                addTarget(targets, worldPosition.relative(direction));
        } else if (getBlockState().hasProperty(DripOilerBlock.FACING)) {
            addTarget(targets, worldPosition.relative(getBlockState().getValue(DripOilerBlock.FACING).getOpposite()));
        }
        return targets;
    }

    private void addTarget(List<BlockEntity> targets, BlockPos pos) {
        BlockEntity machine = Lubrications.machineAt(level, pos);
        if (machine != null && !targets.contains(machine))
            targets.add(machine);
    }

    // ---- Ticking ------------------------------------------------------------------------------------------------

    public void serverTick() {
        long now = level.getGameTime();
        if (Math.floorMod(now + worldPosition.hashCode(),
            tier == CompressionTier.SUPER ? SUPER_CHECK_INTERVAL : Lubrications.CHECK_INTERVAL) == 0)
            oil();
        if (dirty && now - lastSent >= SEND_INTERVAL) {
            dirty = false;
            lastSent = now;
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    private void oil() {
        if (lubricantTank.isEmpty())
            return;
        Lubricant lubricant = Lubricant.forFluid(lubricantTank.getFluid());
        if (lubricant == null)
            return;
        for (BlockEntity target : targets()) {
            int cost = Lubrications.topUpCost(target, lubricant);
            if (cost <= 0 || lubricantTank.getFluidAmount() < cost)
                continue;
            float produced = spentRemainder + cost * Lubrications.SPENT_OIL_FRACTION;
            int whole = (int) produced;
            if (whole > spentTank.getSpace())
                continue;
            if (!Lubrications.apply(target, lubricant, Lubrications.GRANT_TICKS))
                continue;
            lubricantTank.drain(cost, IFluidHandler.FluidAction.EXECUTE);
            if (whole > 0)
                spentTank.fill(new FluidStack(spentFluid(), whole), IFluidHandler.FluidAction.EXECUTE);
            spentRemainder = produced - whole;
            setChanged();
        }
    }

    // ---- Saving and syncing ---------------------------------------------------------------------------------------

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Oil", lubricantTank.writeToNBT(registries, new CompoundTag()));
        tag.put("Spent", spentTank.writeToNBT(registries, new CompoundTag()));
        tag.putFloat("SpentRemainder", spentRemainder);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        lubricantTank.readFromNBT(registries, tag.getCompound("Oil"));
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
        tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "header")));
        tier.addGoggleLine(tooltip);
        FluidStack oil = lubricantTank.getFluid();
        tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "oil", lubricantTank.getFluidAmount(),
            lubricantTank.getCapacity(), oil.isEmpty() ? Component.translatable(KEY + "empty") : oil.getHoverName()))
            .withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "spent", spentTank.getFluidAmount(),
            spentTank.getCapacity())).withStyle(spentTank.getSpace() == 0 ? ChatFormatting.RED : ChatFormatting.GRAY));
        List<BlockEntity> targets = targets();
        if (targets.isEmpty()) {
            tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "no_machine"))
                .withStyle(ChatFormatting.DARK_GRAY));
        }
        for (BlockEntity target : targets) {
            Lubricant active = Lubrications.active(target);
            Component name = target.getBlockState().getBlock().getName();
            tooltip.add(Component.literal("    ").append(active == null
                ? Component.translatable(KEY + "target_dry", name).withStyle(ChatFormatting.DARK_GRAY)
                : Component.translatable(KEY + "target_oiled", name, Lubrications.formatFactor(active.speed()))
                    .withStyle(ChatFormatting.AQUA)));
        }
        return true;
    }

    // ---- Capability ---------------------------------------------------------------------------------------------

    /** Tank 0 takes lubricant and gives none; tank 1 gives Spent Oil and takes none. */
    private class Handler implements IFluidHandler {
        @Override
        public int getTanks() {
            return 2;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tank == 0 ? lubricantTank.getFluid() : spentTank.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return tank == 0 ? lubricantTank.getCapacity() : spentTank.getCapacity();
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank == 0 && lubricantTank.isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return lubricantTank.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return spentTank.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return spentTank.drain(Mth.clamp(maxDrain, 0, spentTank.getCapacity()), action);
        }
    }
}

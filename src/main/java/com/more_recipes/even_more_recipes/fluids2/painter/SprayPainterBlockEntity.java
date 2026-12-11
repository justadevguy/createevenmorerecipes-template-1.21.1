package com.more_recipes.even_more_recipes.fluids2.painter;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * The Spray Painter's tank (4000 mB of one of the 16 paints or Clear Lacquer, fill-only from every side but the front)
 * and its paint loop: every {@link #INTERVAL} ticks (not while powered) it recolours the blocks of the square in front of
 * it ({@link #AREAS}: 1x1, 3x3 or 5x5, set with an empty hand), {@link #COST} mB per block that changes.
 * {@link #paintArea} is shared with {@link SprayPainterMovementBehaviour}.
 */
public class SprayPainterBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int CAPACITY = 4000;
    public static final int INTERVAL = 20;
    public static final int COST = 50;
    /** The square radius of each area setting: 1x1, 3x3, 5x5. */
    public static final int[] AREAS = {0, 1, 2};

    private final FluidTank tank;
    private final IFluidHandler fillOnly;
    private int cooldown;
    private int area;
    private boolean dirty;

    public SprayPainterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        tank = new FluidTank(CAPACITY, SprayPainterBlockEntity::isPaint) {
            @Override
            protected void onContentsChanged() {
                dirty = true;
                setChanged();
            }
        };
        fillOnly = new FillOnlyTank();
    }

    public static boolean isPaint(FluidStack stack) {
        return !stack.isEmpty() && PaintTargets.kindOf(stack.getFluid()) != null;
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public @Nullable IFluidHandler fluidHandler(@Nullable Direction side) {
        return side == getBlockState().getValue(SprayPainterBlock.FACING) ? null : fillOnly;
    }

    public int area() {
        return area;
    }

    /** Cycles 1x1 -> 3x3 -> 5x5 and returns the new setting's side length. */
    public int cycleArea() {
        area = (area + 1) % AREAS.length;
        dirty = true;
        setChanged();
        return side(area);
    }

    public static int side(int area) {
        return AREAS[Math.floorMod(area, AREAS.length)] * 2 + 1;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (dirty && level.getGameTime() % 5 == 0) {
            dirty = false;
            sendData();
        }
        if (level.hasNeighborSignal(worldPosition) || ++cooldown < INTERVAL)
            return;
        cooldown = 0;
        Direction facing = getBlockState().getValue(SprayPainterBlock.FACING);
        paintArea(level, worldPosition.relative(facing), facing, AREAS[area], tank);
    }

    /**
     * Paints every block of the square of radius {@code radius} (perpendicular to {@code facing}) around {@code centre}
     * with the paint in {@code handler}; each block that changes drains {@link #COST} mB. Returns how many changed.
     */
    public static int paintArea(Level level, BlockPos centre, Direction facing, int radius, IFluidHandler handler) {
        Direction.Axis axis = facing.getAxis();
        Direction u = axis == Direction.Axis.Y ? Direction.EAST : axis == Direction.Axis.X ? Direction.UP : Direction.EAST;
        Direction v = axis == Direction.Axis.Y ? Direction.SOUTH : axis == Direction.Axis.X ? Direction.SOUTH : Direction.UP;
        int changed = 0;
        for (int a = -radius; a <= radius; a++)
            for (int b = -radius; b <= radius; b++) {
                BlockPos pos = centre.relative(u, a).relative(v, b);
                if (!level.isLoaded(pos))
                    continue;
                BlockState state = level.getBlockState(pos);
                FluidStack paint = paintIn(handler);
                if (paint.isEmpty())
                    return changed;
                String kind = PaintTargets.kindOf(paint.getFluid());
                var target = kind == null ? null : PaintTargets.resultFor(state.getBlock(), kind);
                if (target == null)
                    continue;
                FluidStack want = new FluidStack(paint.getFluid(), COST);
                if (handler.drain(want, IFluidHandler.FluidAction.SIMULATE).getAmount() < COST)
                    return changed;
                handler.drain(want, IFluidHandler.FluidAction.EXECUTE);
                PaintTargets.replace(level, pos, state, target);
                changed++;
            }
        return changed;
    }

    /** The first paint in {@code handler} with at least {@link #COST} mB, or empty. */
    private static FluidStack paintIn(IFluidHandler handler) {
        for (int t = 0; t < handler.getTanks(); t++) {
            FluidStack fs = handler.getFluidInTank(t);
            if (isPaint(fs) && fs.getAmount() >= COST)
                return fs;
        }
        return FluidStack.EMPTY;
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        tag.putInt("Area", area);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        tank.readFromNBT(registries, tag.getCompound("Tank"));
        area = Math.floorMod(tag.getInt("Area"), AREAS.length);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        int side = side(area);
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.painter.area", side, side)
            .withStyle(ChatFormatting.GRAY)));
        containedFluidTooltip(tooltip, isPlayerSneaking, fillOnly);
        return true;
    }

    private final class FillOnlyTank implements IFluidHandler {
        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int t) {
            return tank.getFluid();
        }

        @Override
        public int getTankCapacity(int t) {
            return tank.getCapacity();
        }

        @Override
        public boolean isFluidValid(int t, FluidStack stack) {
            return isPaint(stack);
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

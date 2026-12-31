package com.more_recipes.even_more_recipes.steelvariants;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * Every {@code 1280 / RPM} ticks (never under 10) moves up to one stack of magnetic items from the first inventory
 * within {@value #REACH} blocks below (a solid block in between stops the magnet) into the inventory on its facing side.
 */
public class ElectromagnetCraneBlockEntity extends KineticBlockEntity {

    public static final double STRESS = 8;
    public static final int REACH = 8;

    private int cooldown;

    public ElectromagnetCraneBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || --cooldown > 0)
            return;
        float speed = Math.abs(getSpeed());
        cooldown = speed == 0 ? 20 : Math.max(10, (int) (1280 / speed));
        if (speed == 0 || isOverStressed() || level.hasNeighborSignal(worldPosition))
            return;
        Direction facing = getBlockState().getValue(ElectromagnetCraneBlock.HORIZONTAL_FACING);
        IItemHandler target = level.getCapability(Capabilities.ItemHandler.BLOCK, worldPosition.relative(facing), facing.getOpposite());
        IItemHandler source = target == null ? null : findSource();
        if (source != null)
            lift(source, target);
    }

    private IItemHandler findSource() {
        BlockPos.MutableBlockPos below = worldPosition.mutable();
        for (int i = 0; i < REACH; i++) {
            below.move(Direction.DOWN);
            IItemHandler handler = level.getCapability(Capabilities.ItemHandler.BLOCK, below, Direction.UP);
            if (handler != null)
                return handler;
            if (!level.getBlockState(below).getCollisionShape(level, below).isEmpty())
                return null;
        }
        return null;
    }

    private static void lift(IItemHandler source, IItemHandler target) {
        for (int slot = 0; slot < source.getSlots(); slot++) {
            ItemStack peek = source.extractItem(slot, 64, true);
            if (!MagneticItems.is(peek))
                continue;
            int fits = peek.getCount() - ItemHandlerHelper.insertItemStacked(target, peek.copy(), true).getCount();
            if (fits <= 0)
                continue;
            ItemStack left = ItemHandlerHelper.insertItemStacked(target, source.extractItem(slot, fits, false), false);
            if (!left.isEmpty())
                ItemHandlerHelper.insertItemStacked(source, left, false);
            return;
        }
    }
}

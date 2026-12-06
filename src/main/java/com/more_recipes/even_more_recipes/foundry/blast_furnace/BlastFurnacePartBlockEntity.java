package com.more_recipes.even_more_recipes.foundry.blast_furnace;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.foundry.heat.Temperature;
import com.more_recipes.even_more_recipes.foundry.heat.TemperatureSource;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Base of the Tuyere and Tap block entities: they hold no furnace state of their own. They find the formed controller
 * whose box contains them (a cached position, validated on every use, searched again at most once a second) and
 * forward to it. A part outside a formed furnace does nothing.
 */
public abstract class BlastFurnacePartBlockEntity extends BlockEntity implements TemperatureSource {

    private static final int SEARCH_INTERVAL = 20;

    private @Nullable BlockPos controllerPos;
    private long lastSearch = Long.MIN_VALUE / 2;

    protected BlastFurnacePartBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** The formed controller this part belongs to, or null. */
    public @Nullable BlastFurnaceBlockEntity controller() {
        if (level == null)
            return null;
        if (controllerPos != null) {
            BlastFurnaceBlockEntity cached = controllerAt(controllerPos);
            if (cached != null)
                return cached;
            controllerPos = null;
        }
        long time = level.getGameTime();
        if (time - lastSearch < SEARCH_INTERVAL)
            return null;
        lastSearch = time;
        // The controller is in layer 1 of a box at most 5 layers tall (4 above it, 1 below it is the base).
        int reach = BlastFurnaceStructure.size(true) - 1;
        for (BlockPos p : BlockPos.betweenClosed(worldPosition.offset(-reach, -BlastFurnaceStructure.topOffset(true), -reach),
                worldPosition.offset(reach, 1, reach))) {
            if (!level.isLoaded(p) || !(level.getBlockState(p).getBlock() instanceof BlastFurnaceControllerBlock))
                continue;
            BlastFurnaceBlockEntity found = controllerAt(p);
            if (found != null) {
                controllerPos = p.immutable();
                return found;
            }
        }
        return null;
    }

    private @Nullable BlastFurnaceBlockEntity controllerAt(BlockPos pos) {
        if (!level.isLoaded(pos) || !(level.getBlockEntity(pos) instanceof BlastFurnaceBlockEntity furnace))
            return null;
        if (!furnace.isFormed())
            return null;
        return BlastFurnaceStructure.roleOf(pos, furnace.front(), furnace.compressed, worldPosition) == BlastFurnaceStructure.Role.FACE
            ? furnace : null;
    }

    @Override
    public int temperature() {
        BlastFurnaceBlockEntity furnace = controller();
        return furnace == null ? Temperature.AMBIENT : furnace.temperature();
    }

    @Override
    public int targetTemperature() {
        BlastFurnaceBlockEntity furnace = controller();
        return furnace == null ? Temperature.AMBIENT : furnace.targetTemperature();
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        invalidateCapabilities();
    }
}

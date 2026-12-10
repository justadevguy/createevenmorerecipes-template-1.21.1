package com.more_recipes.even_more_recipes.nature.farm;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

import java.util.List;

/**
 * The Irrigation Pump: a shaft-driven pump that, while water touches it (a water block on any side but the bottom, source
 * or flowing, or waterlogging), keeps every farmland in a large area fully moist for free. Radius {@code clamp(2 + |rpm| / 32,
 * 2, cap)} with cap 9 (19 x 19) base and 13 (27 x 27) Compressed; its own layer and the two below. It only hydrates:
 * the Irrigation Sprinkler is still what speeds crops up. Every pass the Compressed pump hydrates twice as often.
 */
public class IrrigationPumpBlockEntity extends CropAreaBlockEntity {

    public static final int PUMP_BASE_CAP = 9, PUMP_COMPRESSED_CAP = 13;

    public IrrigationPumpBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, compressed);
    }

    @Override
    protected int baseCap() {
        return PUMP_BASE_CAP;
    }

    @Override
    protected int compressedCap() {
        return PUMP_COMPRESSED_CAP;
    }

    @Override
    protected boolean acceptsItem(ItemStack stack) {
        return false;
    }

    @Override
    public IItemHandler handler() {
        return null;
    }

    /** Whether water touches the pump on a side other than the bottom. */
    public boolean wet() {
        if (level == null)
            return false;
        for (Direction side : Direction.values())
            if (side != Direction.DOWN && level.getFluidState(worldPosition.relative(side)).is(FluidTags.WATER))
                return true;
        return level.getFluidState(worldPosition).is(FluidTags.WATER);
    }

    @Override
    protected void pass(ServerLevel server, int radius, int actions) {
        if (!wet())
            return;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dy = 0; dy >= -DEPTH; dy--)
            for (int dx = -radius; dx <= radius; dx++)
                for (int dz = -radius; dz <= radius; dz++) {
                    pos.set(worldPosition.getX() + dx, worldPosition.getY() + dy, worldPosition.getZ() + dz);
                    if (!server.isLoaded(pos))
                        continue;
                    BlockState state = server.getBlockState(pos);
                    if (state.getBlock() instanceof FarmBlock && state.getValue(FarmBlock.MOISTURE) < FarmBlock.MAX_MOISTURE)
                        server.setBlock(pos, state.setValue(FarmBlock.MOISTURE, FarmBlock.MAX_MOISTURE), 2);
                }
    }

    @Override
    protected void extraGoggleLines(List<Component> tooltip) {
        tooltip.add(line(Component.translatable(wet() ? "createevenmorerecipes.nature.farm.pump_wet"
            : "createevenmorerecipes.nature.farm.pump_dry"), wet() ? ChatFormatting.AQUA : ChatFormatting.RED));
    }
}

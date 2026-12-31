package com.more_recipes.even_more_recipes.steelvariants;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Cools a hot brick and puts its heat into a Forge Hearth on any side; with no room there the brick waits. */
public class HeatGrateBlockEntity extends HeatBrickBlockEntity {

    public static final int DURATION = 100;
    /** Ticks of heat (or superheat) one brick gives the Hearth. */
    public static final int BRICK_HEAT = 400;

    public HeatGrateBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public boolean accepts(ItemStack stack) {
        return stack.is(Silal.GLOWING_BRICK.get()) || stack.is(Silal.WHITE_HOT_BRICK.get());
    }

    @Override
    protected int duration() {
        return DURATION;
    }

    @Override
    protected boolean working(ItemStack input) {
        for (Direction side : Direction.values())
            if (level.getBlockEntity(worldPosition.relative(side)) instanceof ForgeHearthBlockEntity)
                return true;
        return false;
    }

    @Override
    protected ItemStack result(ItemStack input) {
        return new ItemStack(Silal.HEAT_BRICK.get());
    }

    @Override
    protected boolean finish(ItemStack input) {
        boolean superheated = input.is(Silal.WHITE_HOT_BRICK.get());
        for (Direction side : Direction.values())
            if (level.getBlockEntity(worldPosition.relative(side)) instanceof ForgeHearthBlockEntity hearth
                && hearth.addHeat(superheated, BRICK_HEAT))
                return true;
        return false;
    }
}

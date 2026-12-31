package com.more_recipes.even_more_recipes.steelvariants;

import com.more_recipes.even_more_recipes.industry.exchanger.HeatDemander;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Soaks a Silal Heat Brick over the heat below. Superheated for the whole cycle gives a White-Hot brick, anything less
 * a Glowing one. A brick costs more ticks of heat ({@link #DURATION}) than it gives back in the Grate.
 */
public class EmberOvenBlockEntity extends HeatBrickBlockEntity implements HeatDemander {

    public static final int DURATION = 600;

    private boolean cooled;

    public EmberOvenBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public boolean accepts(ItemStack stack) {
        return stack.is(Silal.HEAT_BRICK.get());
    }

    @Override
    protected int duration() {
        return DURATION;
    }

    @Override
    protected boolean working(ItemStack input) {
        HeatLevel heat = BasinBlockEntity.getHeatLevelOf(level.getBlockState(worldPosition.below()));
        if (!HeatCondition.HEATED.testBlazeBurner(heat))
            return false;
        if (progress == 0)
            cooled = false;
        cooled |= heat != HeatLevel.SEETHING;
        return true;
    }

    @Override
    protected ItemStack result(ItemStack input) {
        return new ItemStack(cooled ? Silal.GLOWING_BRICK.get() : Silal.WHITE_HOT_BRICK.get());
    }

    @Override
    public HeatCondition heatDemand() {
        return input().isEmpty() ? HeatCondition.NONE : HeatCondition.HEATED;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putBoolean("Cooled", cooled);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        cooled = tag.getBoolean("Cooled");
    }
}

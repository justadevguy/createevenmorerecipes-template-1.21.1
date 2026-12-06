package com.more_recipes.even_more_recipes.infrastructure.utility;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * The Floor Drain: a cast iron block with a grate top. It is solid for everything except item entities, which fall in
 * and are put into the item handler directly below. In the rain it fills the fluid handler below with water.
 */
public class FloorDrainBlock extends Block {

    public static final MapCodec<FloorDrainBlock> CODEC = simpleCodec(FloorDrainBlock::new);
    /** Ticks between two rain checks. */
    public static final int RAIN_INTERVAL = 20;
    /** mB of water per rain check (25 mB per second). */
    public static final int RAIN_AMOUNT = 25;

    public FloorDrainBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (context instanceof EntityCollisionContext entityContext && entityContext.getEntity() instanceof ItemEntity)
            return Shapes.empty();
        return Shapes.block();
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (!level.isClientSide && !oldState.is(this))
            level.scheduleTick(pos, this, RAIN_INTERVAL);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.scheduleTick(pos, this, RAIN_INTERVAL);
        if (!level.isRainingAt(pos.above()))
            return;
        IFluidHandler below = level.getCapability(Capabilities.FluidHandler.BLOCK, pos.below(), Direction.UP);
        if (below != null)
            below.fill(new FluidStack(Fluids.WATER, RAIN_AMOUNT), IFluidHandler.FluidAction.EXECUTE);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level.isClientSide || !(entity instanceof ItemEntity item) || !item.isAlive() || item.tickCount % 2 != 0)
            return;
        IItemHandler below = level.getCapability(Capabilities.ItemHandler.BLOCK, pos.below(), Direction.UP);
        if (below == null)
            return;
        ItemStack left = ItemHandlerHelper.insertItem(below, item.getItem().copy(), false);
        if (left.isEmpty())
            item.discard();
        else
            item.setItem(left);
    }
}

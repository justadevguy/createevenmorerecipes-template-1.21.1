package com.more_recipes.even_more_recipes.fluids.tar;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.traps.TrapBlockHelper;
import com.more_recipes.even_more_recipes.traps.TrapTier;
import com.simibubi.create.content.equipment.wrench.IWrenchable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** A shallow pit of Tar: a target the filter accepts is held almost fast. Each second of holding costs {@link #COST} mB. */
public class TarPitBlock extends Block implements EntityBlock, IWrenchable {

    public static final int COST = 20;
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 2, 16);
    private static final Vec3 STUCK = new Vec3(0.15, 0.05, 0.15);

    public TarPitBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return net.minecraft.world.phys.shapes.Shapes.empty();
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TarPitBlockEntity(TarWorks.TAR_PIT_BE.get(), pos, state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        TrapBlockHelper.onTrapPlaced(level, pos, placer);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!(entity instanceof LivingEntity) || !(level.getBlockEntity(pos) instanceof TarPitBlockEntity be)
            || be.tank.getFluidAmount() < COST)
            return;
        // the client only slows a player, who is the one moving themself
        if (level.isClientSide ? !(entity instanceof Player p) || p.isCreative() || p.isSpectator()
            : !TrapBlockHelper.shouldTrigger(level, pos, entity) && !(entity instanceof Player))
            return;
        entity.makeStuckInBlock(state, STUCK);
        if (!level.isClientSide && level.getGameTime() % 20 == 0)
            be.tank.drain(COST, IFluidHandler.FluidAction.EXECUTE);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (FluidUtil.interactWithFluidHandler(player, hand, level, pos, hit.getDirection()))
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        return TrapBlockHelper.handleCommonUse(level, pos, player, stack, TrapTier.STEEL);
    }
}

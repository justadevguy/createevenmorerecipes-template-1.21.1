package com.more_recipes.even_more_recipes.millworks.steam;

import java.util.Map;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.Level;

/**
 * The Steam Turbine and the Compressed Steam Turbine: a steam consumer whose shaft comes out of the face away from the
 * tank (axis = the outward direction). A wrench click on the casing reverses the direction.
 */
public class SteamTurbineBlock extends SteamConsumerBlock implements IRotate, IBE<SteamTurbineBlockEntity> {

    public static final MapCodec<SteamTurbineBlock> CODEC = simpleCodec(p -> new SteamTurbineBlock(p, false));

    /** Casing, rotor housing and the shaft stub, written for the shaft pointing up. */
    private static final Map<Direction, VoxelShape> SHAPES = shapesFacingUp(
        new double[] {1, 0, 1, 15, 8, 15}, new double[] {3, 8, 3, 13, 12, 13}, new double[] {6, 12, 6, 10, 16, 10});

    private final boolean compressed;

    public SteamTurbineBlock(Properties properties, boolean compressed) {
        super(properties);
        this.compressed = compressed;
    }

    public boolean isCompressed() {
        return compressed;
    }

    @Override
    protected MapCodec<? extends FaceAttachedHorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(outward(state));
    }

    // ---- Kinetic ---------------------------------------------------------------------------------------------

    @Override
    public boolean hasShaftTowards(LevelReader level, BlockPos pos, BlockState state, Direction face) {
        return face == outward(state);
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return outward(state).getAxis();
    }

    @Override
    public boolean hideStressImpact() {
        return true;
    }

    /** A wrench click on the casing reverses the turbine; the rest of Create's wrench rotation does not apply. */
    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        // not a KineticBlock: without this the block entity is never told it was broken, and the rotor is lost
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        var level = context.getLevel();
        if (!level.isClientSide)
            withBlockEntityDo(level, context.getClickedPos(), SteamTurbineBlockEntity::reverse);
        IWrenchable.playRotateSound(level, context.getClickedPos());
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public Class<SteamTurbineBlockEntity> getBlockEntityClass() {
        return SteamTurbineBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends SteamTurbineBlockEntity> getBlockEntityType() {
        return compressed ? SteamWorks.COMPRESSED_STEAM_TURBINE_BE.get() : SteamWorks.STEAM_TURBINE_BE.get();
    }
}

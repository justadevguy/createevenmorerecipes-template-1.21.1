package com.more_recipes.even_more_recipes.fluids.horton;

import com.more_recipes.even_more_recipes.util.Rotations;
import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * One block of a Horton Sphere. Three properties pick the part model once the sphere forms: {@code part} (the vertical slice:
 * single, bottom with legs, mid or top), {@code column} (where the block sits in the width: single, corner, edge or centre) and
 * {@code facing} (turns the corner and edge models; for an edge the exposed side, for a corner the exposed side whose clockwise
 * neighbour is also exposed).
 */
public class HortonSphereBlock extends Block implements IWrenchable, IBE<HortonSphereBlockEntity> {

    public enum Part implements StringRepresentable {
        SINGLE("single"), BOTTOM("bottom"), MIDDLE("middle"), TOP("top");

        private final String name;

        Part(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    public enum Column implements StringRepresentable {
        SINGLE("single"), CORNER("corner"), EDGE("edge"), CENTER("center");

        private final String name;

        Column(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    public static final EnumProperty<Part> PART = EnumProperty.create("part", Part.class);
    public static final EnumProperty<Column> COLUMN = EnumProperty.create("column", Column.class);
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    public HortonSphereBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(PART, Part.SINGLE).setValue(COLUMN, Column.SINGLE)
            .setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(PART, COLUMN, FACING));
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return Rotations.facing(state, FACING, rotation);
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return Rotations.facing(state, FACING, mirror);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        if (oldState.getBlock() == state.getBlock() || isMoving)
            return;
        withBlockEntityDo(level, pos, HortonSphereBlockEntity::updateConnectivity);
    }

    /** Wrenching the top or bottom face splits the sphere up again. */
    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        if (context.getClickedFace().getAxis().isVertical()) {
            BlockEntity be = context.getLevel().getBlockEntity(context.getClickedPos());
            if (be instanceof HortonSphereBlockEntity sphere) {
                ConnectivityHandler.splitMulti(sphere);
                sphere.removeController(true);
            }
            state = state.setValue(PART, Part.SINGLE).setValue(COLUMN, Column.SINGLE).setValue(FACING, Direction.NORTH);
        }
        return IWrenchable.super.onWrenched(state, context);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (state.hasBlockEntity() && (state.getBlock() != newState.getBlock() || !newState.hasBlockEntity())) {
            BlockEntity be = level.getBlockEntity(pos);
            if (!(be instanceof HortonSphereBlockEntity sphere))
                return;
            level.removeBlockEntity(pos);
            ConnectivityHandler.splitMulti(sphere);
        }
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(be -> {
            HortonSphereBlockEntity ctrl = be.getControllerBE();
            return ctrl == null ? 0 : Mth.lerpDiscrete(ctrl.fillRatio(), 0, 15);
        }).orElse(0);
    }

    @Override
    public Class<HortonSphereBlockEntity> getBlockEntityClass() {
        return HortonSphereBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends HortonSphereBlockEntity> getBlockEntityType() {
        return HortonSpheres.HORTON_SPHERE_BE.get();
    }
}

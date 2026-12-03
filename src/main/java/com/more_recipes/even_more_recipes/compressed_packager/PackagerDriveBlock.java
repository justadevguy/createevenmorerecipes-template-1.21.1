package com.more_recipes.even_more_recipes.compressed_packager;

import java.util.Locale;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * Packager Drive. FACING points at the Compressed Packager it drives; the shaft input is on the opposite face.
 * Its {@link #STATUS} lamp uses the Compressed Packager's lamp colours: dark when not turning, red when turning
 * with no Compressed Packager in front, green while driving one.
 */
public class PackagerDriveBlock extends DirectionalKineticBlock implements IBE<PackagerDriveBlockEntity> {

    /** Stress impact in SU per RPM. */
    public static final double STRESS_IMPACT = 8;

    public static final EnumProperty<Status> STATUS = EnumProperty.create("status", Status.class);

    public PackagerDriveBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(STATUS, Status.IDLE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(STATUS));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        boolean sneaking = context.getPlayer() != null && context.getPlayer().isShiftKeyDown();
        if (!sneaking) {
            LevelReader level = context.getLevel();
            BlockPos pos = context.getClickedPos();
            // Prefer the packager that was clicked on, then any other one touching this spot.
            Direction towardsClicked = context.getClickedFace().getOpposite();
            if (isPackagerTowards(level, pos, towardsClicked))
                return defaultBlockState().setValue(FACING, towardsClicked);
            for (Direction direction : Direction.values())
                if (isPackagerTowards(level, pos, direction))
                    return defaultBlockState().setValue(FACING, direction);
        }
        // No packager nearby (or sneaking): Create's directional placement, which lines up with neighbouring shafts.
        return super.getStateForPlacement(context);
    }

    static boolean isPackagerTowards(LevelReader level, BlockPos pos, Direction towards) {
        return level.getBlockState(pos.relative(towards)).getBlock() instanceof CompressedPackagerBlock;
    }

    /** A packager placed or broken in front changes the lamp. */
    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos,
                                   boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, PackagerDriveBlockEntity::queueStatusUpdate);
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == state.getValue(FACING).getOpposite();
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return state.getValue(FACING).getAxis();
    }

    @Override
    public Class<PackagerDriveBlockEntity> getBlockEntityClass() {
        return PackagerDriveBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PackagerDriveBlockEntity> getBlockEntityType() {
        return CreateEvenMoreRecipes.PACKAGER_DRIVE_BE.get();
    }

    /** The lamp, in the Compressed Packager's colours (unpowered / powered / linked textures). */
    public enum Status implements StringRepresentable {
        /** Not turning (or overstressed): dark red. */
        IDLE,
        /** Turning, but no Compressed Packager in front: bright red. */
        UNLINKED,
        /** Turning and driving a Compressed Packager: green. */
        LINKED;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }
}

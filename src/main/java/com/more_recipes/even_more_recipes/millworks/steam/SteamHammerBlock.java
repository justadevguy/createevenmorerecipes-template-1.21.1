package com.more_recipes.even_more_recipes.millworks.steam;

import java.util.Map;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;

/**
 * The Steam Hammer and the Compressed Steam Hammer: a steam consumer on the side of a boiler tank (walls only). The head
 * hangs in the block in front of it ({@link SteamConsumerBlock#outward}) and strikes what lies two blocks below that
 * block's top, as a Mechanical Press does (see {@link SteamHammerBlockEntity}).
 */
public class SteamHammerBlock extends SteamConsumerBlock implements IBE<SteamHammerBlockEntity> {

    public static final MapCodec<SteamHammerBlock> CODEC = simpleCodec(p -> new SteamHammerBlock(p, false));

    /** Housing and arm base, written for a hammer facing north (support on the south), turned to each direction. */
    private static final Map<Direction, VoxelShape> SHAPES = new EnumMap<>(Direction.class);

    static {
        double[][] boxes = {{2, 1, 8, 14, 15, 16}, {5, 11, 0, 11, 16, 8}};
        for (Direction d : Direction.Plane.HORIZONTAL) {
            VoxelShape shape = Shapes.empty();
            for (double[] b : boxes) {
                double x1 = b[0], y1 = b[1], z1 = b[2], x2 = b[3], y2 = b[4], z2 = b[5];
                shape = Shapes.or(shape, switch (d) {
                    case NORTH -> Block.box(x1, y1, z1, x2, y2, z2);
                    case SOUTH -> Block.box(16 - x2, y1, 16 - z2, 16 - x1, y2, 16 - z1);
                    case EAST -> Block.box(16 - z2, y1, x1, 16 - z1, y2, x2);
                    default -> Block.box(z1, y1, 16 - x2, z2, y2, 16 - x1);
                });
            }
            SHAPES.put(d, shape);
        }
    }

    private final boolean compressed;

    public SteamHammerBlock(Properties properties, boolean compressed) {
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

    /** Hammers only hang on the sides of a tank. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        return state != null && state.getValue(FACE) == AttachFace.WALL ? state : null;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    public Class<SteamHammerBlockEntity> getBlockEntityClass() {
        return SteamHammerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends SteamHammerBlockEntity> getBlockEntityType() {
        return compressed ? SteamWorks.COMPRESSED_STEAM_HAMMER_BE.get() : SteamWorks.STEAM_HAMMER_BE.get();
    }
}

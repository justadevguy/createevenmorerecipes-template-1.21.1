package com.more_recipes.even_more_recipes.parallel.client;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.parallel.ParallelRow;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Moving parts of the parallel machines (red, magenta on the Routed ones, dark crimson on the Compressed Parallel ones),
 * and the lane offsets
 * their renderers draw them at.
 */
public final class ParallelPartials {

    public static final PartialModel PRESS_HEAD = partial("parallel_mechanical_press/head");
    public static final PartialModel MIXER_HEAD = partial("parallel_mechanical_mixer/head");
    public static final PartialModel MIXER_POLE = partial("parallel_mechanical_mixer/pole");
    public static final PartialModel ROUTED_PRESS_HEAD = partial("routed_mechanical_press/head");
    public static final PartialModel ROUTED_MIXER_HEAD = partial("routed_mechanical_mixer/head");
    public static final PartialModel ROUTED_MIXER_POLE = partial("routed_mechanical_mixer/pole");
    public static final PartialModel COMPRESSED_PRESS_HEAD = partial("compressed_parallel_mechanical_press/head");
    public static final PartialModel COMPRESSED_MIXER_HEAD = partial("compressed_parallel_mechanical_mixer/head");
    public static final PartialModel COMPRESSED_MIXER_POLE = partial("compressed_parallel_mechanical_mixer/pole");

    public static PartialModel pressHead(BlockState state) {
        return ParallelRow.tier(state).pick(PRESS_HEAD, ROUTED_PRESS_HEAD, COMPRESSED_PRESS_HEAD);
    }

    public static PartialModel mixerHead(BlockState state) {
        return ParallelRow.tier(state).pick(MIXER_HEAD, ROUTED_MIXER_HEAD, COMPRESSED_MIXER_HEAD);
    }

    public static PartialModel mixerPole(BlockState state) {
        return ParallelRow.tier(state).pick(MIXER_POLE, ROUTED_MIXER_POLE, COMPRESSED_MIXER_POLE);
    }

    /** Must run during client mod construction, before models load. */
    public static void init() {}

    private static PartialModel partial(String path) {
        return PartialModel.of(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/" + path));
    }

    /** Offset of each lane from the master, in lane order (-1, 0, +1 along the row axis). */
    public static Vec3[] laneOffsets(BlockState state) {
        Direction.Axis axis = ParallelRow.axisOf(state);
        Vec3[] offsets = new Vec3[ParallelRow.LANES.length];
        for (int i = 0; i < offsets.length; i++) {
            int lane = ParallelRow.LANES[i];
            offsets[i] = axis == null ? Vec3.ZERO
                : new Vec3(axis == Direction.Axis.X ? lane : 0, axis == Direction.Axis.Y ? lane : 0, axis == Direction.Axis.Z ? lane : 0);
        }
        return offsets;
    }

    private ParallelPartials() {}
}

package com.more_recipes.even_more_recipes.frontier.horse_gin.client;

import org.joml.Matrix4f;

import com.more_recipes.even_more_recipes.frontier.horse_gin.HorseGinBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;

import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.createmod.catnip.levelWrappers.SchematicLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * The Horse Gin's arm (Flywheel off; with Flywheel Create's renderer draws nothing and a visual does it) and, always,
 * a sagging rope from the top of the shaft to the harnessed animal. The vanilla leash is not used: a Lead can't be
 * tied to a non-fence block.
 */
public class HorseGinRenderer extends KineticBlockEntityRenderer<HorseGinBlockEntity> {

    private static final int SEGMENTS = 10;
    /** Drawing a rope to something further away than this is a sign the gin sits on a sub-level plot; skip it. */
    private static final double MAX_ROPE = 12;

    public HorseGinRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected SuperByteBuffer getRotatedModel(HorseGinBlockEntity be, BlockState state) {
        return CachedBuffers.partial(HorseGinClient.ARM, state);
    }

    @Override
    protected void renderSafe(HorseGinBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                              int light, int overlay) {
        super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
        if (!be.hasMob() || be.getLevel() == null)
            return;
        Entity animal = be.getLevel().getEntity(be.mobId());
        if (animal == null && be.getLevel() instanceof SchematicLevel schematic)
            animal = ponderAnimal(schematic, be.mobId()); // Ponder: SchematicLevel.getEntity(int) always returns null
        if (animal == null || !animal.isAlive())
            return;

        Vec3 from = new Vec3(.5, 1.02, .5);
        Vec3 to = animal.getPosition(partialTicks).add(0, animal.getBbHeight() * .6, 0)
            .subtract(be.getBlockPos().getX(), be.getBlockPos().getY(), be.getBlockPos().getZ());
        if (to.subtract(from).length() > MAX_ROPE)
            return;

        VertexConsumer consumer = buffer.getBuffer(RenderType.lines());
        PoseStack.Pose pose = ms.last();
        Matrix4f matrix = pose.pose();
        double sag = Math.min(.6, to.subtract(from).length() * .15);
        Vec3 previous = from;
        for (int i = 1; i <= SEGMENTS; i++) {
            double t = i / (double) SEGMENTS;
            Vec3 next = from.lerp(to, t).add(0, -sag * 4 * t * (1 - t), 0);
            line(consumer, pose, matrix, previous, next, 0, 0);
            line(consumer, pose, matrix, previous, next, .012f, .012f);
            previous = next;
        }
    }

    private static void line(VertexConsumer consumer, PoseStack.Pose pose, Matrix4f matrix, Vec3 a, Vec3 b, float ox, float oy) {
        float nx = (float) (b.x - a.x), ny = (float) (b.y - a.y), nz = (float) (b.z - a.z);
        float length = Math.max(1e-4f, (float) Math.sqrt(nx * nx + ny * ny + nz * nz));
        nx /= length;
        ny /= length;
        nz /= length;
        consumer.addVertex(matrix, (float) a.x + ox, (float) a.y + oy, (float) a.z).setColor(139, 90, 43, 255).setNormal(pose, nx, ny, nz);
        consumer.addVertex(matrix, (float) b.x + ox, (float) b.y + oy, (float) b.z).setColor(139, 90, 43, 255).setNormal(pose, nx, ny, nz);
    }

    private static @org.jetbrains.annotations.Nullable Entity ponderAnimal(SchematicLevel level, int id) {
        for (Entity entity : level.getEntityList())
            if (entity.getId() == id)
                return entity;
        return null;
    }
}

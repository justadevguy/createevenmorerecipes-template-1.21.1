package com.more_recipes.even_more_recipes.millworks.conveyance.client;

import org.joml.Matrix4f;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.millworks.conveyance.BucketElevatorBlock;
import com.more_recipes.even_more_recipes.millworks.conveyance.BucketElevatorBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;

import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Drawn by the controller (the bottom block) for the whole column. Two strands of buckets scroll behind the front window of
 * every block: the front one up, the back one down, at the elevator's speed ({@code |RPM| / 32} blocks per second). Each strand
 * is a scrolling quad of the bucket-chain sprite (the sprite holds two buckets, so a block shows two per strand), split at the
 * wrap point so the pattern repeats seamlessly across blocks. A plain renderer, so it draws with or without Flywheel; the
 * bottom block also gets a rotating shaft.
 */
public class BucketElevatorRenderer extends SafeBlockEntityRenderer<BucketElevatorBlockEntity> {

    private static final ResourceLocation CHAIN = ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID,
        "block/millworks/bucket_chain");
    private static final ResourceLocation COMPRESSED_CHAIN = ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID,
        "block/millworks/compressed_bucket_chain");
    /** Half-width of a strand and its distance from the block's centre plane, in blocks. */
    private static final float HALF_WIDTH = 0.28f, FRONT_DEPTH = 0.2f, BACK_DEPTH = -0.2f;

    public BucketElevatorRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public boolean shouldRenderOffScreen(BucketElevatorBlockEntity be) {
        return be.isController() && be.renderHeight() > 1;
    }

    @Override
    protected void renderSafe(BucketElevatorBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                              int light, int overlay) {
        Level level = be.getLevel();
        BlockState state = be.getBlockState();
        if (level == null || !(state.getBlock() instanceof BucketElevatorBlock) || !state.getValue(BucketElevatorBlock.PART).isBase())
            return;
        // The shaft through the base block.
        KineticBlockEntityRenderer.renderRotatingKineticBlock(be, KineticBlockEntityRenderer.shaft(
            KineticBlockEntityRenderer.getRotationAxisOf(be)), ms, buffer.getBuffer(RenderType.solid()), light);

        int height = be.renderHeight();
        float rpm = Math.abs(be.getSpeed());
        if (height < BucketElevatorBlockEntity.MIN_HEIGHT || rpm == 0)
            return;
        // Phase of the chain in sprite periods (one sprite = one block of chain), growing with the distance travelled.
        float blocksPerTick = rpm * BucketElevatorBlockEntity.BLOCKS_PER_SECOND_PER_RPM / 20f;
        float time = AnimationTickHolder.getRenderTime(level);
        float phase = (time * blocksPerTick) % 1f;

        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(be.isCompressed() ? COMPRESSED_CHAIN : CHAIN);
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(InventoryMenu.BLOCK_ATLAS));
        BlockPos base = be.getBlockPos();
        for (int i = 0; i < height; i++) {
            BlockPos pos = base.above(i);
            BlockState blockState = i == 0 ? state : level.getBlockState(pos);
            if (!(blockState.getBlock() instanceof BucketElevatorBlock))
                continue;
            Direction front = blockState.getValue(BucketElevatorBlock.FACING);
            int blockLight = i == 0 ? light : LevelRenderer.getLightColor(level, pos);
            ms.pushPose();
            ms.translate(0, i, 0);
            strand(consumer, ms.last(), sprite, front, FRONT_DEPTH, phase, 1f, blockLight);
            strand(consumer, ms.last(), sprite, front, BACK_DEPTH, 1f - phase, 0.7f, blockLight);
            ms.popPose();
        }
    }

    /** One scrolling strand across a block: two quads split where the sprite wraps (phase = how far it has scrolled up). */
    private static void strand(VertexConsumer consumer, PoseStack.Pose pose, TextureAtlasSprite sprite, Direction front,
                               float depth, float phase, float shade, int light) {
        // Upper part: y in [phase, 1] shows sprite v from 1 down to phase; lower part: y in [0, phase] shows v from phase to 0.
        quad(consumer, pose, sprite, front, depth, phase, 1f, 1f, phase, shade, light);
        if (phase > 0.001f)
            quad(consumer, pose, sprite, front, depth, 0f, phase, phase, 0f, shade, light);
    }

    /** A quad across the block from height y0 to y1 whose sprite rows run from v at y0 to v at y1 (0 = top row). */
    private static void quad(VertexConsumer consumer, PoseStack.Pose pose, TextureAtlasSprite sprite, Direction front,
                             float depth, float y0, float y1, float vAtY0, float vAtY1, float shade, int light) {
        Matrix4f matrix = pose.pose();
        float lx = front.getClockWise().getStepX(), lz = front.getClockWise().getStepZ();
        float cx = 0.5f + front.getStepX() * depth, cz = 0.5f + front.getStepZ() * depth;
        float u0 = sprite.getU0(), u1 = sprite.getU1();
        float v0 = sprite.getV0(), v1 = sprite.getV1();
        float va = v0 + (v1 - v0) * vAtY0, vb = v0 + (v1 - v0) * vAtY1;
        int c = Math.round(255 * shade);
        float nx = front.getStepX(), nz = front.getStepZ();
        // Seen from the front, the clockwise side of FRONT is on the left... either way the sprite is symmetric.
        vertex(consumer, pose, matrix, cx - lx * HALF_WIDTH, y0, cz - lz * HALF_WIDTH, u0, va, c, light, nx, nz);
        vertex(consumer, pose, matrix, cx + lx * HALF_WIDTH, y0, cz + lz * HALF_WIDTH, u1, va, c, light, nx, nz);
        vertex(consumer, pose, matrix, cx + lx * HALF_WIDTH, y1, cz + lz * HALF_WIDTH, u1, vb, c, light, nx, nz);
        vertex(consumer, pose, matrix, cx - lx * HALF_WIDTH, y1, cz - lz * HALF_WIDTH, u0, vb, c, light, nx, nz);
    }

    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, Matrix4f matrix, float x, float y, float z,
                               float u, float v, int shade, int light, float nx, float nz) {
        consumer.addVertex(matrix, x, y, z).setColor(shade, shade, shade, 255).setUv(u, v)
            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, 0f, nz);
    }
}

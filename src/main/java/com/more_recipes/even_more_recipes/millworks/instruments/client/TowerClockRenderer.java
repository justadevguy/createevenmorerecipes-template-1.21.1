package com.more_recipes.even_more_recipes.millworks.instruments.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.more_recipes.even_more_recipes.millworks.instruments.TowerClockBlock;
import com.more_recipes.even_more_recipes.millworks.instruments.TowerClockBlockEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** The Tower Clock's hands, from the day time (tick 0 is 6:00): the hour hand once round in 12 hours, the minute hand each hour. */
public class TowerClockRenderer implements BlockEntityRenderer<TowerClockBlockEntity> {

    public TowerClockRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(TowerClockBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        if (be.getLevel() == null)
            return;
        var state = be.getBlockState();
        var facing = state.getValue(TowerClockBlock.FACING);
        float time = be.getLevel().getDayTime() + partialTicks;
        float hours = time / 1000f + 6f;
        float minutes = (time % 1000f) * .06f;
        PartDraw.front(ms, buffer, MillInstrumentsClient.CLOCK_HOUR, state, light, facing, 8, 8, (hours % 12f) * 30f);
        PartDraw.front(ms, buffer, MillInstrumentsClient.CLOCK_MINUTE, state, light, facing, 8, 8, minutes * 6f);
    }
}

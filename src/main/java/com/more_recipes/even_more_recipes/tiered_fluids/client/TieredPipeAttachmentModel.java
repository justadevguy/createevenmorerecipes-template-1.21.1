package com.more_recipes.even_more_recipes.tiered_fluids.client;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.jetbrains.annotations.NotNull;

import com.simibubi.create.content.fluids.FluidTransportBehaviour;
import com.simibubi.create.content.fluids.FluidTransportBehaviour.AttachmentTypes;
import com.simibubi.create.content.fluids.FluidTransportBehaviour.AttachmentTypes.ComponentPartials;
import com.simibubi.create.content.fluids.pipes.FluidPipeBlock;
import com.simibubi.create.content.decoration.bracket.BracketedBlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.model.BakedModelWrapperWithData;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import net.neoforged.neoforge.common.util.TriState;

/**
 * Create's PipeAttachmentModel (adds rims, drains, brackets and the junction bulge to a pipe block's model),
 * using a tier's recoloured pieces (TieredFluidPartials) instead of Create's copper ones.
 */
public class TieredPipeAttachmentModel extends BakedModelWrapperWithData {

    private static final ModelProperty<PipeModelData> PIPE_PROPERTY = new ModelProperty<>();

    private final TieredFluidPartials partials;

    public TieredPipeAttachmentModel(BakedModel template, TieredFluidPartials partials) {
        super(template);
        this.partials = partials;
    }

    @Override
    protected ModelData.Builder gatherModelData(ModelData.Builder builder, BlockAndTintGetter world, BlockPos pos,
                                                BlockState state, ModelData blockEntityData) {
        PipeModelData data = new PipeModelData();
        FluidTransportBehaviour transport = BlockEntityBehaviour.get(world, pos, FluidTransportBehaviour.TYPE);
        BracketedBlockEntityBehaviour bracket = BlockEntityBehaviour.get(world, pos, BracketedBlockEntityBehaviour.TYPE);

        if (transport != null)
            for (Direction d : Direction.values())
                data.attachments[d.get3DDataValue()] = transport.getRenderedRimAttachment(world, pos, state, d);
        if (bracket != null && bracket.getBracket() != null)
            data.bracket = Minecraft.getInstance().getBlockRenderer().getBlockModel(bracket.getBracket());

        data.encased = FluidPipeBlock.shouldDrawCasing(world, pos, state);
        return builder.with(PIPE_PROPERTY, data);
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(@NotNull BlockState state, @NotNull RandomSource rand, @NotNull ModelData data) {
        List<ChunkRenderTypeSet> sets = new ArrayList<>();
        sets.add(super.getRenderTypes(state, rand, data));
        sets.add(partials.casing.get().getRenderTypes(state, rand, data));
        PipeModelData pipeData = data.get(PIPE_PROPERTY);
        if (pipeData != null)
            for (Direction d : Direction.values())
                for (ComponentPartials partial : pipeData.attachments[d.get3DDataValue()].partials)
                    sets.add(partials.attachments.get(partial).get(d).get().getRenderTypes(state, rand, data));
        return ChunkRenderTypeSet.union(sets);
    }

    /**
     * The block's own model and the added pieces can use different render layers (e.g. the valve and glass pipe
     * are cutout so their windows are see-through; rims are solid). Plain models return their quads for any
     * layer they're asked about, so only take each one's quads in its own layer, or see-through pixels get
     * drawn again in the solid layer as black.
     */
    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource rand, ModelData data, RenderType renderType) {
        List<BakedQuad> quads = new ArrayList<>();
        if (inLayer(originalModel, state, rand, data, renderType))
            quads.addAll(super.getQuads(state, side, rand, data, renderType));
        PipeModelData pipeData = data.get(PIPE_PROPERTY);
        if (pipeData == null)
            return quads;

        if (pipeData.bracket != null)
            addQuads(quads, pipeData.bracket, state, side, rand, data, renderType);
        for (Direction d : Direction.values())
            for (ComponentPartials partial : pipeData.attachments[d.get3DDataValue()].partials)
                addQuads(quads, partials.attachments.get(partial).get(d).get(), state, side, rand, data, renderType);
        if (pipeData.encased)
            addQuads(quads, partials.casing.get(), state, side, rand, data, renderType);
        return quads;
    }

    private static void addQuads(List<BakedQuad> quads, BakedModel model, BlockState state, Direction side,
                                 RandomSource rand, ModelData data, RenderType renderType) {
        if (inLayer(model, state, rand, data, renderType))
            quads.addAll(model.getQuads(state, side, rand, data, renderType));
    }

    /** True if the model draws in this render layer (a null layer means "all of them", e.g. for breaking particles). */
    private static boolean inLayer(BakedModel model, BlockState state, RandomSource rand, ModelData data, RenderType renderType) {
        return renderType == null || model.getRenderTypes(state, rand, data).contains(renderType);
    }

    @Override
    public TriState useAmbientOcclusion(BlockState state, ModelData data, RenderType renderType) {
        return TriState.TRUE;
    }

    @Override
    public boolean useAmbientOcclusion() {
        return true;
    }

    private static class PipeModelData {
        final AttachmentTypes[] attachments = new AttachmentTypes[6];
        boolean encased;
        BakedModel bracket;

        PipeModelData() {
            Arrays.fill(attachments, AttachmentTypes.NONE);
        }
    }
}

package com.more_recipes.even_more_recipes.compressed_pipes.client;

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
 * using the recoloured pieces from CompressedPipePartials instead of Create's copper ones.
 */
public class CompressedPipeAttachmentModel extends BakedModelWrapperWithData {

    private static final ModelProperty<PipeModelData> PIPE_PROPERTY = new ModelProperty<>();

    public CompressedPipeAttachmentModel(BakedModel template) {
        super(template);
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
        sets.add(CompressedPipePartials.CASING.get().getRenderTypes(state, rand, data));
        PipeModelData pipeData = data.get(PIPE_PROPERTY);
        if (pipeData != null)
            for (Direction d : Direction.values())
                for (ComponentPartials partial : pipeData.attachments[d.get3DDataValue()].partials)
                    sets.add(CompressedPipePartials.ATTACHMENTS.get(partial).get(d).get().getRenderTypes(state, rand, data));
        return ChunkRenderTypeSet.union(sets);
    }

    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource rand, ModelData data, RenderType renderType) {
        List<BakedQuad> quads = super.getQuads(state, side, rand, data, renderType);
        PipeModelData pipeData = data.get(PIPE_PROPERTY);
        if (pipeData == null)
            return quads;

        quads = new ArrayList<>(quads);
        if (pipeData.bracket != null)
            quads.addAll(pipeData.bracket.getQuads(state, side, rand, data, renderType));
        for (Direction d : Direction.values())
            for (ComponentPartials partial : pipeData.attachments[d.get3DDataValue()].partials)
                quads.addAll(CompressedPipePartials.ATTACHMENTS.get(partial).get(d).get()
                    .getQuads(state, side, rand, data, renderType));
        if (pipeData.encased)
            quads.addAll(CompressedPipePartials.CASING.get().getQuads(state, side, rand, data, renderType));
        return quads;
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

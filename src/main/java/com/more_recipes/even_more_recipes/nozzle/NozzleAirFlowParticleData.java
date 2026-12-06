package com.more_recipes.even_more_recipes.nozzle;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/** Air-flow particle of one nozzle outlet: the nozzle's position and the outlet's side. */
public record NozzleAirFlowParticleData(BlockPos pos, Direction side) implements ParticleOptions {
    public static final MapCodec<NozzleAirFlowParticleData> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            BlockPos.CODEC.fieldOf("pos").forGetter(NozzleAirFlowParticleData::pos),
            Direction.CODEC.fieldOf("side").forGetter(NozzleAirFlowParticleData::side))
        .apply(i, NozzleAirFlowParticleData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, NozzleAirFlowParticleData> STREAM_CODEC =
        StreamCodec.composite(
            BlockPos.STREAM_CODEC, NozzleAirFlowParticleData::pos,
            Direction.STREAM_CODEC, NozzleAirFlowParticleData::side,
            NozzleAirFlowParticleData::new);

    @Override
    public ParticleType<?> getType() {
        return Nozzles.AIR_FLOW.get();
    }

    /** The registered particle type. */
    public static ParticleType<NozzleAirFlowParticleData> createType() {
        return new ParticleType<>(false) {
            @Override
            public MapCodec<NozzleAirFlowParticleData> codec() {
                return CODEC;
            }

            @Override
            public StreamCodec<? super RegistryFriendlyByteBuf, NozzleAirFlowParticleData> streamCodec() {
                return STREAM_CODEC;
            }
        };
    }
}

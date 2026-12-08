package com.more_recipes.even_more_recipes.quartz.ender;

import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Where an Ender Tuning Crystal sends its machine's outputs: a block position and a dimension, stored as the data
 * component {@link Ender#BINDING} on the crystal stack (set by right-clicking an Ender Receptacle with it).
 */
public record EnderBinding(ResourceKey<Level> dimension, BlockPos pos) {

    public static final Codec<EnderBinding> CODEC = RecordCodecBuilder.create(i -> i.group(
        Level.RESOURCE_KEY_CODEC.fieldOf("dimension").forGetter(EnderBinding::dimension),
        BlockPos.CODEC.fieldOf("pos").forGetter(EnderBinding::pos)).apply(i, EnderBinding::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, EnderBinding> STREAM_CODEC = StreamCodec.composite(
        ResourceKey.streamCodec(Registries.DIMENSION), EnderBinding::dimension,
        BlockPos.STREAM_CODEC, EnderBinding::pos,
        EnderBinding::new);

    /** Adds the binding of an Ender Tuning Crystal stack to its tooltip. */
    public static void addTooltip(ItemStack stack, List<Component> tooltip) {
        EnderBinding binding = stack.get(Ender.BINDING.get());
        if (binding == null) {
            tooltip.add(Component.translatable("createevenmorerecipes.quartz.ender.unbound").withStyle(ChatFormatting.DARK_GRAY));
            return;
        }
        BlockPos pos = binding.pos();
        tooltip.add(Component.translatable("createevenmorerecipes.quartz.ender.bound",
            Component.literal(pos.getX() + ", " + pos.getY() + ", " + pos.getZ()).withStyle(ChatFormatting.AQUA),
            Component.literal(binding.dimension().location().toString()).withStyle(ChatFormatting.AQUA))
            .withStyle(ChatFormatting.GRAY));
    }
}

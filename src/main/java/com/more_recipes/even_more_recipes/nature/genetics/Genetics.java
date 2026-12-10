package com.more_recipes.even_more_recipes.nature.genetics;

import java.util.List;
import java.util.function.Supplier;

import com.mojang.serialization.Codec;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Crop Genetics: seeds carry a <b>vigor</b> (data component {@code createevenmorerecipes:vigor}, 1 to {@value #MAX_VIGOR};
 * absent means 0). A Crop Planter that plants a seed with vigor records it for that spot (a chunk attachment,
 * {@code crop_vigor}); the Crop Harvester then gives {@code +25%} of each non-seed drop per vigor point (rounded up by
 * chance), and replants for a seed without losing it. Hand-harvested crops give nothing extra. Vigor 1 comes from the Seed
 * Sorter, higher from the Cross-breeder (up to {@value #PLAIN_CAP} without Royal Jelly). Nothing here duplicates seeds.
 */
public final class Genetics {

    public static final int MAX_VIGOR = 5;
    /** The highest vigor the Cross-breeder reaches without Royal Jelly. */
    public static final int PLAIN_CAP = 3;
    /** Extra drops per vigor point. */
    public static final float BONUS_PER_VIGOR = 0.25f;

    private static final DeferredRegister.DataComponents COMPONENTS =
        DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, CreateEvenMoreRecipes.MODID);
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
        DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, CreateEvenMoreRecipes.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> VIGOR =
        COMPONENTS.registerComponentType("vigor", b -> b.persistent(Codec.intRange(1, MAX_VIGOR))
            .networkSynchronized(ByteBufCodecs.VAR_INT));
    /** Chunk data: block position (as a long) to the vigor of the crop planted there. */
    public static final Supplier<AttachmentType<CompoundTag>> CROP_VIGOR = ATTACHMENTS.register("crop_vigor",
        () -> AttachmentType.builder(() -> new CompoundTag()).serialize(CompoundTag.CODEC).build());

    private Genetics() {}

    public static void register(IEventBus modEventBus) {
        COMPONENTS.register(modEventBus);
        ATTACHMENTS.register(modEventBus);
    }

    public static int vigorOf(ItemStack stack) {
        return stack.getOrDefault(VIGOR.get(), 0);
    }

    /** A copy of {@code stack} with the given vigor (0 removes it), count unchanged. */
    public static ItemStack withVigor(ItemStack stack, int vigor) {
        ItemStack copy = stack.copy();
        if (vigor <= 0)
            copy.remove(VIGOR.get());
        else
            copy.set(VIGOR.get(), Math.min(MAX_VIGOR, vigor));
        return copy;
    }

    // ---- Planted crops -----------------------------------------------------------------------------------------------

    public static int vigorAt(Level level, BlockPos pos) {
        LevelChunk chunk = level.getChunkAt(pos);
        return chunk.hasData(CROP_VIGOR) ? chunk.getData(CROP_VIGOR).getInt(Long.toString(pos.asLong())) : 0;
    }

    /** Records (or, for 0, forgets) the vigor of the crop at {@code pos}. */
    public static void setVigorAt(Level level, BlockPos pos, int vigor) {
        LevelChunk chunk = level.getChunkAt(pos);
        String key = Long.toString(pos.asLong());
        if (vigor <= 0 && !chunk.hasData(CROP_VIGOR))
            return;
        CompoundTag tag = chunk.getData(CROP_VIGOR);
        if (vigor <= 0)
            tag.remove(key);
        else
            tag.putInt(key, vigor);
        chunk.setData(CROP_VIGOR, tag);
        chunk.setUnsaved(true);
    }

    /**
     * Applies vigor to a harvest: every stack that is not {@code seed} grows by {@code vigor x 25%} of its count, the
     * fraction rounded up by chance. Returns the same list.
     */
    public static List<ItemStack> boost(List<ItemStack> drops, int vigor, Item seed, RandomSource random) {
        if (vigor <= 0)
            return drops;
        for (ItemStack drop : drops) {
            if (drop.isEmpty() || drop.is(seed))
                continue;
            float extra = drop.getCount() * vigor * BONUS_PER_VIGOR;
            int whole = (int) extra;
            if (random.nextFloat() < extra - whole)
                whole++;
            drop.grow(whole);
        }
        return drops;
    }
}

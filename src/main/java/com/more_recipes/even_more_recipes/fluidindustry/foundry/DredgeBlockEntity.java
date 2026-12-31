package com.more_recipes.even_more_recipes.fluidindustry.foundry;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.ore_processing.ProcessingOutputs;
import com.more_recipes.even_more_recipes.util.OutputOnlyItemHandler;
import com.more_recipes.even_more_recipes.util.SyncedItemHandler;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Scoops the river or sea bed: with water below in a river, swamp, ocean or beach biome, one scoop every
 * {@value #TICKS} ticks at {@value #BASE_RPM} RPM (speed scales with RPM, the Compressed one is twice as fast again).
 * No metal comes out.
 */
public class DredgeBlockEntity extends KineticBlockEntity {

    public static final double STRESS_IMPACT = 4;
    public static final int BASE_RPM = 32;
    public static final int TICKS = 100;
    public static final int SLOTS = 4;

    private final boolean compressed;
    public final ItemStackHandler items = new SyncedItemHandler(SLOTS, this);
    private final IItemHandler itemHandler = new OutputOnlyItemHandler(items);
    private float progress;
    private boolean wet;

    public DredgeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state);
        this.compressed = compressed;
        setLazyTickRate(20);
    }

    public IItemHandler itemHandler() {
        return itemHandler;
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level == null || level.isClientSide)
            return;
        var biome = level.getBiome(worldPosition);
        boolean now = level.getFluidState(worldPosition.below()).getType().isSame(Fluids.WATER)
            && (biome.is(BiomeTags.IS_RIVER) || biome.is(BiomeTags.IS_OCEAN) || biome.is(BiomeTags.IS_BEACH)
                || biome.is(Tags.Biomes.IS_SWAMP));
        if (now != wet) {
            wet = now;
            sendData();
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || !wet)
            return;
        float speed = Math.abs(getSpeed());
        if (speed == 0 || isOverStressed())
            return;
        if (progress < TICKS) {
            progress += speed / BASE_RPM * (compressed ? CompressedMachine.SPEED_MULTIPLIER : 1);
            if (progress < TICKS)
                return;
        } else if (level.getGameTime() % 10 != 0)
            return; // full: retry twice a second
        if (scoop())
            progress = 0;
    }

    private boolean scoop() {
        List<ItemStack> found = new ArrayList<>();
        roll(found, new ItemStack(Items.GRAVEL), 0.4f);
        roll(found, new ItemStack(Items.SAND), 0.35f);
        roll(found, new ItemStack(Items.CLAY_BALL), 0.25f);
        roll(found, new ItemStack(BuiltInRegistries.ITEM.get(
            ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "river_silt"))), 0.2f);
        if (!ProcessingOutputs.itemsFit(items, found))
            return false;
        for (ItemStack stack : found)
            ItemHandlerHelper.insertItemStacked(items, stack, false);
        return true;
    }

    private void roll(List<ItemStack> found, ItemStack stack, float chance) {
        if (level.random.nextFloat() < chance)
            found.add(stack);
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, items);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putFloat("Progress", progress);
        tag.putBoolean("Wet", wet);
        tag.put("Items", items.serializeNBT(registries));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        progress = tag.getFloat("Progress");
        wet = tag.getBoolean("Wet");
        items.deserializeNBT(registries, tag.getCompound("Items"));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        if (!wet)
            tooltip.add(Component.literal("    ").append(
                Component.translatable("createevenmorerecipes.dredge.dry").withStyle(ChatFormatting.RED)));
        return super.addToGoggleTooltip(tooltip, isPlayerSneaking) || !wet;
    }
}

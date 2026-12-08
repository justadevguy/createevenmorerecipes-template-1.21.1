package com.more_recipes.even_more_recipes.millworks.water;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * The Pitcher Pump: draws water up from the ground. A spot works when any of the {@link #WATER_DEPTH} blocks straight below
 * is water, or when the block just below is under y {@value #MAX_GROUND_Y} in a biome that is not dry, desert or badlands.
 * Right-click pushes {@value #HAND_AMOUNT} mB into the handler the spout faces (or fills a bucket); a shaft pushes
 * {@value #MB_PER_RPM_SECOND} x |RPM| mB per second, every {@value #INTERVAL} ticks.
 */
public class PitcherPumpBlockEntity extends KineticBlockEntity {

    public static final double STRESS_IMPACT = 2;
    public static final int HAND_AMOUNT = 250;
    public static final int MB_PER_RPM_SECOND = 4;
    public static final int INTERVAL = 10;
    public static final int WATER_DEPTH = 8;
    public static final int MAX_GROUND_Y = 63;
    private static final int RECHECK = 40;

    private static final TagKey<Biome> DRY = biomeTag("c", "is_dry");
    private static final TagKey<Biome> DESERT = biomeTag("c", "is_desert");

    private final int offset;
    private boolean cachedSpot;
    private long spotCheckedAt = Long.MIN_VALUE;

    public PitcherPumpBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        offset = Math.floorMod(pos.hashCode(), INTERVAL);
    }

    private static TagKey<Biome> biomeTag(String namespace, String path) {
        return TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(namespace, path));
    }

    public Direction facing() {
        return getBlockState().getValue(PitcherPumpBlock.HORIZONTAL_FACING);
    }

    /** Whether there is water to draw here (cached for {@value #RECHECK} ticks). */
    public boolean isWaterSpot() {
        if (level == null)
            return false;
        long time = level.getGameTime();
        if (time - spotCheckedAt >= RECHECK || time < spotCheckedAt) {
            spotCheckedAt = time;
            cachedSpot = computeSpot();
        }
        return cachedSpot;
    }

    private boolean computeSpot() {
        BlockPos.MutableBlockPos cursor = worldPosition.mutable();
        for (int i = 0; i < WATER_DEPTH; i++) {
            cursor.move(Direction.DOWN);
            if (level.getFluidState(cursor).is(FluidTags.WATER))
                return true;
        }
        if (worldPosition.getY() - 1 >= MAX_GROUND_Y)
            return false;
        var biome = level.getBiome(worldPosition);
        return !biome.is(DRY) && !biome.is(DESERT) && !biome.is(BiomeTags.IS_BADLANDS);
    }

    @Nullable
    private IFluidHandler spout() {
        return level.getCapability(Capabilities.FluidHandler.BLOCK, worldPosition.relative(facing()), facing().getOpposite());
    }

    /** One hand pump: {@value #HAND_AMOUNT} mB out of the spout. */
    public void pumpByHand() {
        if (!isWaterSpot())
            return;
        push(HAND_AMOUNT);
    }

    private void push(int amount) {
        IFluidHandler out = spout();
        if (out != null)
            out.fill(new FluidStack(Fluids.WATER, amount), IFluidHandler.FluidAction.EXECUTE);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        float speed = Math.abs(getSpeed());
        if (speed == 0 || level.getGameTime() % INTERVAL != offset || !isWaterSpot())
            return;
        push(Math.round(speed * MB_PER_RPM_SECOND * INTERVAL / 20f));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        String key = "createevenmorerecipes.millworks.pitcher_pump.";
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(isWaterSpot()
            ? Component.translatable(key + "spot").withStyle(ChatFormatting.AQUA)
            : Component.translatable(key + "dry").withStyle(ChatFormatting.GOLD)));
        if (Math.abs(getSpeed()) > 0)
            tooltip.add(Component.literal("    ").append(Component.translatable(key + "rate",
                Math.round(Math.abs(getSpeed()) * MB_PER_RPM_SECOND)).withStyle(ChatFormatting.GRAY)));
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }
}

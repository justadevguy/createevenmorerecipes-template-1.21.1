package com.more_recipes.even_more_recipes.smart_pump;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.smart_pump.client.SmartPumpScreen;
import com.more_recipes.even_more_recipes.tiered_fluids.FluidTier;
import com.more_recipes.even_more_recipes.tiered_fluids.TieredPumpBlock;
import com.simibubi.create.content.fluids.pump.PumpBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * A Mechanical Pump with a built-in Smart Fluid Pipe filter, redstone control, a flow limiter, metered batches and a
 * Stock Link demand mode (see {@link SmartPumpBlockEntity}). Tier {@code null} is Create's own copper pipe network.
 * The pump's wrench behaviour (reverse) is Create's; the block entity keeps the two slots' roles when it flips.
 */
public class SmartPumpBlock extends TieredPumpBlock {

    /** Create's pump at 256 RPM: pressure 256, 128 mB/t. */
    public static final int BASE_RATE = 128;

    public SmartPumpBlock(Properties properties, @Nullable FluidTier tier) {
        super(properties, tier);
    }

    /** The most mB/t this pump can move at full speed (Create's 128 times the tier's pressure). */
    public int maxRate() {
        FluidTier tier = tier();
        return Math.max(1, Math.round(BASE_RATE * (tier == null ? 1f : tier.pumpPressureMultiplier())));
    }

    @Override
    public BlockEntityType<? extends PumpBlockEntity> getBlockEntityType() {
        return SmartPumps.of(tier()).type().get();
    }

    // --- settings screen ---

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.isShiftKeyDown() || !player.getItemInHand(InteractionHand.MAIN_HAND).isEmpty())
            return InteractionResult.PASS;
        if (level.getBlockEntity(pos) instanceof SmartPumpBlockEntity pump && pump.hitsValueBox(hit))
            return InteractionResult.PASS;
        if (level.isClientSide)
            openScreen(pos);
        return InteractionResult.SUCCESS;
    }

    /** Only called on the client; the screen class is never loaded on a server. */
    private static void openScreen(BlockPos pos) {
        SmartPumpScreen.open(pos);
    }

    // --- comparator: the pump's current rate against its maximum ---

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        if (!(level.getBlockEntity(pos) instanceof SmartPumpBlockEntity pump))
            return 0;
        int rate = pump.getDisplayedRate();
        if (rate <= 0)
            return 0;
        int max = maxRate();
        return Math.min(15, (15 * rate + max - 1) / max);
    }
}

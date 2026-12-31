package com.more_recipes.even_more_recipes.water;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.fluidindustry.heat.HeatLoops;
import com.more_recipes.even_more_recipes.util.device.SmartDevice;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

/**
 * Condenses steam, or cools hot Thermal Oil, to warm the surroundings: players in reach stop freezing and snow and ice thaw.
 * It gives no heat to machines, so it cannot heat the boiler that feeds it.
 */
public class DistrictRadiatorBlockEntity extends SmartDevice {
    public static final int RANGE = 12;
    public static final int USE = 100;
    public static final int THAWS = 24;
    private final FluidTank hot = parts.input("heating", 4000, stack -> returned(stack) != null);
    private final FluidTank cooled = parts.output("returned", 4000);

    public DistrictRadiatorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** What a second's worth of this comes back as, or null when it cannot heat. Steam loses a fifth as it condenses. */
    private static @Nullable FluidStack returned(FluidStack in) {
        String path = BuiltInRegistries.FLUID.getKey(in.getFluid()).getPath();
        return switch (path) {
            case "steam", "superheated_steam" -> new FluidStack(Fluids.WATER, USE * 4 / 5);
            case "hot_thermal_oil", "scalding_thermal_oil" -> new FluidStack(HeatLoops.THERMAL_OIL.source().get(), USE);
            default -> null;
        };
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || level.getGameTime() % 20 != 0)
            return;
        boolean warm = heat();
        BlockState state = getBlockState();
        if (state.getValue(DistrictRadiatorBlock.WARM) != warm)
            level.setBlock(worldPosition, state.setValue(DistrictRadiatorBlock.WARM, warm), Block.UPDATE_ALL);
        if (!warm)
            return;
        warmPlayers();
        for (int i = 0; i < THAWS; i++)
            thaw();
    }

    private boolean heat() {
        if (hot.getFluidAmount() < USE || level.hasNeighborSignal(worldPosition))
            return false;
        FluidStack back = returned(hot.getFluid());
        if (back == null || cooled.fill(back, IFluidHandler.FluidAction.SIMULATE) < back.getAmount())
            return false;
        hot.drain(USE, IFluidHandler.FluidAction.EXECUTE);
        cooled.fill(back, IFluidHandler.FluidAction.EXECUTE);
        parts.changed();
        return true;
    }

    private void warmPlayers() {
        Vec3 centre = SableCompat.toGlobal(level, worldPosition, Vec3.atCenterOf(worldPosition));
        for (Player player : level.players())
            if (player.position().distanceToSqr(centre) <= RANGE * RANGE)
                player.setTicksFrozen(0);
    }

    private void thaw() {
        RandomSource random = level.random;
        BlockPos column = worldPosition.offset(random.nextInt(RANGE * 2 + 1) - RANGE, 0, random.nextInt(RANGE * 2 + 1) - RANGE);
        if (!level.isLoaded(column))
            return;
        BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, column);
        for (BlockPos at : new BlockPos[] {top, top.below()}) {
            if (Math.abs(at.getY() - worldPosition.getY()) > RANGE)
                continue;
            BlockState state = level.getBlockState(at);
            if (state.is(Blocks.SNOW))
                level.removeBlock(at, false);
            else if (state.is(Blocks.ICE))
                level.setBlockAndUpdate(at, Blocks.WATER.defaultBlockState());
        }
    }
}
